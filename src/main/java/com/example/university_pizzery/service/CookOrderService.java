package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.order.NewOrdersNotificationDto;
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
@PreAuthorize("hasAnyRole('COOK', 'MANAGER')")
public class CookOrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public CookOrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findNewOrders() {
        return orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.NEW).stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findPreparingOrders(Integer cookId, boolean isManager) {
        List<Order> orders = isManager
                ? orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.PREPARING)
                : orderRepository.findByCookIdAndStatusOrderByAcceptedAtAsc(cookId, OrderStatus.PREPARING);

        return orders.stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findReadyOrders() {
        return orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.READY).stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NewOrdersNotificationDto getNewOrdersNotification() {
        long count = orderRepository.countByStatus(OrderStatus.NEW);
        Integer latestId = orderRepository.findFirstByStatusOrderByIdDesc(OrderStatus.NEW)
                .map(Order::getId)
                .orElse(null);
        return new NewOrdersNotificationDto(count, latestId);
    }

    @Transactional
    public void acceptOrder(Integer orderId, Integer cookId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        if (order.getStatus() != OrderStatus.NEW) {
            throw new BusinessRuleException(
                    "Objednávku #" + orderId + " nemožno prevziať, pretože jej stav je \"" + order.getStatus().getLabel() + "\"."
            );
        }

        Customer cook = customerRepository.findById(cookId)
                .orElseThrow(() -> new ObjectNotFoundException("Kuchár", cookId));

        order.setStatus(OrderStatus.PREPARING);
        order.setCook(cook);
        order.setAcceptedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void markAsReady(Integer orderId, Integer cookId, boolean isManager) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        if (order.getStatus() != OrderStatus.PREPARING) {
            throw new BusinessRuleException(
                    "Objednávku #" + orderId + " nemožno označiť ako pripravenú, pretože jej stav je \"" + order.getStatus().getLabel() + "\"."
            );
        }

        if (!isManager && (order.getCook() == null || !order.getCook().getId().equals(cookId))) {
            throw new BusinessRuleException("Objednávku #" + orderId + " má priradenú iný kuchár.");
        }

        order.setStatus(OrderStatus.READY);
        orderRepository.save(order);
    }
}