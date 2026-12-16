package com.example.university_pizzery.dto.manage;

import com.example.university_pizzery.entity.Ingredient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IngredientForm {

    @NotBlank(message = "Názov ingrediencie je povinný.")
    @Size(max = 45, message = "Názov môže mať najviac 45 znakov.")
    private String name;

    @Size(max = 255, message = "Popis môže mať najviac 255 znakov.")
    private String description;

    private boolean vegan;
    private boolean vegetarian;
    private boolean spicy;
    private boolean base;

    public static IngredientForm from(Ingredient ingredient) {
        IngredientForm form = new IngredientForm();
        form.setName(ingredient.getName());
        form.setDescription(ingredient.getDescription());
        form.setVegan(Boolean.TRUE.equals(ingredient.getIsVegan()));
        form.setVegetarian(Boolean.TRUE.equals(ingredient.getIsVegetarian()));
        form.setSpicy(Boolean.TRUE.equals(ingredient.getIsSpicy()));
        form.setBase(Boolean.TRUE.equals(ingredient.getIsBase()));
        return form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isVegan() {
        return vegan;
    }

    public void setVegan(boolean vegan) {
        this.vegan = vegan;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public boolean isSpicy() {
        return spicy;
    }

    public void setSpicy(boolean spicy) {
        this.spicy = spicy;
    }

    public boolean isBase() {
        return base;
    }

    public void setBase(boolean base) {
        this.base = base;
    }
}