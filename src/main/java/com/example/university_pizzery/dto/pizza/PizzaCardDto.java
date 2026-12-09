package com.example.university_pizzery.dto.pizza;

import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.Tag;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public class PizzaCardDto {

    private final Integer id;
    private final String name;
    private final String description;
    private final String slug;
    private final String imageUrl;
    private final BigDecimal minPrice;
    private final List<String> tags;
    private final boolean vegan;
    private final boolean vegetarian;
    private final boolean spicy;

    public PizzaCardDto(Integer id, String name, String description, String slug, String imageUrl,
                        BigDecimal minPrice, List<String> tags, boolean vegan, boolean vegetarian, boolean spicy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.slug = slug;
        this.imageUrl = imageUrl;
        this.minPrice = minPrice;
        this.tags = tags;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.spicy = spicy;
    }

    public static PizzaCardDto from(Pizza pizza, List<PizzaSizeDto> activeSizes, List<IngredientDto> ingredients) {
        BigDecimal minPrice = activeSizes.stream()
                .map(PizzaSizeDto::getPrice)
                .min(Comparator.naturalOrder())
                .orElse(null);

        List<String> tagNames = pizza.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .toList();

        boolean vegan = !ingredients.isEmpty() && ingredients.stream().allMatch(IngredientDto::isVegan);
        boolean vegetarian = !ingredients.isEmpty() && ingredients.stream().allMatch(IngredientDto::isVegetarian);
        boolean spicy = ingredients.stream().anyMatch(IngredientDto::isSpicy);

        return new PizzaCardDto(
                pizza.getId(),
                pizza.getName(),
                pizza.getDescription(),
                pizza.getSlug(),
                pizza.getImageUrl(),
                minPrice,
                tagNames,
                vegan,
                vegetarian,
                spicy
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

    public String getSlug() {
        return slug;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public List<String> getTags() {
        return tags;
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
}