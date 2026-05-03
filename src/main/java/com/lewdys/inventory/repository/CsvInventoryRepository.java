package com.lewdys.inventory.repository;

import com.lewdys.inventory.model.Category;
import com.lewdys.inventory.model.InventoryItem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** CSV file storage for the inventory. */
public class CsvInventoryRepository implements InventoryRepository {
    private final Path filePath;

    public CsvInventoryRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<InventoryItem> loadItems() throws IOException {
        List<InventoryItem> items = new ArrayList<>();
        if (!Files.exists(filePath)) {
            Files.createDirectories(filePath.getParent());
            saveItems(items);
            return items;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) items.add(parseItem(line));
            }
        }
        return items;
    }

    @Override
    public void saveItems(List<InventoryItem> items) throws IOException {
        Files.createDirectories(filePath.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("id,name,category,quantity,reorderLevel,unitPrice,supplier,location,notes");
            writer.newLine();
            for (InventoryItem item : items) {
                writer.write(toCsv(item));
                writer.newLine();
            }
        }
    }

    private InventoryItem parseItem(String line) {
        String[] parts = splitCsv(line);
        return new InventoryItem(
                Integer.parseInt(parts[0]),
                unescape(parts[1]),
                Category.valueOf(parts[2]),
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4]),
                Double.parseDouble(parts[5]),
                unescape(parts[6]),
                unescape(parts[7]),
                unescape(parts[8])
        );
    }

    private String toCsv(InventoryItem item) {
        return item.getId() + "," +
                escape(item.getName()) + "," +
                item.getCategory() + "," +
                item.getQuantity() + "," +
                item.getReorderLevel() + "," +
                item.getUnitPrice() + "," +
                escape(item.getSupplier()) + "," +
                escape(item.getLocation()) + "," +
                escape(item.getNotes());
    }

    private String escape(String value) {
        if (value == null) return "";
        String cleaned = value.replace("\\", "\\\\").replace(",", "\\,");
        return cleaned.replace("\n", " ").replace("\r", " ");
    }

    private String unescape(String value) {
        return value.replace("\\,", ",").replace("\\\\", "\\");
    }

    private String[] splitCsv(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (char c : line.toCharArray()) {
            if (escaping) {
                current.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
                current.append(c);
            } else if (c == ',') {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }
}
