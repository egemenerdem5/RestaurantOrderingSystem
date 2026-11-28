package com.restaurant.payment;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.PaymentFailedException;
import java.time.LocalDate;

public class CashPayment implements PaymentStrategy {

    private final double cashTendered;

    public CashPayment(double cashTendered) {
        if (cashTendered <= 0) {
            throw new InvalidInputException("Cash tendered must be greater than zero.");
        }
        this.cashTendered = cashTendered;
    }

    @Override
    public PaymentReceipt pay(double amount, LocalDate paymentDate) {
        if (amount <= 0) {
            throw new InvalidInputException("Payment amount must be greater than zero.");
        }
        if (paymentDate == null) {
            throw new InvalidInputException("Payment date cannot be null.");
        }
        if (cashTendered < amount) {
            throw new PaymentFailedException(
                    "Insufficient cash provided. Required: " + amount + ", Provided: " + cashTendered
            );
        }
        double change = cashTendered - amount;
        return new PaymentReceipt(getMethodName(), amount, change, paymentDate);
    }

    @Override
    public String getMethodName() {
        return "CASH";
    }

    public double getCashTendered() {
        return cashTendered;
    }
}