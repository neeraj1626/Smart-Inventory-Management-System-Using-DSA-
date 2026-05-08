package ui;

import controller.ProductController;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Product;
import util.AnimationsUtil;

public class SearchBarView extends VBox {

    private final TableView<Product> table = new TableView<>();

    public SearchBarView(ProductController controller) {
        setSpacing(20);
        setPadding(new Insets(0)); // Padding handled by parent or cards

        // --- Header & Search Input ---
        Label title = new Label("Smart Search");
        title.getStyleClass().add("section-title");

        TextField searchField = new TextField();
        searchField.setPromptText("Type product name (e.g., 'Mouse')...");
        searchField.setStyle("-fx-font-size: 16px; -fx-padding: 15;"); // Bigger search bar

        VBox headerBox = new VBox(10, title, searchField);

        // --- Results Table ---
        setupTable();
        VBox tableContainer = new VBox(table);
        tableContainer.getStyleClass().add("card");
        VBox.setVgrow(tableContainer, Priority.ALWAYS);

        // --- Search Logic ---
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                table.getItems().clear();
            } else {
                // Assuming controller.searchProducts returns List<Product>
                // If you only have autocomplete strings, you'll need to fetch the Product objects
                table.getItems().setAll(controller.searchProducts(newVal));
                AnimationsUtil.fadeIn(table);
            }
        });

        getChildren().addAll(headerBox, tableContainer);
    }

    private void setupTable() {
        TableColumn<Product, String> nameCol = new TableColumn<>("PRODUCT");
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));

        TableColumn<Product, Number> qtyCol = new TableColumn<>("STOCK");
        qtyCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getQuantity()));

        TableColumn<Product, Number> priceCol = new TableColumn<>("PRICE");
        priceCol.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrice()));

        table.getColumns().addAll(nameCol, qtyCol, priceCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Start typing to search inventory..."));
    }
}