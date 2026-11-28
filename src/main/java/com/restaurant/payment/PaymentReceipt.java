package com.restaurant.payment;

import com.restaurant.exception.InvalidInputException;
import java.time.LocalDate;

public class PaymentReceipt {

    private final String paymentMethod;
    private final double amountPaid;
    private final double changeGiven;
    private final LocalDate paymentDate;

    public PaymentReceipt(String paymentMethod, double amountPaid, double changeGiven, LocalDate paymentDate) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new InvalidInputException("Payment method cannot be null or blank.");
        }
        if (amountPaid <= 0) {
            throw new InvalidInputException("Amount paid must be greater than zero.");
        }
        if (changeGiven < 0) {
            throw new InvalidInputException("Change given cannot be negative.");
        }
        if (paymentDate == null) {
            throw new InvalidInputException("Payment date cannot be null.");
        }
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.changeGiven = changeGiven;
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChangeGiven() {
        return changeGiven;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }
}