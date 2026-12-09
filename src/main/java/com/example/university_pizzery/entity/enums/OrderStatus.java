package com.example.university_pizzery.entity.enums;

public enum OrderStatus {
    NEW("Nová"),
    PREPARING("V príprave"),
    READY("Pripravená"),
    DELIVERING("Na rozvoze"),
    DELIVERED("Doručená"),
    CANCELLED("Zrušená");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}