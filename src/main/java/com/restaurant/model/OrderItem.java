package com.restaurant.model;

import com.restaurant.exception.InvalidInputException;

public class OrderItem {

    private final MenuItem menuItem;
    private int quantity;

    public OrderItem(MenuItem menuItem, int quantity) {
        if (menuItem == null) {
            throw new InvalidInputException("Menu item cannot be null.");
        }
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity(int amount) {
        if (amount <= 0) {
            throw new InvalidInputException("Amount to increase must be greater than zero.");
        }
        this.quantity += amount;
    }

    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }
}