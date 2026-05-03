package com.lewdys.inventory.service;

import com.lewdys.inventory.model.Category;
import com.lewdys.inventory.model.InventoryItem;
import com.lewdys.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {
    static class FakeRepository implements InventoryRepository {
        private List<InventoryItem> saved = new ArrayList<>();

        @Override
        public List<InventoryItem> loadItems() {
            return new ArrayList<>(saved);
        }

        @Override
        public void saveItems(List<InventoryItem> items) {
            saved = new ArrayList<>(items);
        }
    }

    @Test
    void addItemAssignsIdAndUpdatesTotals() throws IOException {
        InventoryService service = new InventoryService(new FakeRepository());
        service.addItem(new InventoryItem(0, "Notebook", Category.SUPPLIES, 10, 3,
                2.50, "Office Depot", "Cabinet", "For meetings"));

        assertEquals(1, service.getAllItems().size());
        assertEquals(1, service.getAllItems().get(0).getId());
        assertEquals(10, service.getTotalUnits());
        assertEquals(25.0, service.getTotalInventoryValue(), 0.001);
    }

    @Test
    void lowStockItemsAreDetected() throws IOException {
        InventoryService service = new InventoryService(new FakeRepository());
        service.addItem(new InventoryItem(0, "Poster Paper", Category.SUPPLIES, 4, 5,
                7.25, "Office Depot", "Cabinet", "Low stock"));

        assertEquals(1, service.getLowStockItems().size());
    }

    @Test
    void invalidNegativeQuantityThrowsException() throws IOException {
        InventoryService service = new InventoryService(new FakeRepository());
        assertThrows(ValidationException.class, () -> service.addItem(new InventoryItem(0, "Bad Item",
                Category.OTHER, -1, 2, 1.0, "Supplier", "Room", "")));
    }
}
