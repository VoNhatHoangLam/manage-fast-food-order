package com.fastfood.model;

public enum PaymentMethod {
    CASH("Tiền mặt"),
    MOCK_QR("QR mô phỏng");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
