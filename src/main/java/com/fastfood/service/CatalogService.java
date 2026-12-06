package com.fastfood.service;

import com.fastfood.dao.CatalogDao;
import com.fastfood.model.Category;
import com.fastfood.model.Product;
import com.fastfood.model.ProductStatus;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CatalogService {
    private static final int PAGE_SIZE = 12;
    private final CatalogDao catalog;
    private final ProductImages images;

    public CatalogService(CatalogDao catalog, ProductImages images) {
        this.catalog = catalog;
        this.images = images;
    }

    public List<Category> categories(String search) throws SQLException {
        return catalog.categories(text(search, 120, false));
    }

    public Optional<Category> category(long id) throws SQLException {
        return catalog.category(id);
    }

    public boolean saveCategory(long id, String name, String description) throws SQLException {
        return catalog.saveCategory(new Category(id, text(name, 100, true), text(description, 500, false)));
    }

    public boolean deleteCategory(long id) throws SQLException {
        return catalog.deleteCategory(id);
    }

    public ProductPage products(boolean publicOnly, String search, long categoryId, int page) throws SQLException {
        var rows = catalog.products(publicOnly, text(search, 120, false), categoryId,
                PAGE_SIZE + 1, (page - 1L) * PAGE_SIZE);
        boolean hasNext = rows.size() > PAGE_SIZE;
        return new ProductPage(hasNext ? rows.subList(0, PAGE_SIZE) : rows, hasNext);
    }

    public List<Product> featuredProducts() throws SQLException {
        return catalog.products(true, "", 0, 3, 0);
    }

    public Optional<Product> product(boolean publicOnly, long id) throws SQLException {
        return catalog.product(publicOnly, id);
    }

    public Map<Long, Product> availableProducts(Collection<Long> ids) throws SQLException {
        return catalog.availableProducts(ids);
    }

    public boolean saveProduct(ProductInput input, InputStream upload) throws SQLException, IOException {
        String name = text(input.name(), 120, true);
        String description = text(input.description(), 2000, false);
        if (input.price() == null || !input.price().matches("[0-9]{1,12}") || new BigDecimal(input.price()).signum() == 0) {
            throw new IllegalArgumentException("Giá phải là số nguyên dương tối đa 12 chữ số.");
        }
        if (input.categoryId() <= 0 || input.status() == null) {
            throw new IllegalArgumentException("Chọn danh mục và trạng thái hợp lệ.");
        }
        String url = imageUrl(input.imageUrl());
        if ((upload != null && url != null) || (input.removeImage() && (upload != null || url != null))) {
            throw new IllegalArgumentException("Chỉ chọn một thao tác cho ảnh chính.");
        }
        String file = upload == null ? null : images.save(upload);
        var product = new Product(input.id(), input.categoryId(), null, name, description, new BigDecimal(input.price()),
                input.status(), url, file);
        boolean keepImage = input.id() > 0 && !input.removeImage() && url == null && file == null;
        boolean saved = false;
        try {
            saved = catalog.saveProduct(product, keepImage);
            return saved;
        } finally {
            if (!saved && file != null) {
                images.discard(file);
            }
        }
    }

    public boolean softDeleteProduct(long id) throws SQLException {
        return catalog.softDeleteProduct(id);
    }

    public Optional<Path> productImage(boolean publicOnly, long id) throws SQLException {
        return catalog.product(publicOnly, id).flatMap(product -> images.find(product.imageFile()));
    }

    private static String text(String input, int max, boolean required) {
        String result = input == null ? "" : input.strip();
        if ((required && result.isEmpty()) || result.codePointCount(0, result.length()) > max) {
            throw new IllegalArgumentException("Nhập đủ trường bắt buộc và kiểm tra độ dài văn bản.");
        }
        return result;
    }

    private static String imageUrl(String input) {
        String value = text(input, 2048, false);
        if (value.isEmpty()) {
            return null;
        }
        URI url = URI.create(value);
        if (!("https".equalsIgnoreCase(url.getScheme()) || "http".equalsIgnoreCase(url.getScheme()))
                || url.getHost() == null || url.getUserInfo() != null) {
            throw new IllegalArgumentException("URL ảnh phải dùng HTTP hoặc HTTPS và có tên máy chủ hợp lệ.");
        }
        return value;
    }

    public record ProductInput(long id, long categoryId, String name, String description, String price,
                               ProductStatus status, String imageUrl, boolean removeImage) {
    }

    public record ProductPage(List<Product> items, boolean hasNext) {
    }
}
