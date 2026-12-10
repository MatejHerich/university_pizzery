package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.PizzaSize;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Integer> {

    @EntityGraph(attributePaths = "size")
    List<PizzaSize> findByPizzaIdAndActiveTrueOrderBySizeDiameterCmAsc(Integer pizzaId);

    @EntityGraph(attributePaths = "size")
    List<PizzaSize> findByPizzaIdOrderBySizeDiameterCmAsc(Integer pizzaId);

    Optional<PizzaSize> findByPizzaIdAndSizeId(Integer pizzaId, Integer sizeId);
}