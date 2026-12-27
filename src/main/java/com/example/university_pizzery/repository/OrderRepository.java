package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.Order;
import com.example.university_pizzery.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Integer customerId);
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    Optional<Order> findByIdAndCustomerId(Integer id, Integer customerId);
    List<Order> findByStatusOrderByCreatedAtAsc(OrderStatus status);
    List<Order> findByStatusInOrderByCreatedAtAsc(Collection<OrderStatus> statuses);
    List<Order> findByCookIdAndStatusOrderByAcceptedAtAsc(Integer cookId, OrderStatus status);
    List<Order> findByCourierIdAndStatusOrderByPickedUpAtAsc(Integer courierId, OrderStatus status);
    long countByStatus(OrderStatus status);
    boolean existsByCustomerIdAndStatus(Integer customerId, OrderStatus status);
}