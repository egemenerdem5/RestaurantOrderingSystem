package com.restaurant.model;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Customer customer;
    private Order order;
    private Food burger;
    private Drink ayran;
    private final LocalDate orderDate = LocalDate.of(2026, 12, 1);

    @BeforeEach
    void setUp() {
        customer = new Customer("C1", "Egemen Erdem", "egemen@example.com");
        order = new Order("O1", customer, orderDate);
        burger = new Food("F1", "Cheeseburger", 200.0, false);
        ayran = new Drink("D1", "Ayran", 30.0, 250);
    }

    @Test
    void shouldAddItemsAndCalculateTotalCorrectly() {
        order.addItem(burger, 2);
        order.addItem(ayran, 1);
        order.addItem(burger, 1); // Mevcut ürünün adedini 3'e çıkarmalı

        assertEquals(2, order.getItems().size());
        assertEquals(3, order.getItems().get(0).getQuantity());
        assertEquals(630.0, order.calculateTotal(), 0.001);
        assertEquals(OrderStatus.CREATED, order.getStatus());
    }

    @Test
    void shouldRemoveItemFromOrder() {
        order.addItem(burger, 1);
        order.addItem(ayran, 2);
        order.removeItem("F1");

        assertEquals(1, order.getItems().size());
        assertEquals(60.0, order.calculateTotal(), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenRemovingNonExistentItem() {
        assertThrows(MenuItemNotFoundException.class, () -> order.removeItem("F99"));
    }

    @Test
    void shouldThrowEmptyOrderExceptionWhenMarkingEmptyOrderAsPaid() {
        assertThrows(EmptyOrderException.class, () -> order.markAsPaid());
    }

    @Test
    void shouldNotAllowModificationAfterOrderIsPaid() {
        order.addItem(burger, 1);
        order.markAsPaid();

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertThrows(InvalidOrderStateException.class, () -> order.addItem(ayran, 1));
        assertThrows(InvalidOrderStateException.class, () -> order.removeItem("F1"));
        assertThrows(InvalidOrderStateException.class, () -> order.cancel());
    }

    @Test
    void shouldNotAllowModificationAfterOrderIsCancelled() {
        order.addItem(burger, 1);
        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertThrows(InvalidOrderStateException.class, () -> order.addItem(ayran, 1));
        assertThrows(InvalidOrderStateException.class, () -> order.markAsPaid());
    }

    @Test
    void shouldValidateCustomerAndOrderInputs() {
        assertThrows(InvalidInputException.class, () -> new Customer("C2", "Ali", "invalid-email"));
        assertThrows(InvalidInputException.class, () -> new Order("O2", null, orderDate));
        assertThrows(InvalidInputException.class, () -> new Order("O2", customer, null));
        assertThrows(InvalidInputException.class, () -> order.addItem(burger, 0));
    }
}