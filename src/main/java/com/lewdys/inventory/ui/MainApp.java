package com.lewdys.inventory.ui;

import com.lewdys.inventory.model.Category;
import com.lewdys.inventory.model.InventoryItem;
import com.lewdys.inventory.repository.CsvInventoryRepository;
import com.lewdys.inventory.service.InventoryService;
import com.lewdys.inventory.service.ValidationException;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

/** JavaFX user interface for the Club Inventory System. */
public class MainApp extends Application {
    private InventoryService service;
    private final ObservableList<InventoryItem> tableItems = FXCollections.observableArrayList();
    private TableView<InventoryItem> table;
    private TextField searchField;
    private TextField nameField;
    private ComboBox<Category> categoryBox;
    private TextField quantityField;
    private TextField reorderField;
    private TextField priceField;
    private TextField supplierField;
    private TextField locationField;
    private TextArea notesArea;
    private Label summaryLabel;

    @Override
    public void start(Stage stage) {
        try {
            CsvInventoryRepository repository = new CsvInventoryRepository(Path.of("data", "inventory.csv"));
            service = new InventoryService(repository);
        } catch (IOException e) {
            showError("Startup Error", "Could not load inventory file: " + e.getMessage());
            return;
        }

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(buildHeader());
        root.setCenter(buildTable());
        root.setRight(buildForm());
        root.setBottom(buildSummary());

        refreshTable(service.getAllItems());

        Scene scene = new Scene(root, 1120, 650);
        stage.setTitle("Club Inventory System");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildHeader() {
        Label title = new Label("Club Inventory System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        searchField = new TextField();
        searchField.setPromptText("Search name, category, supplier, location, or notes");
        searchField.setPrefWidth(360);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> refreshTable(service.search(searchField.getText())));

        Button showAllButton = new Button("Show All");
        showAllButton.setOnAction(e -> {
            searchField.clear();
            refreshTable(service.getAllItems());
        });

        Button lowStockButton = new Button("Low Stock");
        lowStockButton.setOnAction(e -> refreshTable(service.getLowStockItems()));

        HBox searchRow = new HBox(10, searchField, searchButton, showAllButton, lowStockButton);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        VBox header = new VBox(10, title, searchRow);
        header.setPadding(new Insets(0, 0, 15, 0));
        return header;
    }

    private TableView<InventoryItem> buildTable() {
        table = new TableView<>();
        table.setItems(tableItems);

        TableColumn<InventoryItem, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<InventoryItem, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(170);

        TableColumn<InventoryItem, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory().name()));
        categoryCol.setPrefWidth(110);

        TableColumn<InventoryItem, Integer> quantityCol = new TableColumn<>("Qty");
        quantityCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantity()).asObject());
        quantityCol.setPrefWidth(65);

        TableColumn<InventoryItem, Integer> reorderCol = new TableColumn<>("Reorder");
        reorderCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getReorderLevel()).asObject());
        reorderCol.setPrefWidth(75);

        TableColumn<InventoryItem, Double> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getUnitPrice()).asObject());
        priceCol.setPrefWidth(90);

        TableColumn<InventoryItem, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStockStatus().name()));
        statusCol.setPrefWidth(115);

        TableColumn<InventoryItem, String> supplierCol = new TableColumn<>("Supplier");
        supplierCol.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        supplierCol.setPrefWidth(140);

        table.getColumns().addAll(idCol, nameCol, categoryCol, quantityCol, reorderCol, priceCol, statusCol, supplierCol);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> populateForm(selected));
        return table;
    }

    private VBox buildForm() {
        Label formTitle = new Label("Item Details");
        formTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        nameField = new TextField();
        categoryBox = new ComboBox<>(FXCollections.observableArrayList(Category.values()));
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        quantityField = new TextField();
        reorderField = new TextField();
        priceField = new TextField();
        supplierField = new TextField();
        locationField = new TextField();
        notesArea = new TextArea();
        notesArea.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setVgap(8);
        grid.setHgap(8);
        addRow(grid, 0, "Name:", nameField);
        addRow(grid, 1, "Category:", categoryBox);
        addRow(grid, 2, "Quantity:", quantityField);
        addRow(grid, 3, "Reorder Level:", reorderField);
        addRow(grid, 4, "Unit Price:", priceField);
        addRow(grid, 5, "Supplier:", supplierField);
        addRow(grid, 6, "Location:", locationField);
        addRow(grid, 7, "Notes:", notesArea);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> addItem());

        Button updateButton = new Button("Update");
        updateButton.setOnAction(e -> updateItem());

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> deleteItem());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(8, addButton, updateButton, deleteButton, clearButton);
        buttons.setAlignment(Pos.CENTER);

        VBox form = new VBox(12, formTitle, grid, buttons);
        form.setPadding(new Insets(0, 0, 0, 15));
        form.setPrefWidth(310);
        return form;
    }

    private HBox buildSummary() {
        summaryLabel = new Label();
        summaryLabel.setStyle("-fx-font-weight: bold;");
        HBox summary = new HBox(summaryLabel);
        summary.setPadding(new Insets(15, 0, 0, 0));
        return summary;
    }

    private void addRow(GridPane grid, int row, String label, Control input) {
        Label fieldLabel = new Label(label);
        grid.add(fieldLabel, 0, row);
        grid.add(input, 1, row);
        input.setMaxWidth(Double.MAX_VALUE);
    }

    private void refreshTable(java.util.List<InventoryItem> items) {
        tableItems.setAll(items);
        updateSummary();
    }

    private void updateSummary() {
        summaryLabel.setText(String.format("Items: %d | Total Units: %d | Total Inventory Value: $%.2f",
                service.getAllItems().size(), service.getTotalUnits(), service.getTotalInventoryValue()));
    }

    private void populateForm(InventoryItem item) {
        if (item == null) return;
        nameField.setText(item.getName());
        categoryBox.setValue(item.getCategory());
        quantityField.setText(String.valueOf(item.getQuantity()));
        reorderField.setText(String.valueOf(item.getReorderLevel()));
        priceField.setText(String.valueOf(item.getUnitPrice()));
        supplierField.setText(item.getSupplier());
        locationField.setText(item.getLocation());
        notesArea.setText(item.getNotes());
    }

    private void addItem() {
        try {
            service.addItem(buildItem(0));
            refreshTable(service.getAllItems());
            clearForm();
            showInfo("Success", "Item added and saved.");
        } catch (ValidationException | IOException | NumberFormatException e) {
            showError("Add Error", cleanError(e));
        }
    }

    private void updateItem() {
        InventoryItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Update Error", "Select an item first.");
            return;
        }
        try {
            service.updateItem(buildItem(selected.getId()));
            refreshTable(service.getAllItems());
            clearForm();
            showInfo("Success", "Item updated and saved.");
        } catch (ValidationException | IOException | NumberFormatException e) {
            showError("Update Error", cleanError(e));
        }
    }

    private void deleteItem() {
        InventoryItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Delete Error", "Select an item first.");
            return;
        }
        try {
            service.deleteItem(selected.getId());
            refreshTable(service.getAllItems());
            clearForm();
            showInfo("Success", "Item deleted and saved.");
        } catch (ValidationException | IOException e) {
            showError("Delete Error", cleanError(e));
        }
    }

    private InventoryItem buildItem(int id) {
        return new InventoryItem(
                id,
                nameField.getText().trim(),
                categoryBox.getValue(),
                Integer.parseInt(quantityField.getText().trim()),
                Integer.parseInt(reorderField.getText().trim()),
                Double.parseDouble(priceField.getText().trim()),
                supplierField.getText().trim(),
                locationField.getText().trim(),
                notesArea.getText().trim()
        );
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        categoryBox.setValue(null);
        quantityField.clear();
        reorderField.clear();
        priceField.clear();
        supplierField.clear();
        locationField.clear();
        notesArea.clear();
    }

    private String cleanError(Exception e) {
        if (e instanceof NumberFormatException) {
            return "Quantity, reorder level, and price must be valid numbers.";
        }
        return e.getMessage();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
