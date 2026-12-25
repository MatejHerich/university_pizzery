package com.example.university_pizzery.dto.cart;

import com.example.university_pizzery.entity.CartItem;
import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.PizzaSize;
import com.example.university_pizzery.entity.Size;

import java.math.BigDecimal;

public class CartItemDto {

    private final Integer id;
    private final Integer pizzaSizeId;
    private final String pizzaName;
    private final String pizzaSlug;
    private final String imageUrl;
    private final String sizeName;
    private final Integer diameterCm;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final BigDecimal lineTotal;
    private final boolean available;

    public CartItemDto(Integer id, Integer pizzaSizeId, String pizzaName, String pizzaSlug, String imageUrl,
                       String sizeName, Integer diameterCm, BigDecimal unitPrice, int quantity,
                       BigDecimal lineTotal, boolean available) {
        this.id = id;
        this.pizzaSizeId = pizzaSizeId;
        this.pizzaName = pizzaName;
        this.pizzaSlug = pizzaSlug;
        this.imageUrl = imageUrl;
        this.sizeName = sizeName;
        this.diameterCm = diameterCm;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
        this.available = available;
    }

    public static CartItemDto from(CartItem item) {
        PizzaSize ps = item.getPizzaSize();
        Pizza pizza = ps.getPizza();
        Size size = ps.getSize();
        BigDecimal unitPrice = ps.getPrice();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
        boolean available = Boolean.TRUE.equals(ps.getActive()) && !pizza.isDeleted();

        return new CartItemDto(
                item.getId(),
                ps.getId(),
                pizza.getName(),
                pizza.getSlug(),
                pizza.getImageUrl(),
                size.getName(),
                size.getDiameterCm(),
                unitPrice,
                item.getQuantity(),
                lineTotal,
                available
        );
    }

    public Integer getId() {
        return id;
    }

    public Integer getPizzaSizeId() {
        return pizzaSizeId;
    }

    public String getPizzaName() {
        return pizzaName;
    }

    public String getPizzaSlug() {
        return pizzaSlug;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getSizeName() {
        return sizeName;
    }

    public Integer getDiameterCm() {
        return diameterCm;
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

    public boolean isAvailable() {
        return available;
    }
}