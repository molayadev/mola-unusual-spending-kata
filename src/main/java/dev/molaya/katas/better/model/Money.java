package dev.molaya.katas.better.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object for Money.
 * Encapsulates the money concept with its logic and validations.
 */
public record Money(BigDecimal amount) {
    
    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }

    public Money add(Money other) {
        return new Money(this.amount.add(other.amount));
    }

    public int toIntValue() {
        return amount.intValue();
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public int compareTo(Money other) {
        return this.amount.compareTo(other.amount());
    }
}
