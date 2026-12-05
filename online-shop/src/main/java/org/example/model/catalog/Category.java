package org.example.model.catalog;

import java.util.Objects;

import org.example.model.common.DomainException;

/**
 * A group of related products, such as "Laptops" or "Books".
 *
 * <p>Only active categories are shown to customers. A category always has a non-blank name.
 */
public class Category {

    private static final int MAX_NAME_LENGTH = 60;

    private final CategoryId id;
    private String name;
    private String description;
    private boolean active;

    /**
     * Creates an active category.
     *
     * <p>EFFECTS: Throws DomainException if name is blank or too long.
     */
    public Category(CategoryId id, String name, String description) {
        this.id = Objects.requireNonNull(id, "id");
        applyName(name, description);
        this.active = true;
    }

    public CategoryId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Changes the name and description.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if newName is blank or longer than 60 characters;
     * otherwise stores the trimmed name and the description (empty if null).
     */
    public void rename(String newName, String newDescription) {
        applyName(newName, newDescription);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private void applyName(String newName, String newDescription) {
        if (newName == null || newName.isBlank()) {
            throw new DomainException("Category name cannot be empty.");
        }
        if (newName.trim().length() > MAX_NAME_LENGTH) {
            throw new DomainException("Category name is too long.");
        }
        this.name = newName.trim();
        this.description = newDescription == null ? "" : newDescription.trim();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Category category && id.equals(category.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
