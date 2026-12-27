package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.order.CheckoutForm;
import com.example.university_pizzery.dto.order.OrderDto;
import com.example.university_pizzery.entity.CartItem;
import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.entity.Order;
import com.example.university_pizzery.entity.OrderPizza;
import com.example.university_pizzery.entity.PizzaSize;
import com.example.university_pizzery.entity.enums.OrderStatus;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.CartItemRepository;
import com.example.university_pizzery.repository.CustomerRepository;
import com.example.university_pizzery.repository.OrderRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public CheckoutForm prepareCheckoutForm(Integer customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Zákazník", customerId));

        CheckoutForm form = new CheckoutForm();
        form.setContactName(customer.getFirstName() + " " + customer.getLastName());
        form.setContactEmail(customer.getEmail());
        form.setContactPhone(customer.getPhone());
        form.setDeliveryStreet(customer.getAddress());
        form.setDeliveryCity(customer.getCity());
        return form;
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public Integer createOrder(Integer customerId, CheckoutForm form) {
        List<CartItem> cartItems = cartItemRepository.findByCustomerIdOrderByIdAsc(customerId);
        if (cartItems.isEmpty()) {
            throw new BusinessRuleException("Váš košík je prázdny. Pred vytvorením objednávky pridajte aspoň jednu pizzu.");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Zákazník", customerId));

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.NEW);
        order.setContactName(form.getContactName().trim());
        order.setContactEmail(form.getContactEmail().trim().toLowerCase());
        order.setContactPhone(form.getContactPhone().trim());
        order.setDeliveryStreet(form.getDeliveryStreet().trim());
        order.setDeliveryCity(form.getDeliveryCity().trim());
        order.setDeliveryPostalCode(form.getDeliveryPostalCode().trim());

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            PizzaSize ps = cartItem.getPizzaSize();
            if (!Boolean.TRUE.equals(ps.getActive()) || ps.getPizza().isDeleted()) {
                throw new BusinessRuleException(
                        "Položka \"" + ps.getPizza().getName() + " (" + ps.getSize().getName()
                                + ")\" už nie je v ponuke. Odstráňte ju z košíka."
                );
            }
            if (cartItem.getQuantity() == null || cartItem.getQuantity() < 1) {
                throw new BusinessRuleException("Košík obsahuje položku s neplatným množstvom.");
            }

            OrderPizza orderItem = new OrderPizza();
            orderItem.setPizzaSize(ps);
            orderItem.setPizzaName(ps.getPizza().getName());
            orderItem.setSizeName(ps.getSize().getName());
            orderItem.setUnitPrice(ps.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            order.addItem(orderItem);

            BigDecimal lineTotal = ps.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalPrice = totalPrice.add(lineTotal);
        }

        order.setTotalPrice(totalPrice);
        Order savedOrder = orderRepository.save(order);

        cartItemRepository.deleteByCustomerId(customerId);

        return savedOrder.getId();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public List<OrderDto> findCustomerOrders(Integer customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public OrderDto findCustomerOrderDetail(Integer customerId, Integer orderId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));
        return OrderDto.from(order);
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public void cancelOrder(Integer customerId, Integer orderId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        if (order.getStatus() != OrderStatus.NEW) {
            throw new BusinessRuleException(
                    "Objednávku už nie je možné zrušiť, pretože jej aktuálny stav je \"" + order.getStatus().getLabel() + "\"."
            );
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
    }
}