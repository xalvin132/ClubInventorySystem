package com.lewdys.inventory.service;

import com.lewdys.inventory.model.InventoryItem;
import com.lewdys.inventory.repository.InventoryRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Business logic layer for inventory operations. */
public class InventoryService {
    private final InventoryRepository repository;
    private final List<InventoryItem> items;

    public InventoryService(InventoryRepository repository) throws IOException {
        this.repository = repository;
        this.items = new ArrayList<>(repository.loadItems());
        this.items.sort(Comparator.comparingInt(InventoryItem::getId));
    }

    public List<InventoryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<InventoryItem> search(String keyword) {
        return items.stream()
                .filter(item -> item.matches(keyword))
                .sorted(Comparator.comparing(InventoryItem::getName))
                .collect(Collectors.toList());
    }

    public List<InventoryItem> getLowStockItems() {
        return items.stream()
                .filter(item -> item.getQuantity() <= item.getReorderLevel())
                .sorted(Comparator.comparing(InventoryItem::getName))
                .collect(Collectors.toList());
    }

    public void addItem(InventoryItem item) throws IOException {
        validate(item);
        item.setId(nextId());
        items.add(item);
        save();
    }

    public void updateItem(InventoryItem updatedItem) throws IOException {
        validate(updatedItem);
        Optional<InventoryItem> existing = findById(updatedItem.getId());
        if (existing.isEmpty()) {
            throw new ValidationException("Item not found.");
        }
        int index = items.indexOf(existing.get());
        items.set(index, updatedItem);
        save();
    }

    public void deleteItem(int itemId) throws IOException {
        boolean removed = items.removeIf(item -> item.getId() == itemId);
        if (!removed) throw new ValidationException("Item not found.");
        save();
    }

    public double getTotalInventoryValue() {
        return items.stream().mapToDouble(InventoryItem::getInventoryValue).sum();
    }

    public int getTotalUnits() {
        return items.stream().mapToInt(InventoryItem::getQuantity).sum();
    }

    private Optional<InventoryItem> findById(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst();
    }

    private int nextId() {
        return items.stream().mapToInt(InventoryItem::getId).max().orElse(0) + 1;
    }

    private void save() throws IOException {
        repository.saveItems(items);
    }

    private void validate(InventoryItem item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new ValidationException("Name is required.");
        }
        if (item.getCategory() == null) {
            throw new ValidationException("Category is required.");
        }
        if (item.getQuantity() < 0) {
            throw new ValidationException("Quantity cannot be negative.");
        }
        if (item.getReorderLevel() < 0) {
            throw new ValidationException("Reorder level cannot be negative.");
        }
        if (item.getUnitPrice() < 0) {
            throw new ValidationException("Unit price cannot be negative.");
        }
        if (item.getSupplier() == null || item.getSupplier().isBlank()) {
            throw new ValidationException("Supplier is required.");
        }
        if (item.getLocation() == null || item.getLocation().isBlank()) {
            throw new ValidationException("Location is required.");
        }
    }
}
