package com.example.university_pizzery.dto.cart;

import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    private final List<CartItemDto> items;
    private final int totalQuantity;
    private final BigDecimal totalPrice;
    private final boolean hasUnavailableItems;

    public CartDto(List<CartItemDto> items, int totalQuantity, BigDecimal totalPrice, boolean hasUnavailableItems) {
        this.items = items;
        this.totalQuantity = totalQuantity;
        this.totalPrice = totalPrice;
        this.hasUnavailableItems = hasUnavailableItems;
    }

    public static CartDto from(List<CartItemDto> items) {
        int totalQuantity = items.stream()
                .mapToInt(CartItemDto::getQuantity)
                .sum();

        BigDecimal totalPrice = items.stream()
                .map(CartItemDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean hasUnavailable = items.stream()
                .anyMatch(item -> !item.isAvailable());

        return new CartDto(items, totalQuantity, totalPrice, hasUnavailable);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItemDto> getItems() {
        return items;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public boolean isHasUnavailableItems() {
        return hasUnavailableItems;
    }
}