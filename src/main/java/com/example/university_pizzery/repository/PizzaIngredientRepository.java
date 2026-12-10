package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.PizzaIngredient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PizzaIngredientRepository extends JpaRepository<PizzaIngredient, Integer> {

    @EntityGraph(attributePaths = "ingredient")
    List<PizzaIngredient> findByPizzaId(Integer pizzaId);

    void deleteByPizzaId(Integer pizzaId);

    boolean existsByIngredientId(Integer ingredientId);
}