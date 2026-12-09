package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.pizza.IngredientDto;
import com.example.university_pizzery.dto.pizza.PizzaCardDto;
import com.example.university_pizzery.dto.pizza.PizzaDetailDto;
import com.example.university_pizzery.dto.pizza.PizzaSizeDto;
import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.Tag;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.PizzaIngredientRepository;
import com.example.university_pizzery.repository.PizzaRepository;
import com.example.university_pizzery.repository.PizzaSizeRepository;
import com.example.university_pizzery.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PizzaService {

    private final PizzaRepository pizzaRepository;
    private final PizzaSizeRepository pizzaSizeRepository;
    private final PizzaIngredientRepository pizzaIngredientRepository;
    private final TagRepository tagRepository;

    public PizzaService(PizzaRepository pizzaRepository,
                        PizzaSizeRepository pizzaSizeRepository,
                        PizzaIngredientRepository pizzaIngredientRepository,
                        TagRepository tagRepository) {
        this.pizzaRepository = pizzaRepository;
        this.pizzaSizeRepository = pizzaSizeRepository;
        this.pizzaIngredientRepository = pizzaIngredientRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<PizzaCardDto> findActivePizzas(String keyword, Integer tagId) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;

        return pizzaRepository.searchActivePizzas(normalizedKeyword, tagId).stream()
                .map(this::toCardDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PizzaDetailDto findActivePizzaDetailBySlug(String slug) {
        Pizza pizza = pizzaRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", slug));

        return toDetailDto(pizza);
    }

    @Transactional(readOnly = true)
    public List<Tag> findAllTags() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    private PizzaCardDto toCardDto(Pizza pizza) {
        List<PizzaSizeDto> sizes = loadActiveSizes(pizza.getId());
        List<IngredientDto> ingredients = loadIngredients(pizza.getId());
        return PizzaCardDto.from(pizza, sizes, ingredients);
    }

    private PizzaDetailDto toDetailDto(Pizza pizza) {
        List<PizzaSizeDto> sizes = loadActiveSizes(pizza.getId());
        List<IngredientDto> ingredients = loadIngredients(pizza.getId());
        return PizzaDetailDto.from(pizza, sizes, ingredients);
    }

    private List<PizzaSizeDto> loadActiveSizes(Integer pizzaId) {
        return pizzaSizeRepository.findByPizzaIdAndActiveTrueOrderBySizeDiameterCmAsc(pizzaId).stream()
                .map(PizzaSizeDto::from)
                .toList();
    }

    private List<IngredientDto> loadIngredients(Integer pizzaId) {
        return pizzaIngredientRepository.findByPizzaId(pizzaId).stream()
                .map(pi -> IngredientDto.from(pi.getIngredient()))
                .toList();
    }
}