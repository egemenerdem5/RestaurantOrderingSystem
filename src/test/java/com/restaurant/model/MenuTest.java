package com.restaurant.model;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

    private Menu menu;
    private Food pizza;
    private Drink cola;
    private Dessert baklava;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        pizza = new Food("F1", "Margherita Pizza", 180.0, true);
        cola = new Drink("D1", "Cola", 45.0, 330);
        baklava = new Dessert("DS1", "Pistachio Baklava", 120.0, true);
    }

    @Test
    void shouldAddAndRetrieveMenuItemsInInsertionOrder() {
        menu.addItem(pizza);
        menu.addItem(cola);
        menu.addItem(baklava);

        List<MenuItem> items = menu.getAllItems();
        assertEquals(3, items.size());
        assertEquals(pizza, items.get(0));
        assertEquals(cola, items.get(1));
        assertEquals(baklava, items.get(2));
        assertEquals("FOOD", pizza.getCategory());
        assertEquals("DRINK", cola.getCategory());
        assertEquals("DESSERT", baklava.getCategory());
    }

    @Test
    void shouldThrowExceptionWhenAddingDuplicateItemId() {
        menu.addItem(pizza);
        Food duplicatePizza = new Food("F1", "Pepperoni Pizza", 200.0, false);

        assertThrows(InvalidInputException.class, () -> menu.addItem(duplicatePizza));
    }

    @Test
    void shouldThrowExceptionWhenItemNotFound() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.getItemById("UNKNOWN"));
    }

    @Test
    void shouldRemoveExistingItem() {
        menu.addItem(pizza);
        menu.removeItem("F1");

        assertTrue(menu.getAllItems().isEmpty());
        assertThrows(MenuItemNotFoundException.class, () -> menu.getItemById("F1"));
    }

    @Test
    void shouldReturnUnmodifiableListFromGetAllItems() {
        menu.addItem(pizza);
        List<MenuItem> items = menu.getAllItems();

        assertThrows(UnsupportedOperationException.class, () -> items.add(cola));
    }

    @Test
    void shouldValidateMenuItemInputs() {
        assertThrows(InvalidInputException.class, () -> new Food("", "Burger", 150.0, false));
        assertThrows(InvalidInputException.class, () -> new Food("F2", "Burger", 0.0, false));
        assertThrows(InvalidInputException.class, () -> new Drink("D2", "Water", 15.0, -100));
    }
}