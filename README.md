# Club Inventory System

A JavaFX inventory manager for a small business or campus club. It helps users track items, quantities, categories, prices, suppliers, and low-stock alerts. Data is saved to a CSV file in the `data` folder.

## Features

- Add, update, delete, and search inventory items
- Track category, supplier, price, quantity, and reorder level
- Automatically show stock status: OUT_OF_STOCK, LOW_STOCK, or IN_STOCK
- Save and load inventory data from `data/inventory.csv`
- JavaFX table interface with event handling and validation
- Object-oriented design with model, repository, service, and UI layers

## Requirements

- Java 17+
- Maven 3.8+

## Run

```bash
mvn clean javafx:run
```

## Test

```bash
mvn test
```

## Suggested GitHub workflow

1. Create a new GitHub repository named `club-inventory-system`.
2. Push this project folder.
3. Commit meaningful steps: project setup, model classes, repository layer, service logic, GUI, testing/report.

## Project structure

```text
src/main/java/com/lewdys/inventory/model       Domain classes
src/main/java/com/lewdys/inventory/repository  File persistence
src/main/java/com/lewdys/inventory/service     Business logic
src/main/java/com/lewdys/inventory/ui          JavaFX GUI
data/inventory.csv                             Saved inventory data
docs/uml.puml                                  UML class diagram code
```
