package dev.molaya.katas.better.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable Value Object for Payment.
 * Represents a payment with all its associated information.
 */
public record Payment(
        String product,
        Category category,
        Money price,
        LocalDate date,
        String userId) {
    
    public Payment {
        Objects.requireNonNull(product, "Product cannot be null");
        Objects.requireNonNull(category, "Category cannot be null");
        Objects.requireNonNull(price, "Price cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        Objects.requireNonNull(userId, "UserId cannot be null");
    }
}
