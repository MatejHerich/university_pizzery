package com.example.university_pizzery.dto.order;

public class NewOrdersNotificationDto {

    private final long newOrdersCount;
    private final Integer latestOrderId;

    public NewOrdersNotificationDto(long newOrdersCount, Integer latestOrderId) {
        this.newOrdersCount = newOrdersCount;
        this.latestOrderId = latestOrderId;
    }

    public long getNewOrdersCount() {
        return newOrdersCount;
    }

    public Integer getLatestOrderId() {
        return latestOrderId;
    }
}