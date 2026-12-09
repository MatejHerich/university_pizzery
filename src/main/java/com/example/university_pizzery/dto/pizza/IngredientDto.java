package com.example.university_pizzery.dto.pizza;

import com.example.university_pizzery.entity.Ingredient;

public class IngredientDto {

    private final Integer id;
    private final String name;
    private final String description;
    private final boolean vegan;
    private final boolean vegetarian;
    private final boolean spicy;
    private final boolean base;

    public IngredientDto(Integer id, String name, String description,
                         boolean vegan, boolean vegetarian, boolean spicy, boolean base) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.spicy = spicy;
        this.base = base;
    }

    public static IngredientDto from(Ingredient ingredient) {
        return new IngredientDto(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getDescription(),
                Boolean.TRUE.equals(ingredient.getIsVegan()),
                Boolean.TRUE.equals(ingredient.getIsVegetarian()),
                Boolean.TRUE.equals(ingredient.getIsSpicy()),
                Boolean.TRUE.equals(ingredient.getIsBase())
        );
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isVegan() {
        return vegan;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public boolean isSpicy() {
        return spicy;
    }

    public boolean isBase() {
        return base;
    }
}