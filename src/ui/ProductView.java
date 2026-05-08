package ui;

import controller.ProductController;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Product;

public class ProductView extends BorderPane {

    private final ProductController controller;
    private final TableView<Product> table = new TableView<>();

    public ProductView(ProductController controller) {
        this.controller = controller;

        // Header
        Label title = new Label("Inventory Management");
        title.getStyleClass().add("section-title");

        // Center: The Table (Card Style)
        VBox tableContainer = new VBox(table);
        tableContainer.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        setupTable();

        // Right: The Add Form (Card Style)
        VBox form = createForm();
        form.setPrefWidth(300);

        // Layout
        setTop(title);
        setCenter(tableContainer);
        setRight(form);

        BorderPane.setMargin(title, new Insets(0, 0, 20, 0));
        BorderPane.setMargin(form, new Insets(0, 0, 0, 20)); // Gap between table and form

        refreshTable();
    }

    private void setupTable() {
        TableColumn<Product, String> nameCol = new TableColumn<>("PRODUCT NAME");
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));

        TableColumn<Product, Number> qtyCol = new TableColumn<>("STOCK");
        qtyCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getQuantity()));

        TableColumn<Product, Number> priceCol = new TableColumn<>("PRICE (₹)");
        priceCol.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrice()));

        table.getColumns().addAll(nameCol, qtyCol, priceCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private VBox createForm() {
        VBox form = new VBox(15);
        form.getStyleClass().add("card");

        Label formTitle = new Label("Add New Item");
        formTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField id = new TextField(); id.setPromptText("ID");
        TextField name = new TextField(); name.setPromptText("Product Name");
        TextField qty = new TextField(); qty.setPromptText("Quantity");
        TextField price = new TextField(); price.setPromptText("Price");

        Button add = new Button("Add to Inventory");
        add.setMaxWidth(Double.MAX_VALUE);

        add.setOnAction(e -> {
            try {
                controller.addProduct(
                        Integer.parseInt(id.getText()),
                        name.getText(),
                        Integer.parseInt(qty.getText()),
                        Double.parseDouble(price.getText())
                );
                id.clear(); name.clear(); qty.clear(); price.clear();
                refreshTable();
            } catch (Exception ex) {
                // In real app, show toast
            }
        });

        form.getChildren().addAll(formTitle, new Label("Details"), id, name, qty, price, new Separator(), add);
        return form;
    }

    private void refreshTable() {
        table.getItems().setAll(controller.getAllProducts());
    }
}