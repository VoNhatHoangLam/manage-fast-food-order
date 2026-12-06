package com.fastfood.dao;

import com.fastfood.config.DatabaseConfig;
import com.fastfood.model.Category;
import com.fastfood.model.PaymentMethod;
import com.fastfood.model.Product;
import com.fastfood.model.ProductStatus;
import com.fastfood.service.Cart;
import com.fastfood.service.CheckoutService;
import com.fastfood.service.OrderService;
import com.fastfood.service.OrderService.Cancellation;
import com.fastfood.service.OrderService.Preparation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.mariadb.jdbc.MariaDbDataSource;

import javax.sql.DataSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "FASTFOOD_TEST_DATABASE", matches = "true")
class OrderDaoTest {
    private DataSource dataSource;
    private CheckoutService checkout;
    private OrderService orders;
    private Product product;
    private long customer;
    private long otherCustomer;
    private long category;
    private String categoryName;

    @BeforeEach
    void createFixture() throws SQLException {
        dataSource = DatabaseConfig.fromEnvironment();
        checkout = service(dataSource);
        orders = new OrderService(dataSource, new UserDao(dataSource), new OrderDao());
        String suffix = UUID.randomUUID().toString().substring(0, 12).replace("-", "");
        var users = new UserDao(dataSource);
        assertTrue(users.createCustomer("buyer_" + suffix, "unused", "Khách A", "0901234567"));
        customer = users.findActiveCredentials("buyer_" + suffix).orElseThrow().id();
        assertTrue(users.createCustomer("other_" + suffix, "unused", "Khách B", "0901234568"));
        otherCustomer = users.findActiveCredentials("other_" + suffix).orElseThrow().id();
        categoryName = "Danh mục " + suffix;
        var catalog = new CatalogDao(dataSource);
        assertTrue(catalog.saveCategory(new Category(0, categoryName, "")));
        category = catalog.categories(categoryName).get(0).id();
        assertTrue(catalog.saveProduct(new Product(0, category, null, "Gà giòn", "", BigDecimal.valueOf(35000),
                ProductStatus.AVAILABLE, null, null), false));
        product = catalog.products(false, "", category, 1, 0).get(0);
    }

    @AfterEach
    void deleteFixture() throws SQLException {
        if (dataSource == null) {
            return;
        }
        update("DELETE h FROM order_status_history h JOIN orders o ON o.id = h.order_id WHERE o.customer_id IN (?, ?)",
                customer, otherCustomer);
        update("DELETE p FROM payments p JOIN orders o ON o.id = p.order_id WHERE o.customer_id IN (?, ?)",
                customer, otherCustomer);
        update("DELETE i FROM order_items i JOIN orders o ON o.id = i.order_id WHERE o.customer_id IN (?, ?)",
                customer, otherCustomer);
        update("DELETE FROM orders WHERE customer_id IN (?, ?)", customer, otherCustomer);
        update("DELETE FROM products WHERE category_id = ?", category);
        update("DELETE FROM categories WHERE id = ?", category);
        update("DELETE FROM users WHERE id IN (?, ?)", customer, otherCustomer);
    }

    @Test
    void commitsCashAndQrAndReturnsTheSameOrderOnReplay() throws Exception {
        var cart = cart();
        String cashToken = cart.checkoutToken();
        var pool = Executors.newFixedThreadPool(2);
        String code;
        try {
            var first = pool.submit(() -> checkout.place(customer, cashToken, cart, PaymentMethod.CASH).orElseThrow());
            var replay = pool.submit(() -> checkout.place(customer, cashToken, cart, PaymentMethod.CASH).orElseThrow());
            var cash = first.get(10, TimeUnit.SECONDS);
            assertEquals(cash, replay.get(10, TimeUnit.SECONDS));
            assertEquals("ORDERED", cash.status());
            assertEquals("UNPAID", cash.paymentStatus());
            assertEquals(BigDecimal.valueOf(70000), cash.total());
            code = cash.code();
        } finally {
            pool.shutdownNow();
        }
        assertTrue(cart.lines().isEmpty());
        assertTrue(checkout.receipt(otherCustomer, code).isEmpty());
        assertTrue(checkout.place(otherCustomer, cashToken, new Cart(), PaymentMethod.CASH).isEmpty());

        cart.add(product, 1, "");
        String qrToken = cart.checkoutToken();
        var qr = checkout.place(customer, qrToken, cart, PaymentMethod.MOCK_QR).orElseThrow();
        assertEquals(qr, checkout.place(customer, qrToken, cart, PaymentMethod.MOCK_QR).orElseThrow());
        assertEquals("PAID", qr.paymentStatus());
        assertTrue(cart.lines().isEmpty());

        update("UPDATE products SET name = 'Món mới', price = 99000 WHERE id = ?", product.id());
        update("UPDATE categories SET name = CONCAT(name, ' mới') WHERE id = ?", category);
        update("UPDATE users SET full_name = 'Tên mới', phone = '0900000000' WHERE id = ?", customer);
        var history = orders.list(customer);
        assertEquals(List.of(qr.code(), code), history.stream().map(order -> order.receipt().code()).toList());
        assertTrue(orders.list(otherCustomer).isEmpty());
        long cashId = history.get(1).id();
        assertTrue(orders.detail(otherCustomer, cashId).isEmpty());
        assertTrue(orders.detail(customer, Long.MAX_VALUE).isEmpty());
        var detail = orders.detail(customer, cashId).orElseThrow();
        assertNotNull(detail.summary().createdAt());
        assertEquals("Khách A", detail.customerName());
        assertEquals("0901234567", detail.customerPhone());
        assertEquals(1, detail.items().size());
        var item = detail.items().get(0);
        assertEquals("Gà giòn", item.name());
        assertEquals(categoryName, item.categoryName());
        assertEquals("Ít cay", item.note());
        assertEquals(2, item.quantity());
        assertEquals(BigDecimal.valueOf(35000), item.unitPrice());
        assertEquals(BigDecimal.valueOf(70000), item.subtotal());
        assertEquals(2, count("SELECT COUNT(*) FROM orders WHERE customer_id = ?", customer));
        assertEquals(1, count("""
                SELECT COUNT(*) FROM orders o JOIN order_items i ON i.order_id = o.id
                JOIN payments p ON p.order_id = o.id JOIN order_status_history h ON h.order_id = o.id
                WHERE o.order_code = ? AND o.customer_name_snapshot = 'Khách A' AND o.customer_phone_snapshot = '0901234567'
                AND i.product_name_snapshot = 'Gà giòn' AND i.category_id_at_order = ? AND i.category_name_snapshot = ?
                AND i.unit_price = 35000 AND i.quantity = 2 AND i.note = 'Ít cay' AND i.line_total = 70000
                AND p.method = 'CASH' AND p.status = 'UNPAID' AND p.paid_at IS NULL AND p.amount = o.total_amount
                AND h.from_status IS NULL AND h.to_status = 'ORDERED' AND h.changed_by = ?
                """, code, category, categoryName, customer));
        assertEquals(1, count("""
                SELECT COUNT(*) FROM orders o JOIN payments p ON p.order_id = o.id
                WHERE o.order_code = ? AND o.status = 'ORDERED' AND p.method = 'MOCK_QR' AND p.status = 'PAID'
                AND p.paid_at IS NOT NULL AND p.amount = o.total_amount
                """, qr.code()));
    }

    @Test
    void rejectsStalePricesUnavailableProductsAndLockedCustomers() throws SQLException {
        var cart = cart();
        String token = cart.checkoutToken();
        update("UPDATE products SET price = 41000 WHERE id = ?", product.id());
        assertTrue(checkout.place(customer, token, cart, PaymentMethod.CASH).isEmpty());
        var catalog = new CatalogDao(dataSource);
        var products = catalog.availableProducts(cart.productIds());
        assertTrue(cart.confirm(cart.review(products).token(), products));
        String accepted = cart.checkoutToken();
        assertFalse(cart.matchesCheckout(token));
        update("UPDATE products SET status = 'OUT_OF_STOCK' WHERE id = ?", product.id());
        assertTrue(checkout.place(customer, accepted, cart, PaymentMethod.MOCK_QR).isEmpty());
        update("UPDATE users SET account_status = 'LOCKED' WHERE id = ?", customer);
        assertThrows(SecurityException.class, () -> checkout.place(customer, accepted, cart, PaymentMethod.CASH));
        assertEquals(1, cart.lines().size());
        assertEquals(0, count("SELECT COUNT(*) FROM orders WHERE customer_id = ?", customer));
    }

    @Test
    void rollsBackOrderItemsAndPaymentWhenHistoryWriteFails() throws SQLException {
        var cart = cart();
        String token = cart.checkoutToken();
        var failingCheckout = service(failHistoryWrite());
        assertThrows(SQLException.class, () -> failingCheckout.place(customer, token, cart, PaymentMethod.MOCK_QR));
        assertEquals(0, count("SELECT COUNT(*) FROM orders WHERE customer_id = ?", customer));
        assertEquals(0, count("SELECT COUNT(*) FROM order_items WHERE product_id = ?", product.id()));
        assertEquals(BigDecimal.valueOf(70000), cart.total());
        assertTrue(cart.matchesCheckout(token));
        assertTrue(checkout.place(customer, token, cart, PaymentMethod.MOCK_QR).isPresent());
    }

    @Test
    void cancelsCashAndRefundsQrOnlyOnceForTheOwner() throws Exception {
        long cash = place(PaymentMethod.CASH);
        long qr = place(PaymentMethod.MOCK_QR);
        assertEquals(Cancellation.NOT_FOUND, orders.cancel(otherCustomer, qr, ""));
        assertEquals(Cancellation.INVALID_REASON, orders.cancel(customer, qr, "x".repeat(501)));
        assertEquals(Cancellation.CANCELLED, orders.cancel(customer, cash, null));

        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> orders.cancel(customer, qr, " Bận việc "));
            var replay = pool.submit(() -> orders.cancel(customer, qr, " Bận việc "));
            assertEquals(Set.of(Cancellation.CANCELLED, Cancellation.CONFLICT),
                    Set.copyOf(List.of(first.get(10, TimeUnit.SECONDS), replay.get(10, TimeUnit.SECONDS))));
        } finally {
            pool.shutdownNow();
        }

        var cashOrder = orders.detail(customer, cash).orElseThrow();
        assertEquals("CANCELLED", cashOrder.summary().receipt().status());
        assertEquals("UNPAID", cashOrder.summary().receipt().paymentStatus());
        assertNotNull(cashOrder.cancelledAt());
        var qrOrder = orders.detail(customer, qr).orElseThrow();
        assertEquals("CANCELLED", qrOrder.summary().receipt().status());
        assertEquals("REFUNDED", qrOrder.summary().receipt().paymentStatus());
        assertEquals(1, count("SELECT COUNT(*) FROM payments WHERE order_id = ? AND refunded_at IS NOT NULL", qr));
        assertEquals(0, count("SELECT COUNT(*) FROM payments WHERE order_id = ? AND refunded_at IS NOT NULL", cash));
        assertEquals(1, count("""
                SELECT COUNT(*) FROM order_status_history WHERE order_id = ? AND from_status = 'ORDERED'
                AND to_status = 'CANCELLED' AND changed_by = ? AND reason = 'Bận việc' AND changed_at IS NOT NULL
                """, qr, customer));
        assertEquals(1, count("""
                SELECT COUNT(*) FROM order_status_history WHERE order_id = ? AND from_status = 'ORDERED'
                AND to_status = 'CANCELLED' AND changed_by = ? AND reason IS NULL
                """, cash, customer));
    }

    @Test
    void rejectsNonOrderedStatusesAndRollsBackCancellationWhenHistoryFails() throws SQLException {
        long id = place(PaymentMethod.MOCK_QR);
        for (String status : List.of("PREPARING", "READY", "COMPLETED", "CANCELLED")) {
            update("UPDATE orders SET status = ? WHERE id = ?", status, id);
            assertEquals(Cancellation.CONFLICT, orders.cancel(customer, id, ""));
        }
        update("UPDATE orders SET status = 'ORDERED' WHERE id = ?", id);
        var failing = new OrderService(failHistoryWrite(), new UserDao(dataSource), new OrderDao());
        assertThrows(SQLException.class, () -> failing.cancel(customer, id, ""));
        assertEquals(1, count("SELECT COUNT(*) FROM orders WHERE id = ? AND status = 'ORDERED' AND cancelled_at IS NULL", id));
        assertEquals(1, count("SELECT COUNT(*) FROM payments WHERE order_id = ? AND status = 'PAID' AND refunded_at IS NULL", id));
        assertEquals(0, count("SELECT COUNT(*) FROM order_status_history WHERE order_id = ? AND to_status = 'CANCELLED'", id));
        update("UPDATE users SET account_status = 'LOCKED' WHERE id = ?", customer);
        assertThrows(SecurityException.class, () -> orders.cancel(customer, id, ""));
    }

    @Test
    void searchesAndPaginatesInternalOrdersWithoutChangingThem() throws SQLException {
        long first = place(PaymentMethod.CASH);
        var detail = orders.internalDetail(first).orElseThrow();
        var receipt = detail.summary().receipt();
        assertEquals(orders.detail(customer, first).orElseThrow(), detail);

        var anotherCart = cart();
        var another = checkout.place(otherCustomer, anotherCart.checkoutToken(), anotherCart, PaymentMethod.MOCK_QR)
                .orElseThrow();
        assertEquals(another, orders.listInternal(another.code(), "ORDERED", 1).get(0).receipt());
        assertTrue(orders.listInternal(receipt.code(), "READY", 1).isEmpty());
        assertTrue(orders.internalDetail(Long.MAX_VALUE).isEmpty());
        for (int i = 0; i < OrderService.INTERNAL_PAGE_SIZE; i++) {
            place(PaymentMethod.CASH);
        }
        var page = orders.listInternal("", "ORDERED", 1);
        assertEquals(OrderService.INTERNAL_PAGE_SIZE + 1, page.size());
        assertEquals(page.get(OrderService.INTERNAL_PAGE_SIZE), orders.listInternal("", "ORDERED", 2).get(0));
        assertEquals("ORDERED", orders.internalDetail(first).orElseThrow().summary().receipt().status());
        assertEquals(1, count("SELECT COUNT(*) FROM order_status_history WHERE order_id = ?", first));
    }

    @Test
    void enforcesPreparationSequenceAndRollsBackWhenHistoryWriteFails() throws SQLException {
        long id = place(PaymentMethod.MOCK_QR);
        assertThrows(SecurityException.class, () -> orders.prepare(customer, id, Preparation.START));
        update("UPDATE users SET role = 'STAFF' WHERE id = ?", otherCustomer);
        assertFalse(orders.prepare(otherCustomer, id, Preparation.READY));
        assertTrue(orders.prepare(otherCustomer, id, Preparation.START));
        assertFalse(orders.prepare(otherCustomer, id, Preparation.START));
        assertEquals(Cancellation.CONFLICT, orders.cancel(customer, id, null));

        update("UPDATE users SET role = 'ADMIN' WHERE id = ?", otherCustomer);
        var failing = new OrderService(failHistoryWrite(), new UserDao(dataSource), new OrderDao());
        assertThrows(SQLException.class, () -> failing.prepare(otherCustomer, id, Preparation.READY));
        assertEquals("PREPARING", orders.internalDetail(id).orElseThrow().summary().receipt().status());
        assertTrue(orders.prepare(otherCustomer, id, Preparation.READY));
        assertFalse(orders.prepare(otherCustomer, id, Preparation.READY));
        assertFalse(orders.prepare(otherCustomer, Long.MAX_VALUE, Preparation.START));
        var receipt = orders.internalDetail(id).orElseThrow().summary().receipt();
        assertEquals("READY", receipt.status());
        assertEquals("PAID", receipt.paymentStatus());
        assertEquals(2, count("""
                SELECT COUNT(*) FROM order_status_history WHERE order_id = ? AND changed_by = ?
                AND ((from_status = 'ORDERED' AND to_status = 'PREPARING')
                  OR (from_status = 'PREPARING' AND to_status = 'READY'))
                """, id, otherCustomer));
        update("UPDATE users SET account_status = 'LOCKED' WHERE id = ?", otherCustomer);
        assertThrows(SecurityException.class, () -> orders.prepare(otherCustomer, id, Preparation.START));
    }

    @Test
    void preparationAndCustomerCancellationCannotBothCommit() throws Exception {
        long id = place(PaymentMethod.MOCK_QR);
        update("UPDATE users SET role = 'STAFF' WHERE id = ?", otherCustomer);
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var preparation = pool.submit(() -> {
                start.await();
                return orders.prepare(otherCustomer, id, Preparation.START);
            });
            var cancellation = pool.submit(() -> {
                start.await();
                return orders.cancel(customer, id, null);
            });
            start.countDown();
            boolean prepared = preparation.get(10, TimeUnit.SECONDS);
            assertEquals(prepared ? Cancellation.CONFLICT : Cancellation.CANCELLED, cancellation.get(10, TimeUnit.SECONDS));
            var receipt = orders.internalDetail(id).orElseThrow().summary().receipt();
            assertEquals(prepared ? "PREPARING" : "CANCELLED", receipt.status());
            assertEquals(prepared ? "PAID" : "REFUNDED", receipt.paymentStatus());
            assertEquals(1, count("SELECT COUNT(*) FROM order_status_history WHERE order_id = ? AND from_status = 'ORDERED'", id));
        } finally {
            pool.shutdownNow();
        }
    }

    private long place(PaymentMethod method) throws SQLException {
        var cart = cart();
        String code = checkout.place(customer, cart.checkoutToken(), cart, method).orElseThrow().code();
        return orders.list(customer).stream().filter(order -> order.receipt().code().equals(code)).findFirst().orElseThrow().id();
    }

    private DataSource failHistoryWrite() {
        return new MariaDbDataSource() {
            @Override
            public Connection getConnection() throws SQLException {
                var connection = dataSource.getConnection();
                return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("prepareStatement")
                                    && ((String) args[0]).startsWith("INSERT INTO order_status_history")) {
                                throw new SQLException("Test history write failure");
                            }
                            try {
                                return method.invoke(connection, args);
                            } catch (InvocationTargetException exception) {
                                throw exception.getCause();
                            }
                        });
            }
        };
    }

    private Cart cart() {
        var cart = new Cart();
        cart.add(product, 2, "Ít cay");
        return cart;
    }

    private static CheckoutService service(DataSource source) {
        return new CheckoutService(source, new CatalogDao(source), new UserDao(source), new OrderDao());
    }

    private void update(String sql, Object... args) throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            statement.executeUpdate();
        }
    }

    private int count(String sql, Object... args) throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            try (var rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }
}
