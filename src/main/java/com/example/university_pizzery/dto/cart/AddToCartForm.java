package com.example.university_pizzery.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AddToCartForm {

    @NotNull(message = "Vyberte veľkosť pizze.")
    private Integer pizzaSizeId;

    @NotNull(message = "Zadajte množstvo.")
    @Min(value = 1, message = "Minimálne množstvo je 1 kus.")
    @Max(value = 20, message = "Maximálne množstvo jednej položky je 20 kusov.")
    private Integer quantity = 1;

    public Integer getPizzaSizeId() {
        return pizzaSizeId;
    }

    public void setPizzaSizeId(Integer pizzaSizeId) {
        this.pizzaSizeId = pizzaSizeId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}