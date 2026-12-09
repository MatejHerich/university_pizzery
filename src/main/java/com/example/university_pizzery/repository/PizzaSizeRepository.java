package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.PizzaSize;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Integer> {
    List<PizzaSize> findByPizzaIdAndActiveTrueOrderBySizeDiameterCmAsc(Integer pizzaId);
    List<PizzaSize> findByPizzaIdOrderBySizeDiameterCmAsc(Integer pizzaId);
    Optional<PizzaSize> findByPizzaIdAndSizeId(Integer pizzaId, Integer sizeId);
}