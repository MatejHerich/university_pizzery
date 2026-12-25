package com.example.university_pizzery.dto.pizza;

import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.Tag;
import java.util.List;

public class PizzaDetailDto {

    private final Integer id;
    private final String name;
    private final String description;
    private final String slug;
    private final String imageUrl;
    private final boolean deleted;
    private final List<String> tags;
    private final List<IngredientDto> ingredients;
    private final List<PizzaSizeDto> sizes;
    private final boolean vegan;
    private final boolean vegetarian;
    private final boolean spicy;

    public PizzaDetailDto(Integer id, String name, String description, String slug, String imageUrl,
                          boolean deleted, List<String> tags, List<IngredientDto> ingredients,
                          List<PizzaSizeDto> sizes, boolean vegan, boolean vegetarian, boolean spicy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.slug = slug;
        this.imageUrl = imageUrl;
        this.deleted = deleted;
        this.tags = tags;
        this.ingredients = ingredients;
        this.sizes = sizes;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.spicy = spicy;
    }

    public static PizzaDetailDto from(Pizza pizza, List<PizzaSizeDto> sizes, List<IngredientDto> ingredients) {
        List<String> tagNames = pizza.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .toList();

        boolean vegan = !ingredients.isEmpty() && ingredients.stream().allMatch(IngredientDto::isVegan);
        boolean vegetarian = !ingredients.isEmpty() && ingredients.stream().allMatch(IngredientDto::isVegetarian);
        boolean spicy = ingredients.stream().anyMatch(IngredientDto::isSpicy);

        return new PizzaDetailDto(
                pizza.getId(),
                pizza.getName(),
                pizza.getDescription(),
                pizza.getSlug(),
                pizza.getImageUrl(),
                pizza.isDeleted(),
                tagNames,
                ingredients,
                sizes,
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

    public boolean isDeleted() {
        return deleted;
    }

    public List<String> getTags() {
        return tags;
    }

    public List<IngredientDto> getIngredients() {
        return ingredients;
    }

    public List<PizzaSizeDto> getSizes() {
        return sizes;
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