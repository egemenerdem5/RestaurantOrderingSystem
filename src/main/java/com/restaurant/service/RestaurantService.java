package com.restaurant.service;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.Menu;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.observer.OrderObserver;
import com.restaurant.payment.PaymentReceipt;
import com.restaurant.payment.PaymentStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RestaurantService {

    private final Menu menu;
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final List<OrderObserver> observers = new ArrayList<>();

    public RestaurantService(Menu menu) {
        if (menu == null) {
            throw new InvalidInputException("Menu cannot be null.");
        }
        this.menu = menu;
    }

    public void addObserver(OrderObserver observer) {
        if (observer == null) {
            throw new InvalidInputException("Observer cannot be null.");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        if (observer == null) {
            throw new InvalidInputException("Observer cannot be null.");
        }
        observers.remove(observer);
    }

    public Order createOrder(String orderId, Customer customer, LocalDate createdDate) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidInputException("Order ID cannot be null or blank.");
        }
        if (orders.containsKey(orderId)) {
            throw new InvalidInputException("Order with ID '" + orderId + "' already exists.");
        }

        Order order = new Order(orderId, customer, createdDate);
        orders.put(orderId, order);
        notifyObservers(order, OrderStatus.CREATED);
        return order;
    }

    public void addItemToOrder(String orderId, String menuItemId, int quantity) {
        Order order = getOrderById(orderId);
        MenuItem menuItem = menu.getItemById(menuItemId);
        order.addItem(menuItem, quantity);
    }

    public void removeItemFromOrder(String orderId, String menuItemId) {
        Order order = getOrderById(orderId);
        order.removeItem(menuItemId);
    }

    public PaymentReceipt payOrder(String orderId, PaymentStrategy paymentStrategy, LocalDate paymentDate) {
        Order order = getOrderById(orderId);

        if (paymentStrategy == null) {
            throw new InvalidInputException("Payment strategy cannot be null.");
        }
        if (paymentDate == null) {
            throw new InvalidInputException("Payment date cannot be null.");
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(
                    "Order cannot be paid when its status is " + order.getStatus()
            );
        }
        if (order.isEmpty()) {
            throw new EmptyOrderException("Cannot pay an empty order.");
        }

        double totalAmount = order.calculateTotal();
        PaymentReceipt receipt = paymentStrategy.pay(totalAmount, paymentDate);

        order.markAsPaid();
        notifyObservers(order, OrderStatus.PAID);
        return receipt;
    }

    public void cancelOrder(String orderId) {
        Order order = getOrderById(orderId);
        order.cancel();
        notifyObservers(order, OrderStatus.CANCELLED);
    }

    public Order getOrderById(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidInputException("Order ID cannot be null or blank.");
        }
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order not found with ID: " + orderId);
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(new ArrayList<>(orders.values()));
    }

    public Menu getMenu() {
        return menu;
    }

    private void notifyObservers(Order order, OrderStatus newStatus) {
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(order, newStatus);
        }
    }
}