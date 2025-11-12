package dev.molaya.katas.better.model;

import java.util.Objects;

/**
 * Immutable Value Object for Category.
 * Avoids Primitive Obsession by encapsulating the category concept.
 */
public record Category(String name) {
    public Category {
        Objects.requireNonNull(name, "Category name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be blank");
        }
    }
}
