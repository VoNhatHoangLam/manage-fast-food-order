package com.fastfood.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public record CustomerOrder(Summary summary, String customerName, String customerPhone, Date completedAt, Date cancelledAt,
                            List<Item> items) {
    public Summary getSummary() { return summary; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public Date getCompletedAt() { return completedAt; }
    public Date getCancelledAt() { return cancelledAt; }
    public List<Item> getItems() { return items; }

    public record Summary(long id, OrderReceipt receipt, Date createdAt) {
        public long getId() { return id; }
        public OrderReceipt getReceipt() { return receipt; }
        public Date getCreatedAt() { return createdAt; }
    }

    public record Item(String name, String categoryName, BigDecimal unitPrice, int quantity, String note,
                       BigDecimal subtotal) {
        public String getName() { return name; }
        public String getCategoryName() { return categoryName; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
        public String getNote() { return note; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
