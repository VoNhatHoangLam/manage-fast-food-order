package com.fastfood.model;

import java.math.BigDecimal;

public record OrderReceipt(String code, String status, BigDecimal total, PaymentMethod method, String paymentStatus) {
    public String getCode() { return code; }
    public String getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public PaymentMethod getMethod() { return method; }
    public String getPaymentStatus() { return paymentStatus; }

    public String getStatusLabel() {
        return statusLabel(status);
    }

    public static String statusLabel(String status) {
        return switch (status) {
            case "ORDERED" -> "Đã đặt";
            case "PREPARING" -> "Đang chế biến";
            case "READY" -> "Sẵn sàng nhận";
            case "COMPLETED" -> "Đã hoàn thành";
            case "CANCELLED" -> "Đã hủy";
            default -> status;
        };
    }

    public String getPaymentStatusLabel() {
        return switch (paymentStatus) {
            case "UNPAID" -> "Chưa thanh toán";
            case "PAID" -> "Đã thanh toán";
            case "REFUNDED" -> "Đã hoàn tiền mô phỏng";
            default -> paymentStatus;
        };
    }
}
