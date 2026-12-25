package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    @EntityGraph(attributePaths = {"pizzaSize", "pizzaSize.pizza", "pizzaSize.size"})
    List<CartItem> findByCustomerIdOrderByIdAsc(Integer customerId);
    Optional<CartItem> findByIdAndCustomerId(Integer id, Integer customerId);
    Optional<CartItem> findByCustomerIdAndPizzaSizeId(Integer customerId, Integer pizzaSizeId);
    void deleteByCustomerId(Integer customerId);
    int countByCustomerId(Integer customerId);
}