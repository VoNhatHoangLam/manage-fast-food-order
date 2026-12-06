package com.fastfood.model;

import java.math.BigDecimal;

public record OrderReceipt(String code, String status, BigDecimal total, PaymentMethod method, String paymentStatus) {
    public String getCode() { return code; }
    public String getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public PaymentMethod getMethod() { return method; }
    public String getPaymentStatus() { return paymentStatus; }
}
