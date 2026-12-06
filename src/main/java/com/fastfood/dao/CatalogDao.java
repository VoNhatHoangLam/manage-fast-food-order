package com.fastfood.dao;

import com.fastfood.model.Category;
import com.fastfood.model.Product;
import com.fastfood.model.ProductStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CatalogDao {
    private static final String PRODUCT_SELECT = """
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description,
                   p.price, p.status, p.image_url, p.image_file
            FROM products p JOIN categories c ON p.category_id = c.id
            WHERE p.deleted_at IS NULL
            """;
    private static final String PUBLIC_PRODUCTS = " AND p.status IN ('AVAILABLE', 'OUT_OF_STOCK')";

    private final DataSource dataSource;

    public CatalogDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Category> categories(String search) throws SQLException {
        String sql = "SELECT id, name, description FROM categories WHERE name LIKE ? ESCAPE '!' ORDER BY id";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, contains(search));
            try (var rows = statement.executeQuery()) {
                var categories = new ArrayList<Category>();
                while (rows.next()) {
                    categories.add(category(rows));
                }
                return categories;
            }
        }
    }

    public Optional<Category> category(long id) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("SELECT id, name, description FROM categories WHERE id = ?")) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(category(rows)) : Optional.empty();
            }
        }
    }

    public boolean saveCategory(Category category) throws SQLException {
        boolean editing = category.id() > 0;
        String sql = editing ? "UPDATE categories SET name = ?, description = ? WHERE id = ?"
                : "INSERT INTO categories (name, description) VALUES (?, ?)";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.name());
            statement.setString(2, category.description());
            if (editing) {
                statement.setLong(3, category.id());
            }
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteCategory(long id) throws SQLException {
        return updateById("DELETE FROM categories WHERE id = ?", id);
    }

    public List<Product> products(boolean publicOnly, String search, long categoryId, int limit, long offset)
            throws SQLException {
        String sql = PRODUCT_SELECT + (publicOnly ? PUBLIC_PRODUCTS : "") + """
                 AND p.name LIKE ? ESCAPE '!' AND (? = 0 OR p.category_id = ?)
                 ORDER BY p.id DESC LIMIT ? OFFSET ?
                """;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, contains(search));
            statement.setLong(2, categoryId);
            statement.setLong(3, categoryId);
            statement.setInt(4, limit);
            statement.setLong(5, offset);
            try (var rows = statement.executeQuery()) {
                var products = new ArrayList<Product>();
                while (rows.next()) {
                    products.add(product(rows));
                }
                return products;
            }
        }
    }

    public Optional<Product> product(boolean publicOnly, long id) throws SQLException {
        String sql = PRODUCT_SELECT + (publicOnly ? PUBLIC_PRODUCTS : "") + " AND p.id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(product(rows)) : Optional.empty();
            }
        }
    }

    public Map<Long, Product> availableProducts(Collection<Long> ids) throws SQLException {
        if (ids.isEmpty()) {
            return Map.of();
        }
        try (var connection = dataSource.getConnection()) {
            return availableProducts(connection, ids, false);
        }
    }

    public Map<Long, Product> lockAvailableProducts(Connection connection, Collection<Long> ids) throws SQLException {
        return availableProducts(connection, ids, true);
    }

    private static Map<Long, Product> availableProducts(Connection connection, Collection<Long> ids, boolean lock)
            throws SQLException {
        if (ids.isEmpty()) {
            return Map.of();
        }
        String sql = PRODUCT_SELECT + " AND p.status = 'AVAILABLE' AND p.id IN ("
                + String.join(",", Collections.nCopies(ids.size(), "?")) + ")"
                + (lock ? " ORDER BY p.id FOR UPDATE" : "");
        try (var statement = connection.prepareStatement(sql)) {
            int next = 1;
            for (long id : ids) {
                statement.setLong(next++, id);
            }
            var products = new HashMap<Long, Product>();
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    Product product = product(rows);
                    products.put(product.id(), product);
                }
            }
            return products;
        }
    }

    public boolean saveProduct(Product product, boolean keepImage) throws SQLException {
        boolean editing = product.id() > 0;
        String fields = "category_id = ?, name = ?, description = ?, price = ?, status = ?";
        if (!keepImage) {
            fields += ", image_url = ?, image_file = ?";
        }
        String sql = editing ? "UPDATE products SET " + fields + " WHERE id = ? AND deleted_at IS NULL"
                : "INSERT INTO products SET " + fields;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, product.categoryId());
            statement.setString(2, product.name());
            statement.setString(3, product.description());
            statement.setBigDecimal(4, product.price());
            statement.setString(5, product.status().name());
            int next = 6;
            if (!keepImage) {
                statement.setString(next++, product.imageUrl());
                statement.setString(next++, product.imageFile());
            }
            if (editing) {
                statement.setLong(next, product.id());
            }
            return statement.executeUpdate() == 1;
        }
    }

    public boolean softDeleteProduct(long id) throws SQLException {
        return updateById("UPDATE products SET deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND deleted_at IS NULL", id);
    }

    private boolean updateById(String sql, long id) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static Category category(ResultSet rows) throws SQLException {
        return new Category(rows.getLong("id"), rows.getString("name"), rows.getString("description"));
    }

    private static Product product(ResultSet rows) throws SQLException {
        return new Product(rows.getLong("id"), rows.getLong("category_id"), rows.getString("category_name"),
                rows.getString("name"), rows.getString("description"), rows.getBigDecimal("price"),
                ProductStatus.valueOf(rows.getString("status")), rows.getString("image_url"), rows.getString("image_file"));
    }

    private static String contains(String search) {
        return "%" + search.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
