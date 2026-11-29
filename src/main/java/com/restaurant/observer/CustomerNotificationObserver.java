package com.restaurant.observer;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustomerNotificationObserver implements OrderObserver {

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus newStatus) {
        if (order == null || newStatus == null) {
            throw new InvalidInputException("Order and status cannot be null.");
        }

        String customerEmail = order.getCustomer().getEmail();
        String message = "Notification to " + customerEmail
                + " -> Order " + order.getId() + " status changed to " + newStatus;

        notifications.add(message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}