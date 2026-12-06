package com.fastfood.service;

import com.fastfood.model.Product;
import com.fastfood.model.ProductStatus;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Cart {
    public static final int MAX_QUANTITY = 99;
    public static final int MAX_NOTE_LENGTH = 250;

    private final Map<Long, Line> lines = new LinkedHashMap<>();
    private long nextId = 1;
    private Review quoted;
    private String checkoutToken;

    public List<Line> lines() {
        return List.copyOf(lines.values());
    }

    public List<Long> productIds() {
        return lines.values().stream().map(Line::productId).distinct().toList();
    }

    public String checkoutToken() {
        if (checkoutToken == null) {
            checkoutToken = UUID.randomUUID().toString();
        }
        return checkoutToken;
    }

    public boolean matchesCheckout(String token) {
        return checkoutToken != null && checkoutToken.equals(token);
    }

    public void completeCheckout(String token) {
        if (matchesCheckout(token)) {
            lines.clear();
            invalidateQuotes();
        }
    }

    public Line line(long id) {
        Line line = lines.get(id);
        if (line == null) {
            throw new IllegalArgumentException("Dòng giỏ hàng không còn tồn tại.");
        }
        return line;
    }

    public BigDecimal total() {
        return lines.values().stream().map(Line::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean add(Product product, int quantity, String note) {
        note = validate(quantity, note);
        if (product == null || product.status() != ProductStatus.AVAILABLE) {
            return false;
        }
        long productId = product.id();
        Line match = matchingLine(productId, note, 0);
        if (match != null) {
            quantity += match.quantity();
            validate(quantity, note);
        }
        BigDecimal acceptedPrice = lines.values().stream().filter(line -> line.productId() == productId)
                .map(Line::unitPrice).findFirst().orElse(product.price());
        long id = match == null ? nextId++ : match.id();
        lines.put(id, new Line(id, productId, product.name(), acceptedPrice, quantity, note));
        invalidateQuotes();
        return true;
    }

    public boolean update(long id, Product product, int quantity, String note) {
        note = validate(quantity, note);
        Line previous = line(id);
        if (product == null || product.status() != ProductStatus.AVAILABLE || product.id() != previous.productId()) {
            return false;
        }
        Line match = matchingLine(previous.productId(), note, id);
        if (match != null) {
            quantity += match.quantity();
            validate(quantity, note);
            lines.remove(match.id());
        }
        lines.put(id, new Line(id, previous.productId(), previous.name(), previous.unitPrice(), quantity, note));
        invalidateQuotes();
        return true;
    }

    public void remove(long id) {
        line(id);
        lines.remove(id);
        invalidateQuotes();
    }

    public Review review(Map<Long, Product> products) {
        List<ReviewLine> rows = lines.values().stream().map(line -> {
            Product product = products.get(line.productId());
            BigDecimal price = product != null && product.status() == ProductStatus.AVAILABLE ? product.price() : null;
            return new ReviewLine(line, price);
        }).toList();
        boolean blocked = rows.isEmpty() || rows.stream().anyMatch(row -> !row.isAvailable());
        boolean priceChanged = rows.stream().anyMatch(ReviewLine::isPriceChanged);
        String token = null;
        if (!blocked && priceChanged) {
            token = quoted != null && quoted.lines().equals(rows) ? quoted.token() : UUID.randomUUID().toString();
        }
        quoted = new Review(rows, blocked, token);
        return quoted;
    }

    public boolean confirm(String token, Map<Long, Product> products) {
        Review current = review(products);
        if (current.token() == null || !current.token().equals(token)) {
            return false;
        }
        for (ReviewLine row : current.lines()) {
            Line line = row.line();
            lines.put(line.id(), new Line(line.id(), line.productId(), line.name(), row.currentPrice(),
                    line.quantity(), line.note()));
        }
        invalidateQuotes();
        return true;
    }

    private void invalidateQuotes() {
        quoted = null;
        checkoutToken = null;
    }

    private Line matchingLine(long productId, String note, long excludedId) {
        return lines.values().stream().filter(line -> line.id() != excludedId
                && line.productId() == productId && line.note().equals(note)).findFirst().orElse(null);
    }

    private static String validate(int quantity, String note) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Số lượng mỗi dòng phải từ 1 đến " + MAX_QUANTITY + ".");
        }
        String trimmed = note == null ? "" : note.strip();
        if (trimmed.length() > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException("Ghi chú tối đa " + MAX_NOTE_LENGTH + " ký tự.");
        }
        return trimmed;
    }

    public record Line(long id, long productId, String name, BigDecimal unitPrice, int quantity, String note) {
        public long getId() { return id; }
        public String getName() { return name; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
        public String getNote() { return note; }
        public BigDecimal getSubtotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    }

    public record ReviewLine(Line line, BigDecimal currentPrice) {
        public Line getLine() { return line; }
        public BigDecimal getCurrentPrice() { return currentPrice; }
        public boolean isAvailable() { return currentPrice != null; }
        public boolean isPriceChanged() { return isAvailable() && currentPrice.compareTo(line.unitPrice()) != 0; }
        public BigDecimal getSubtotal() { return currentPrice.multiply(BigDecimal.valueOf(line.quantity())); }
    }

    public record Review(List<ReviewLine> lines, boolean blocked, String token) {
        public List<ReviewLine> getLines() { return lines; }
        public boolean isBlocked() { return blocked; }
        public String getToken() { return token; }
        public boolean isReady() { return !blocked && token == null; }
        public BigDecimal getTotal() {
            return lines.stream().filter(ReviewLine::isAvailable).map(ReviewLine::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}
