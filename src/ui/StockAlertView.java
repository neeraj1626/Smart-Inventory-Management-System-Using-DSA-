package ui;

import controller.ProductController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import model.Product;
import util.AnimationsUtil;

public class StockAlertView extends VBox {

    private final Label statusIcon = new Label("✅");
    private final Label statusTitle = new Label("System Status");
    private final Label statusMessage = new Label("All systems operational.");
    private final ProductController controller;

    public StockAlertView(ProductController controller) {
        this.controller = controller;
        setSpacing(20);
        setAlignment(Pos.CENTER);

        // Main Card
        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(400); // Centered widget look
        card.setPadding(new javafx.geometry.Insets(40));

        // Styling
        statusIcon.setStyle("-fx-font-size: 60px;");
        statusTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        statusMessage.setStyle("-fx-font-size: 16px; -fx-text-fill: #a0a0a0;");

        Button refreshBtn = new Button("Refresh Stock");
        refreshBtn.getStyleClass().add("button-outline");
        refreshBtn.setOnAction(e -> refresh());

        card.getChildren().addAll(statusIcon, statusTitle, statusMessage, refreshBtn);
        getChildren().add(card);

        refresh();
    }

    public void refresh() {
        Product critical = controller.getLowestStockProduct();

        statusIcon.getStyleClass().clear(); // Reset styles

        if (critical != null && critical.getQuantity() <= 5) {
            // Critical State
            statusIcon.setText("⚠");
            statusTitle.setText("Critical Stock Alert");
            statusMessage.setText("Immediate attention required:\n" + critical.getName() + " is running low (" + critical.getQuantity() + " left).");

            // Apply Dynamic Error Style to the VBox (handled via CSS lookups or direct style)
            statusIcon.setStyle("-fx-font-size: 60px; -fx-text-fill: #d63031;");
            AnimationsUtil.pulse(statusIcon);
        } else {
            // Normal State
            statusIcon.setText("✅");
            statusTitle.setText("Inventory Healthy");
            statusMessage.setText("Stock levels are within optimal ranges.");
            statusIcon.setStyle("-fx-font-size: 60px; -fx-text-fill: #00b894;");
            AnimationsUtil.fadeIn(statusIcon);
        }
    }
}