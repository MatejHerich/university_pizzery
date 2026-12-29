package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.order.OrderDto;
import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.entity.Order;
import com.example.university_pizzery.entity.enums.OrderStatus;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.CustomerRepository;
import com.example.university_pizzery.repository.OrderRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@PreAuthorize("hasAnyRole('COURIER', 'MANAGER')")
public class CourierOrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public CourierOrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findReadyOrders() {
        return orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.READY).stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findDeliveringOrders(Integer courierId, boolean isManager) {
        List<Order> orders = isManager
                ? orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.DELIVERING)
                : orderRepository.findByCourierIdAndStatusOrderByPickedUpAtAsc(courierId, OrderStatus.DELIVERING);

        return orders.stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findRecentlyDeliveredOrders(Integer courierId, boolean isManager) {
        List<Order> orders = isManager
                ? orderRepository.findTop10ByStatusOrderByDeliveredAtDesc(OrderStatus.DELIVERED)
                : orderRepository.findTop10ByCourierIdAndStatusOrderByDeliveredAtDesc(courierId, OrderStatus.DELIVERED);

        return orders.stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional
    public void pickUpOrder(Integer orderId, Integer courierId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        if (order.getStatus() != OrderStatus.READY) {
            throw new BusinessRuleException(
                    "Objednávku #" + orderId + " nemožno prevziať na rozvoz, pretože jej stav je \"" + order.getStatus().getLabel() + "\"."
            );
        }

        Customer courier = customerRepository.findById(courierId)
                .orElseThrow(() -> new ObjectNotFoundException("Kuriér", courierId));

        order.setStatus(OrderStatus.DELIVERING);
        order.setCourier(courier);
        order.setPickedUpAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void markAsDelivered(Integer orderId, Integer courierId, boolean isManager) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        if (order.getStatus() != OrderStatus.DELIVERING) {
            throw new BusinessRuleException(
                    "Objednávku #" + orderId + " nemožno označiť ako doručenú, pretože jej stav je \"" + order.getStatus().getLabel() + "\"."
            );
        }

        if (!isManager && (order.getCourier() == null || !order.getCourier().getId().equals(courierId))) {
            throw new BusinessRuleException("Objednávku #" + orderId + " rozváža iný kuriér.");
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        orderRepository.save(order);
    }
}