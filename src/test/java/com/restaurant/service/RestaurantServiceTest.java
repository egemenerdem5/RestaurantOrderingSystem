package com.restaurant.service;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.exception.PaymentFailedException;
import com.restaurant.model.Customer;
import com.restaurant.model.Drink;
import com.restaurant.model.Food;
import com.restaurant.model.Menu;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.observer.CustomerNotificationObserver;
import com.restaurant.observer.KitchenObserver;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.PaymentReceipt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantServiceTest {

    private RestaurantService service;
    private KitchenObserver kitchenObserver;
    private CustomerNotificationObserver customerObserver;
    private Customer customer;
    private final LocalDate today = LocalDate.of(2026, 12, 2);

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F1", "Pizza", 180.0, true));
        menu.addItem(new Drink("D1", "Cola", 45.0, 330));

        service = new RestaurantService(menu);
        kitchenObserver = new KitchenObserver();
        customerObserver = new CustomerNotificationObserver();

        service.addObserver(kitchenObserver);
        service.addObserver(customerObserver);

        customer = new Customer("C1", "Egemen Erdem", "egemen@example.com");
    }

    @Test
    void shouldCreateOrderAddItemsPayAndNotifyObservers() {
        Order order = service.createOrder("O1", customer, today);
        service.addItemToOrder("O1", "F1", 2);
        service.addItemToOrder("O1", "D1", 1);

        PaymentReceipt receipt = service.payOrder("O1", new CashPayment(500.0), today);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(405.0, receipt.getAmountPaid(), 0.001);
        assertEquals(95.0, receipt.getChangeGiven(), 0.001);

        // CREATED ve PAID için toplam 2'şer bildirim gitmeli
        assertEquals(2, kitchenObserver.getNotifications().size());
        assertEquals(2, customerObserver.getNotifications().size());
    }

    @Test
    void shouldKeepOrderCreatedWhenPaymentFails() {
        Order order = service.createOrder("O2", customer, today);
        service.addItemToOrder("O2", "F1", 1);

        CreditCardPayment expiredCard = new CreditCardPayment(
                "Egemen Erdem",
                "1234567812345678",
                LocalDate.of(2026, 1, 1)
        );

        assertThrows(PaymentFailedException.class, () -> service.payOrder("O2", expiredCard, today));
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(1, kitchenObserver.getNotifications().size()); // Sadece CREATED bildirimi
    }

    @Test
    void shouldCancelOrderAndNotifyObservers() {
        Order order = service.createOrder("O3", customer, today);
        service.cancelOrder("O3");

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(2, kitchenObserver.getNotifications().size());
        assertTrue(kitchenObserver.getNotifications().get(1).contains("cancelled"));
    }

    @Test
    void shouldNotNotifyRemovedObserver() {
        service.removeObserver(kitchenObserver);
        service.createOrder("O4", customer, today);

        assertTrue(kitchenObserver.getNotifications().isEmpty());
        assertEquals(1, customerObserver.getNotifications().size());
    }

    @Test
    void shouldThrowExceptionsForInvalidServiceOperations() {
        assertThrows(InvalidInputException.class, () -> new RestaurantService(null));
        assertThrows(OrderNotFoundException.class, () -> service.getOrderById("NON_EXISTENT"));

        service.createOrder("O5", customer, today);
        assertThrows(InvalidInputException.class, () -> service.createOrder("O5", customer, today));
        assertThrows(EmptyOrderException.class, () -> service.payOrder("O5", new CashPayment(100.0), today));

        service.addItemToOrder("O5", "F1", 1);
        service.payOrder("O5", new CashPayment(200.0), today);
        assertThrows(InvalidOrderStateException.class, () -> service.payOrder("O5", new CashPayment(200.0), today));
    }
}