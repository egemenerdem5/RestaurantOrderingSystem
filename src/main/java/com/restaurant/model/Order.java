package com.restaurant.model;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.MenuItemNotFoundException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {

    private final String id;
    private final Customer customer;
    private final LocalDate createdDate;
    private final Map<String, OrderItem> items = new LinkedHashMap<>();
    private OrderStatus status;

    public Order(String id, Customer customer, LocalDate createdDate) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Order ID cannot be null or blank.");
        }
        if (customer == null) {
            throw new InvalidInputException("Customer cannot be null.");
        }
        if (createdDate == null) {
            throw new InvalidInputException("Order date cannot be null.");
        }
        this.id = id;
        this.customer = customer;
        this.createdDate = createdDate;
        this.status = OrderStatus.CREATED;
    }

    public void addItem(MenuItem menuItem, int quantity) {
        ensureOrderIsModifiable();
        if (menuItem == null) {
            throw new InvalidInputException("Menu item cannot be null.");
        }
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }

        OrderItem existingItem = items.get(menuItem.getId());
        if (existingItem != null) {
            existingItem.increaseQuantity(quantity);
        } else {
            items.put(menuItem.getId(), new OrderItem(menuItem, quantity));
        }
    }

    public void removeItem(String menuItemId) {
        ensureOrderIsModifiable();
        if (menuItemId == null || menuItemId.isBlank()) {
            throw new InvalidInputException("Menu item ID cannot be null or blank.");
        }
        if (!items.containsKey(menuItemId)) {
            throw new MenuItemNotFoundException("Item not found in order: " + menuItemId);
        }
        items.remove(menuItemId);
    }

    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void markAsPaid() {
        ensureOrderIsModifiable();
        if (items.isEmpty()) {
            throw new EmptyOrderException("Cannot pay an empty order.");
        }
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        ensureOrderIsModifiable();
        this.status = OrderStatus.CANCELLED;
    }

    private void ensureOrderIsModifiable() {
        if (this.status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(
                    "Order cannot be modified when its status is " + this.status
            );
        }
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}