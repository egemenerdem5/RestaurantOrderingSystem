package com.restaurant.payment;

import com.restaurant.exception.InvalidInputException;
import com.restaurant.exception.PaymentFailedException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PaymentStrategyTest {

    private final LocalDate paymentDate = LocalDate.of(2026, 12, 2);

    @Test
    void shouldProcessValidCreditCardPayment() {
        CreditCardPayment card = new CreditCardPayment(
                "Egemen Erdem",
                "1234567812345678",
                LocalDate.of(2027, 5, 31)
        );

        PaymentReceipt receipt = card.pay(250.0, paymentDate);

        assertEquals("CREDIT_CARD", receipt.getPaymentMethod());
        assertEquals(250.0, receipt.getAmountPaid(), 0.001);
        assertEquals(0.0, receipt.getChangeGiven(), 0.001);
        assertEquals(paymentDate, receipt.getPaymentDate());
        assertEquals("****-****-****-5678", card.getMaskedCardNumber());
    }

    @Test
    void shouldThrowPaymentFailedExceptionWhenCreditCardIsExpired() {
        CreditCardPayment expiredCard = new CreditCardPayment(
                "Egemen Erdem",
                "1234567812345678",
                LocalDate.of(2026, 11, 30)
        );

        assertThrows(PaymentFailedException.class, () -> expiredCard.pay(100.0, paymentDate));
    }

    @Test
    void shouldValidateCreditCardInputs() {
        assertThrows(InvalidInputException.class,
                () -> new CreditCardPayment("", "1234567812345678", LocalDate.of(2027, 1, 1)));
        assertThrows(InvalidInputException.class,
                () -> new CreditCardPayment("Egemen", "12345", LocalDate.of(2027, 1, 1)));
        assertThrows(InvalidInputException.class,
                () -> new CreditCardPayment("Egemen", "1234567812345678", null));
    }

    @Test
    void shouldProcessCashPaymentAndCalculateChange() {
        CashPayment cash = new CashPayment(300.0);

        PaymentReceipt receipt = cash.pay(230.0, paymentDate);

        assertEquals("CASH", receipt.getPaymentMethod());
        assertEquals(230.0, receipt.getAmountPaid(), 0.001);
        assertEquals(70.0, receipt.getChangeGiven(), 0.001);
        assertEquals(paymentDate, receipt.getPaymentDate());
    }

    @Test
    void shouldThrowPaymentFailedExceptionWhenCashIsInsufficient() {
        CashPayment cash = new CashPayment(100.0);

        assertThrows(PaymentFailedException.class, () -> cash.pay(150.0, paymentDate));
    }

    @Test
    void shouldValidateCashInputs() {
        assertThrows(InvalidInputException.class, () -> new CashPayment(0.0));
        assertThrows(InvalidInputException.class, () -> new CashPayment(-50.0));
    }
}