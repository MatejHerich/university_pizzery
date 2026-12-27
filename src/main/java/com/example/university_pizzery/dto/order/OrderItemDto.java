package com.example.university_pizzery.dto.order;

import com.example.university_pizzery.entity.OrderPizza;

import java.math.BigDecimal;

public class OrderItemDto {

    private final Integer id;
    private final String pizzaName;
    private final String sizeName;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final BigDecimal lineTotal;

    public OrderItemDto(Integer id, String pizzaName, String sizeName,
                        BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
        this.id = id;
        this.pizzaName = pizzaName;
        this.sizeName = sizeName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
    }

    public static OrderItemDto from(OrderPizza item) {
        BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderItemDto(
                item.getId(),
                item.getPizzaName(),
                item.getSizeName(),
                item.getUnitPrice(),
                item.getQuantity(),
                lineTotal
        );
    }

    public Integer getId() {
        return id;
    }

    public String getPizzaName() {
        return pizzaName;
    }

    public String getSizeName() {
        return sizeName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}