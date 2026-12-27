package com.example.university_pizzery.dto.order;

import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.entity.Order;
import com.example.university_pizzery.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    private final Integer id;
    private final OrderStatus status;
    private final String contactName;
    private final String contactEmail;
    private final String contactPhone;
    private final String deliveryStreet;
    private final String deliveryCity;
    private final String deliveryPostalCode;
    private final BigDecimal totalPrice;
    private final LocalDateTime createdAt;
    private final LocalDateTime acceptedAt;
    private final LocalDateTime pickedUpAt;
    private final LocalDateTime deliveredAt;
    private final LocalDateTime cancelledAt;
    private final String cookName;
    private final String courierName;
    private final List<OrderItemDto> items;

    public OrderDto(Integer id, OrderStatus status, String contactName, String contactEmail, String contactPhone,
                    String deliveryStreet, String deliveryCity, String deliveryPostalCode, BigDecimal totalPrice,
                    LocalDateTime createdAt, LocalDateTime acceptedAt, LocalDateTime pickedUpAt,
                    LocalDateTime deliveredAt, LocalDateTime cancelledAt,
                    String cookName, String courierName, List<OrderItemDto> items) {
        this.id = id;
        this.status = status;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.deliveryStreet = deliveryStreet;
        this.deliveryCity = deliveryCity;
        this.deliveryPostalCode = deliveryPostalCode;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
        this.acceptedAt = acceptedAt;
        this.pickedUpAt = pickedUpAt;
        this.deliveredAt = deliveredAt;
        this.cancelledAt = cancelledAt;
        this.cookName = cookName;
        this.courierName = courierName;
        this.items = items;
    }

    public static OrderDto from(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(OrderItemDto::from)
                .toList();

        return new OrderDto(
                order.getId(),
                order.getStatus(),
                order.getContactName(),
                order.getContactEmail(),
                order.getContactPhone(),
                order.getDeliveryStreet(),
                order.getDeliveryCity(),
                order.getDeliveryPostalCode(),
                order.getTotalPrice(),
                order.getCreatedAt(),
                order.getAcceptedAt(),
                order.getPickedUpAt(),
                order.getDeliveredAt(),
                order.getCancelledAt(),
                formatFullName(order.getCook()),
                formatFullName(order.getCourier()),
                itemDtos
        );
    }

    private static String formatFullName(Customer user) {
        return user != null ? user.getFirstName() + " " + user.getLastName() : null;
    }

    public int getTotalQuantity() {
        return items.stream().mapToInt(OrderItemDto::getQuantity).sum();
    }

    public boolean isCancellable() {
        return status == OrderStatus.NEW;
    }

    public String getStatusBadgeClass() {
        return switch (status) {
            case NEW -> "bg-primary";
            case PREPARING -> "bg-warning text-dark";
            case READY -> "bg-info text-dark";
            case DELIVERING -> "bg-secondary";
            case DELIVERED -> "bg-success";
            case CANCELLED -> "bg-danger";
        };
    }

    public Integer getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getContactName() {
        return contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getDeliveryStreet() {
        return deliveryStreet;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public String getDeliveryPostalCode() {
        return deliveryPostalCode;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public LocalDateTime getPickedUpAt() {
        return pickedUpAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public String getCookName() {
        return cookName;
    }

    public String getCourierName() {
        return courierName;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }
}