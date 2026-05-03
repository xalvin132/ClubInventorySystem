package com.lewdys.inventory.model;

import java.util.Objects;

/**
 * Represents one inventory item owned by a small business or club.
 * The class uses encapsulation by keeping fields private and controlling
 * changes through methods and validation in the service layer.
 */
public class InventoryItem {
    private int id;
    private String name;
    private Category category;
    private int quantity;
    private int reorderLevel;
    private double unitPrice;
    private String supplier;
    private String location;
    private String notes;

    public InventoryItem(int id, String name, Category category, int quantity,
                         int reorderLevel, double unitPrice, String supplier,
                         String location, String notes) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
        this.supplier = supplier;
        this.location = location;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public StockStatus getStockStatus() {
        if (quantity <= 0) return StockStatus.OUT_OF_STOCK;
        if (quantity <= reorderLevel) return StockStatus.LOW_STOCK;
        return StockStatus.IN_STOCK;
    }

    public double getInventoryValue() {
        return quantity * unitPrice;
    }

    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        String lower = keyword.toLowerCase();
        return contains(name, lower)
                || contains(category.name(), lower)
                || contains(supplier, lower)
                || contains(location, lower)
                || contains(notes, lower);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InventoryItem that)) return false;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
