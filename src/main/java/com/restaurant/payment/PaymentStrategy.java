package com.restaurant.payment;

import java.time.LocalDate;

public interface PaymentStrategy {

    PaymentReceipt pay(double amount, LocalDate paymentDate);

    String getMethodName();
}

