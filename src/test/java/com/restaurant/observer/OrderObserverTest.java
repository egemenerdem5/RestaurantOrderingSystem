package com.restaurant.observer;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.model.Customer;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderObserverTest {

    private Order order;
    private KitchenObserver kitchenObserver;
    private CustomerNotificationObserver customerObserver;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("C1", "Egemen Erdem", "egemen@example.com");
        order = new Order("O1", customer, LocalDate.of(2026, 12, 2));
        kitchenObserver = new KitchenObserver();
        customerObserver = new CustomerNotificationObserver();
    }

    @Test
    void shouldRecordNotificationsForAllOrderStatusesInKitchenObserver() {
        kitchenObserver.onOrderStatusChanged(order, OrderStatus.CREATED);
        kitchenObserver.onOrderStatusChanged(order, OrderStatus.PAID);
        kitchenObserver.onOrderStatusChanged(order, OrderStatus.CANCELLED);

        assertEquals(3, kitchenObserver.getNotifications().size());
        assertTrue(kitchenObserver.getNotifications().get(0).contains("logged new order: O1"));
        assertTrue(kitchenObserver.getNotifications().get(1).contains("started preparing order: O1"));
        assertTrue(kitchenObserver.getNotifications().get(2).contains("cancelled preparation for order: O1"));
    }

    @Test
    void shouldRecordCustomerEmailAndStatusInCustomerObserver() {
        customerObserver.onOrderStatusChanged(order, OrderStatus.PAID);

        assertEquals(1, customerObserver.getNotifications().size());
        String notification = customerObserver.getNotifications().get(0);
        assertTrue(notification.contains("egemen@example.com"));
        assertTrue(notification.contains("O1"));
        assertTrue(notification.contains("PAID"));
    }

    @Test
    void shouldThrowExceptionWhenOrderOrStatusIsNull() {
        assertThrows(InvalidInputException.class, () -> kitchenObserver.onOrderStatusChanged(null, OrderStatus.PAID));
        assertThrows(InvalidInputException.class, () -> kitchenObserver.onOrderStatusChanged(order, null));
        assertThrows(InvalidInputException.class, () -> customerObserver.onOrderStatusChanged(null, OrderStatus.CREATED));
    }

    @Test
    void shouldReturnUnmodifiableNotificationList() {
        kitchenObserver.onOrderStatusChanged(order, OrderStatus.CREATED);
        assertThrows(UnsupportedOperationException.class, () -> kitchenObserver.getNotifications().add("Hack"));
    }
}