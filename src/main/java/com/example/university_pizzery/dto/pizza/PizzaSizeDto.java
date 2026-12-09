package com.example.university_pizzery.dto.pizza;

import com.example.university_pizzery.entity.PizzaSize;
import java.math.BigDecimal;

public class PizzaSizeDto {

    private final Integer id;
    private final Integer sizeId;
    private final String sizeName;
    private final Integer diameterCm;
    private final BigDecimal price;
    private final boolean active;

    public PizzaSizeDto(Integer id, Integer sizeId, String sizeName,
                        Integer diameterCm, BigDecimal price, boolean active) {
        this.id = id;
        this.sizeId = sizeId;
        this.sizeName = sizeName;
        this.diameterCm = diameterCm;
        this.price = price;
        this.active = active;
    }

    public static PizzaSizeDto from(PizzaSize pizzaSize) {
        return new PizzaSizeDto(
                pizzaSize.getId(),
                pizzaSize.getSize().getId(),
                pizzaSize.getSize().getName(),
                pizzaSize.getSize().getDiameterCm(),
                pizzaSize.getPrice(),
                Boolean.TRUE.equals(pizzaSize.getActive())
        );
    }

    public Integer getId() {
        return id;
    }

    public Integer getSizeId() {
        return sizeId;
    }

    public String getSizeName() {
        return sizeName;
    }

    public Integer getDiameterCm() {
        return diameterCm;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}