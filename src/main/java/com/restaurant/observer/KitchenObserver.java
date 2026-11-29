package com.restaurant.observer;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KitchenObserver implements OrderObserver {

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus newStatus) {
        if (order == null || newStatus == null) {
            throw new InvalidInputException("Order and status cannot be null.");
        }

        String message = switch (newStatus) {
            case CREATED -> "Kitchen logged new order: " + order.getId();
            case PAID -> "Kitchen started preparing order: " + order.getId();
            case CANCELLED -> "Kitchen cancelled preparation for order: " + order.getId();
        };

        notifications.add(message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
