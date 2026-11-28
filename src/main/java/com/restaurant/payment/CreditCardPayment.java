package com.restaurant.payment;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.PaymentFailedException;
import java.time.LocalDate;

public class CreditCardPayment implements PaymentStrategy {

    private final String cardHolderName;
    private final String cardNumber;
    private final LocalDate expirationDate;

    public CreditCardPayment(String cardHolderName, String cardNumber, LocalDate expirationDate) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new InvalidInputException("Card holder name cannot be null or blank.");
        }
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new InvalidInputException("Card number must be exactly 16 digits.");
        }
        if (expirationDate == null) {
            throw new InvalidInputException("Expiration date cannot be null.");
        }
        this.cardHolderName = cardHolderName;
        this.cardNumber = cardNumber;
        this.expirationDate = expirationDate;
    }

    @Override
    public PaymentReceipt pay(double amount, LocalDate paymentDate) {
        if (amount <= 0) {
            throw new InvalidInputException("Payment amount must be greater than zero.");
        }
        if (paymentDate == null) {
            throw new InvalidInputException("Payment date cannot be null.");
        }
        if (paymentDate.isAfter(expirationDate)) {
            throw new PaymentFailedException("Credit card is expired.");
        }
        return new PaymentReceipt(getMethodName(), amount, 0.0, paymentDate);
    }

    @Override
    public String getMethodName() {
        return "CREDIT_CARD";
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public String getMaskedCardNumber() {
        return "****-****-****-" + cardNumber.substring(12);
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }
}