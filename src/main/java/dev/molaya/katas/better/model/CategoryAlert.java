package dev.molaya.katas.better.model;

import java.util.Objects;

/**
 * Immutable Value Object for CategoryAlert.
 * Represents a category with unusual spending detected.
 */
public record CategoryAlert(Category category, Money amount) implements Comparable<CategoryAlert> {
    
    public CategoryAlert {
        Objects.requireNonNull(category, "Category cannot be null");
        Objects.requireNonNull(amount, "Amount cannot be null");
    }

    @Override
    public int compareTo(CategoryAlert other) {
        return this.amount.compareTo(other.amount());
    }
}
