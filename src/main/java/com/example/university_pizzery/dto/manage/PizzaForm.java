package com.example.university_pizzery.dto.manage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PizzaForm {

    @NotBlank(message = "Názov pizze je povinný.")
    @Size(max = 45, message = "Názov pizze môže mať najviac 45 znakov.")
    private String name;

    @Size(max = 255, message = "Popis môže mať najviac 255 znakov.")
    private String description;

    @Size(max = 100, message = "Slug môže mať najviac 100 znakov.")
    private String slug;

    @NotBlank(message = "URL obrázka je povinná.")
    @Size(max = 255, message = "URL obrázka môže mať najviac 255 znakov.")
    private String imageUrl;

    @NotEmpty(message = "Vyberte aspoň jednu ingredienciu.")
    private List<Integer> ingredientIds = new ArrayList<>();

    private List<Integer> tagIds = new ArrayList<>();

    //(prázdna/null = veľkosť sa neponúka)
    private Map<Integer, BigDecimal> sizePrices = new LinkedHashMap<>();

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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<Integer> getIngredientIds() {
        return ingredientIds;
    }

    public void setIngredientIds(List<Integer> ingredientIds) {
        this.ingredientIds = ingredientIds != null ? ingredientIds : new ArrayList<>();
    }

    public List<Integer> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Integer> tagIds) {
        this.tagIds = tagIds != null ? tagIds : new ArrayList<>();
    }

    public Map<Integer, BigDecimal> getSizePrices() {
        return sizePrices;
    }

    public void setSizePrices(Map<Integer, BigDecimal> sizePrices) {
        this.sizePrices = sizePrices != null ? sizePrices : new LinkedHashMap<>();
    }
}