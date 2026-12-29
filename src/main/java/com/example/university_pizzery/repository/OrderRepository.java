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
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    List<Order> findByStatusOrderByCreatedAtAsc(OrderStatus status);
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    List<Order> findByStatusInOrderByCreatedAtAsc(Collection<OrderStatus> statuses);
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    List<Order> findByCookIdAndStatusOrderByAcceptedAtAsc(Integer cookId, OrderStatus status);
    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    List<Order> findByCourierIdAndStatusOrderByPickedUpAtAsc(Integer courierId, OrderStatus status);
    Optional<Order> findFirstByStatusOrderByIdDesc(OrderStatus status);
    long countByStatus(OrderStatus status);
    boolean existsByCustomerIdAndStatus(Integer customerId, OrderStatus status);
    @EntityGraph(attributePaths = {"cook", "courier"})
    List<Order> findTop10ByStatusOrderByDeliveredAtDesc(OrderStatus status);
    @EntityGraph(attributePaths = {"cook", "courier"})
    List<Order> findTop10ByCourierIdAndStatusOrderByDeliveredAtDesc(Integer courierId, OrderStatus status);
}