package com.restaurant.model;

import com.restaurant.exception.InvalidInputException;
import java.util.Objects;

public class Customer {

    private final String id;
    private final String name;
    private final String email;

    public Customer(String id, String name, String email) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Customer ID cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Customer name cannot be null or blank.");
        }
        if (email == null || !email.contains("@")) {
            throw new InvalidInputException("Customer email is invalid.");
        }
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer customer)) return false;
        return Objects.equals(id, customer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}