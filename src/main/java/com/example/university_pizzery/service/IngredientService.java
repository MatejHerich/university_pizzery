package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.manage.IngredientForm;
import com.example.university_pizzery.dto.pizza.IngredientDto;
import com.example.university_pizzery.entity.Ingredient;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.DuplicateNameException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.IngredientRepository;
import com.example.university_pizzery.repository.PizzaIngredientRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@PreAuthorize("hasAnyRole('COOK', 'MANAGER')")
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final PizzaIngredientRepository pizzaIngredientRepository;

    public IngredientService(IngredientRepository ingredientRepository,
                             PizzaIngredientRepository pizzaIngredientRepository) {
        this.ingredientRepository = ingredientRepository;
        this.pizzaIngredientRepository = pizzaIngredientRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientDto> findAll() {
        return ingredientRepository.findAllByOrderByIsBaseDescNameAsc().stream()
                .map(IngredientDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public IngredientForm getEditForm(Integer id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Ingrediencia", id));
        return IngredientForm.from(ingredient);
    }

    @Transactional
    public void create(IngredientForm form) {
        String name = form.getName().trim();
        if (ingredientRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("Ingrediencia s názvom \"" + name + "\" už existuje.");
        }

        Ingredient ingredient = new Ingredient();
        applyForm(ingredient, form, name);
        ingredientRepository.save(ingredient);
    }

    @Transactional
    public void update(Integer id, IngredientForm form) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Ingrediencia", id));

        String name = form.getName().trim();
        if (ingredientRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateNameException("Ingrediencia s názvom \"" + name + "\" už existuje.");
        }

        applyForm(ingredient, form, name);
        ingredientRepository.save(ingredient);
    }

    @Transactional
    public void delete(Integer id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Ingrediencia", id));

        if (pizzaIngredientRepository.existsByIngredientId(id)) {
            throw new BusinessRuleException(
                    "Ingredienciu \"" + ingredient.getName() + "\" nemožno odstrániť, pretože sa používa na pizzi."
            );
        }

        ingredientRepository.delete(ingredient);
    }

    private void applyForm(Ingredient ingredient, IngredientForm form, String normalizedName) {
        ingredient.setName(normalizedName);
        ingredient.setDescription(
                form.getDescription() != null && !form.getDescription().isBlank()
                        ? form.getDescription().trim()
                        : null
        );
        ingredient.setIsVegan(form.isVegan());
        ingredient.setIsVegetarian(form.isVegan() || form.isVegetarian());
        ingredient.setIsSpicy(form.isSpicy());
        ingredient.setIsBase(form.isBase());
    }
}