package com.lewdys.inventory.repository;

import com.lewdys.inventory.model.InventoryItem;
import java.io.IOException;
import java.util.List;

/** Abstraction for inventory persistence. */
public interface InventoryRepository {
    List<InventoryItem> loadItems() throws IOException;
    void saveItems(List<InventoryItem> items) throws IOException;
}
