package ui;

import dsa.SupplierGraph;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import util.AnimationsUtil;
import java.util.List;

public class SupplierView extends VBox {

    private final SupplierGraph graph = new SupplierGraph();

    // Data Sources for Tables
    private final ObservableList<NetworkLink> networkList = FXCollections.observableArrayList();
    private final ObservableList<TraceStep> traceList = FXCollections.observableArrayList();

    private final Label statusLabel = new Label("System Ready");

    public SupplierView() {
        setSpacing(20);
        setPadding(new Insets(20));

        Label title = new Label("Supplier Network & Logistics Graph");
        title.getStyleClass().add("section-title");

        // --- TOP SECTION: Controls ---
        HBox controlsContainer = new HBox(20);

        // 1. Left Card: Add Connection
        VBox inputCard = new VBox(15);
        inputCard.getStyleClass().add("card");
        inputCard.setPrefWidth(350);

        TextField supplierIn = new TextField();
        supplierIn.setPromptText("Supplier (e.g. 'TechCorp')");

        TextField productIn = new TextField();
        productIn.setPromptText("Product (e.g. 'Microchip')");

        Button btnAdd = new Button("Link Supplier Node");
        btnAdd.getStyleClass().add("button-primary");
        btnAdd.setMaxWidth(Double.MAX_VALUE);

        btnAdd.setOnAction(e -> {
            String s = supplierIn.getText();
            String p = productIn.getText();

            if (!s.isEmpty() && !p.isEmpty()) {
                // Add to Backend Graph
                graph.addRelation(s, p);

                // Add to UI Table
                networkList.add(new NetworkLink(s, p));

                updateStatus("Linked: " + s + " ↔ " + p, true);
                supplierIn.clear();
                productIn.clear();
            } else {
                updateStatus("Please fill both fields", false);
            }
        });

        inputCard.getChildren().addAll(new Label("Add Network Connection"), supplierIn, productIn, btnAdd);

        // 2. Right Card: Find/Trace
        VBox actionCard = new VBox(15);
        actionCard.getStyleClass().add("card");
        actionCard.setPrefWidth(350);
        HBox.setHgrow(actionCard, Priority.ALWAYS);

        TextField searchIn = new TextField();
        searchIn.setPromptText("Enter Product to Trace...");

        Button btnTrace = new Button("Run BFS Trace");
        btnTrace.getStyleClass().add("button-outline");
        btnTrace.setMaxWidth(Double.MAX_VALUE);

        btnTrace.setOnAction(e -> {
            String query = searchIn.getText();
            if(query.isEmpty()) return;

            // Clear previous results
            traceList.clear();

            // Run BFS
            List<String> path = graph.findSuppliersBFS(query);

            if (!path.isEmpty()) {
                // Populate Results Table
                for (int i = 0; i < path.size(); i++) {
                    traceList.add(new TraceStep(i + 1, path.get(i)));
                }
                updateStatus("Trace Complete. Steps: " + path.size(), true);
            } else {
                updateStatus("No supply chain found for: " + query, false);
            }
        });

        actionCard.getChildren().addAll(new Label("Supply Chain Trace"), searchIn, new Separator(), btnTrace, statusLabel);

        controlsContainer.getChildren().addAll(inputCard, actionCard);

        // --- BOTTOM SECTION: Tables ---
        HBox tablesContainer = new HBox(20);
        HBox.setHgrow(tablesContainer, Priority.ALWAYS);

        // Table 1: Visualizing the Graph
        VBox networkBox = createNetworkTable();

        // Table 2: Visualizing the Search Results
        VBox traceBox = createTraceTable();

        tablesContainer.getChildren().addAll(networkBox, traceBox);

        getChildren().addAll(title, controlsContainer, tablesContainer);
    }

    // --- Helper to create Network Table (Left) ---
    private VBox createNetworkTable() {
        VBox box = new VBox(10);
        box.getStyleClass().add("card");
        HBox.setHgrow(box, Priority.ALWAYS);

        Label header = new Label("Active Network Connections");
        header.setStyle("-fx-font-weight: bold; -fx-text-fill: #dfe6e9;");

        TableView<NetworkLink> table = new TableView<>(networkList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);

        TableColumn<NetworkLink, String> colSup = new TableColumn<>("Supplier Node");
        colSup.setCellValueFactory(new PropertyValueFactory<>("supplier"));

        TableColumn<NetworkLink, String> colProd = new TableColumn<>("Product Node");
        colProd.setCellValueFactory(new PropertyValueFactory<>("product"));

        table.getColumns().addAll(colSup, colProd);
        box.getChildren().addAll(header, table);
        return box;
    }

    // --- Helper to create Trace Results Table (Right) ---
    private VBox createTraceTable() {
        VBox box = new VBox(10);
        box.getStyleClass().add("card");
        HBox.setHgrow(box, Priority.ALWAYS);

        Label header = new Label("BFS Trace Results");
        header.setStyle("-fx-font-weight: bold; -fx-text-fill: #dfe6e9;");

        TableView<TraceStep> table = new TableView<>(traceList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);

        TableColumn<TraceStep, Integer> colStep = new TableColumn<>("Step");
        colStep.setCellValueFactory(new PropertyValueFactory<>("stepId"));
        colStep.setMaxWidth(50);
        colStep.setPrefWidth(50);

        TableColumn<TraceStep, String> colNode = new TableColumn<>("Entity / Node");
        colNode.setCellValueFactory(new PropertyValueFactory<>("nodeName"));
        colNode.setCellFactory(column -> new TableCell<TraceStep, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    // Highlight with a color to show it's a result
                    setStyle("-fx-text-fill: #81ecec; -fx-font-weight: bold;");
                }
            }
        });

        table.getColumns().addAll(colStep, colNode);
        box.getChildren().addAll(header, table);
        return box;
    }

    private void updateStatus(String text, boolean success) {
        statusLabel.setText(text);
        if (success) statusLabel.setStyle("-fx-text-fill: #00b894; -fx-font-weight: bold;");
        else statusLabel.setStyle("-fx-text-fill: #ff7675; -fx-font-weight: bold;");
        AnimationsUtil.fadeIn(statusLabel);
    }

    // --- INNER CLASSES FOR TABLE MODELS ---

    // Model for Table 1
    public static class NetworkLink {
        private String supplier;
        private String product;

        public NetworkLink(String supplier, String product) {
            this.supplier = supplier;
            this.product = product;
        }
        public String getSupplier() { return supplier; }
        public String getProduct() { return product; }
    }

    // Model for Table 2
    public static class TraceStep {
        private int stepId;
        private String nodeName;

        public TraceStep(int stepId, String nodeName) {
            this.stepId = stepId;
            this.nodeName = nodeName;
        }
        public int getStepId() { return stepId; }
        public String getNodeName() { return nodeName; }
    }
}