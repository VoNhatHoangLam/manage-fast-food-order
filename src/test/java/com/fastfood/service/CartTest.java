package com.fastfood.service;

import com.fastfood.model.Product;
import com.fastfood.model.ProductStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartTest {
    @Test
    void groupsByNoteAndMergesEditedLinesWithinQuantityLimit() {
        var cart = new Cart();
        Product product = product(35000, ProductStatus.AVAILABLE);
        assertTrue(cart.add(product, 2, " Ít cay "));
        assertTrue(cart.add(product, 1, "Ít cay"));
        assertTrue(cart.add(product, 1, null));
        assertEquals(2, cart.lines().size());
        assertEquals(BigDecimal.valueOf(140000), cart.total());

        long id = cart.lines().get(1).id();
        assertThrows(IllegalArgumentException.class, () -> cart.update(id, product, 97, "Ít cay"));
        assertThrows(IllegalArgumentException.class, () -> cart.add(product, 0, ""));
        assertThrows(IllegalArgumentException.class, () -> cart.add(product, 1, "x".repeat(251)));
        assertEquals(2, cart.lines().size());
        assertEquals(BigDecimal.valueOf(140000), cart.total());
        assertTrue(cart.update(id, product, 4, "Ít cay"));
        assertEquals(1, cart.lines().size());
        assertEquals(7, cart.line(id).quantity());
        cart.remove(id);
        assertEquals(BigDecimal.ZERO, cart.total());
    }

    @Test
    void requiresApprovalForTheExactPricesAndCartShown() {
        var cart = new Cart();
        var original = product(35000, ProductStatus.AVAILABLE);
        var increased = product(40000, ProductStatus.AVAILABLE);
        var increasedAgain = product(45000, ProductStatus.AVAILABLE);
        cart.add(original, 2, "");
        cart.add(increased, 1, "Ít cay");
        assertEquals(BigDecimal.valueOf(105000), cart.total());
        var quote = cart.review(Map.of(1L, increased));
        assertEquals(BigDecimal.valueOf(120000), quote.getTotal());
        assertFalse(cart.confirm(quote.token(), Map.of(1L, increasedAgain)));
        assertEquals(BigDecimal.valueOf(105000), cart.total());
        var refreshed = cart.review(Map.of(1L, increasedAgain));
        assertNotEquals(quote.token(), refreshed.token());
        assertTrue(cart.update(cart.lines().get(0).id(), increasedAgain, 1, ""));
        assertFalse(cart.confirm(refreshed.token(), Map.of(1L, increasedAgain)));
        assertTrue(cart.confirm(cart.review(Map.of(1L, increasedAgain)).token(), Map.of(1L, increasedAgain)));
        assertEquals(BigDecimal.valueOf(90000), cart.total());
        assertNull(cart.review(Map.of(1L, increasedAgain)).token());
        assertTrue(cart.review(Map.of(1L, original)).lines().get(0).isPriceChanged());
    }

    @Test
    void blocksAnEmptyCartAndUnavailableProducts() {
        var cart = new Cart();
        assertTrue(cart.review(Map.of()).blocked());
        var unavailable = product(35000, ProductStatus.OUT_OF_STOCK);
        assertFalse(cart.add(unavailable, 1, ""));
        cart.add(product(35000, ProductStatus.AVAILABLE), 1, "");
        var quote = cart.review(Map.of(1L, product(40000, ProductStatus.AVAILABLE)));
        assertFalse(cart.update(cart.lines().get(0).id(), unavailable, 2, ""));
        assertFalse(cart.confirm(quote.token(), Map.of()));
        assertTrue(cart.review(Map.of()).blocked());
        assertEquals(BigDecimal.valueOf(35000), cart.total());
    }

    @Test
    void completingAnOldCheckoutKeepsTheNewCart() {
        var cart = new Cart();
        var product = product(35000, ProductStatus.AVAILABLE);
        cart.add(product, 1, "");
        String first = cart.checkoutToken();
        assertEquals(first, cart.checkoutToken());
        cart.add(product, 1, "");
        assertFalse(cart.matchesCheckout(first));
        String second = cart.checkoutToken();
        cart.completeCheckout(first);
        assertEquals(BigDecimal.valueOf(70000), cart.total());
        cart.completeCheckout(second);
        assertTrue(cart.lines().isEmpty());
        assertNotEquals(second, cart.checkoutToken());
    }

    private static Product product(int price, ProductStatus status) {
        return new Product(1, 1, "Món chính", "Gà giòn", "", BigDecimal.valueOf(price), status, null, null);
    }
}
