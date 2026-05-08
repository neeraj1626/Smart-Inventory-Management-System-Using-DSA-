package ui;

import dsa.OrderProcessor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.Order;
import util.AnimationsUtil;

public class OrderView extends VBox {

    private final OrderProcessor processor = new OrderProcessor();

    // Data sources for the tables
    private final ObservableList<Order> pendingList = FXCollections.observableArrayList();
    private final ObservableList<Order> processedList = FXCollections.observableArrayList();

    private final Label status = new Label("Ready to process");

    public OrderView() {
        setSpacing(20);
        setPadding(new Insets(20)); // Added padding for better spacing

        Label title = new Label("Logistics Order Management");
        title.getStyleClass().add("section-title");

        // --- TOP SECTION: Input and Controls ---
        HBox controlsContainer = new HBox(20);

        // 1. Left: Input Card
        VBox inputCard = new VBox(15);
        inputCard.getStyleClass().add("card");
        inputCard.setPrefWidth(350);

        TextField product = new TextField();
        product.setPromptText("Product Name");

        TextField qty = new TextField();
        qty.setPromptText("Quantity");

        CheckBox urgent = new CheckBox("Mark as High Priority");
        urgent.setStyle("-fx-text-fill: white;");

        Button add = new Button("Add to Queue");
        add.getStyleClass().add("button-primary"); // Assuming you have this class, or default
        add.setMaxWidth(Double.MAX_VALUE);

        add.setOnAction(e -> {
            try {
                String pName = product.getText();
                int qVal = Integer.parseInt(qty.getText());
                boolean isUrgent = urgent.isSelected();

                if (pName.isEmpty()) return;

                // Create Order
                Order newOrder = new Order(pName, qVal, isUrgent);

                // Add to Backend DSA Processor
                processor.addOrder(newOrder);

                // Add to UI Table
                pendingList.add(newOrder);

                updateStatus("Order Added: " + pName, "-fx-text-fill: #00b894;");

                // Clear inputs
                product.clear();
                qty.clear();
                urgent.setSelected(false);

            } catch (NumberFormatException ex) {
                updateStatus("Invalid Quantity", "-fx-text-fill: #d63031;");
            }
        });

        inputCard.getChildren().addAll(new Label("New Order Entry"), product, qty, urgent, add);

        // 2. Right: Action Card
        VBox actionCard = new VBox(15);
        actionCard.getStyleClass().add("card");
        actionCard.setPrefWidth(300);
        HBox.setHgrow(actionCard, Priority.ALWAYS);

        Button process = new Button("Process Next Ticket");
        process.getStyleClass().add("button-outline");
        process.setMaxWidth(Double.MAX_VALUE);

        Label statusHeader = new Label("System Status");
        status.setStyle("-fx-font-size: 16px; -fx-text-fill: #a0a0a0;");

        process.setOnAction(e -> {
            // Process in Backend
            Order o = processor.processNext();

            if (o != null) {
                updateStatus("Processed: " + o.getProduct(), "-fx-text-fill: #8f94fb;");

                // Remove from Pending Table
                pendingList.remove(o);

                // Add to Processed History Table
                processedList.add(0, o); // Add to top of list
            } else {
                updateStatus("Queue is Empty", "-fx-text-fill: #d63031;");
            }
        });

        actionCard.getChildren().addAll(statusHeader, status, new Separator(), process);

        controlsContainer.getChildren().addAll(inputCard, actionCard);

        // --- BOTTOM SECTION: Tables ---
        HBox tablesContainer = new HBox(20);
        HBox.setHgrow(tablesContainer, Priority.ALWAYS); // Tables take remaining space

        // Table 1: Pending Queue
        VBox pendingBox = createTableSection("Pending Queue (Waiting)", pendingList);

        // Table 2: Processed History
        VBox processedBox = createTableSection("Processed History (Completed)", processedList);

        tablesContainer.getChildren().addAll(pendingBox, processedBox);

        // Add everything to main view
        getChildren().addAll(title, controlsContainer, tablesContainer);
    }

    /**
     * Helper method to create a table view with standard columns
     */
    private VBox createTableSection(String headerText, ObservableList<Order> data) {
        VBox container = new VBox(10);
        container.getStyleClass().add("card");
        HBox.setHgrow(container, Priority.ALWAYS);

        Label header = new Label(headerText);
        header.setStyle("-fx-font-weight: bold; -fx-text-fill: #dfe6e9;");

        TableView<Order> table = new TableView<>();
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No data available"));

        // Column 1: Product
        TableColumn<Order, String> colProduct = new TableColumn<>("Product");
        colProduct.setCellValueFactory(new PropertyValueFactory<>("product"));

        // Column 2: Quantity
        TableColumn<Order, Integer> colQty = new TableColumn<>("Qty");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity")); // Ensure Order.java has getQuantity()

        // Column 3: Priority/Urgent
        TableColumn<Order, Boolean> colPriority = new TableColumn<>("Priority");
        colPriority.setCellValueFactory(new PropertyValueFactory<>("urgent")); // Ensure Order.java has isUrgent()

        // Custom cell to show "High" or "Normal" instead of true/false
        colPriority.setCellFactory(col -> new TableCell<Order, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item ? "HIGH" : "Normal");
                    setStyle(item ? "-fx-text-fill: #ff7675; -fx-font-weight: bold;" : "-fx-text-fill: #fab1a0;");
                }
            }
        });

        table.getColumns().addAll(colProduct, colQty, colPriority);

        // Set height logic
        table.setPrefHeight(300);

        container.getChildren().addAll(header, table);
        return container;
    }

    private void updateStatus(String text, String style) {
        status.setText(text);
        status.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; " + style);
        AnimationsUtil.pulse(status);
    }
}