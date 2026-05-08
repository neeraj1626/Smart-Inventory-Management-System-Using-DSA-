package ui;

import controller.ProductController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import util.AnimationsUtil;
import util.DataLoader;

public class DashboardView extends BorderPane {

    private final StackPane contentArea = new StackPane();
    private final ProductController productController = new ProductController();
    private Button activeBtn = null; // Track active button

    public DashboardView() {
        // Init Data
        DataLoader.loadProducts(productController);
        getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());

        // --- Sidebar ---
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);
        sidebar.setPadding(new Insets(20));

        // Logo / Brand
        Label logo = new Label("NEXUS");
        logo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        logo.setTextFill(Color.WHITE);
        Label subtitle = new Label("Inventory v2.0");
        subtitle.setTextFill(Color.web("#8f94fb"));
        VBox brandBox = new VBox(0, logo, subtitle);
        brandBox.setPadding(new Insets(0, 0, 30, 0));

        // Navigation
        Button btnProducts = createNavButton("📦  Products");
        Button btnSearch = createNavButton("🔍  Smart Search");
        Button btnOrders = createNavButton("🧾  Orders");
        Button btnStock = createNavButton("🚨  Stock Alerts");
        Button btnSuppliers = createNavButton("🔗  Suppliers");
        Button btnAnalytics = createNavButton("📊  Analytics");

        sidebar.getChildren().addAll(brandBox, btnProducts, btnSearch, btnOrders, btnStock, btnSuppliers, btnAnalytics);

        // --- Event Handling ---
        btnProducts.setOnAction(e -> navigate(btnProducts, new ProductView(productController)));
        btnSearch.setOnAction(e -> navigate(btnSearch, new SearchBarView(productController)));
        btnOrders.setOnAction(e -> navigate(btnOrders, new OrderView()));
        btnStock.setOnAction(e -> navigate(btnStock, new StockAlertView(productController)));
        btnSuppliers.setOnAction(e -> navigate(btnSuppliers, new SupplierView()));
        btnAnalytics.setOnAction(e -> navigate(btnAnalytics, new AnalyticsView(productController)));

        // --- Layout ---
        setLeft(sidebar);
        setCenter(contentArea);

        // Load default
        navigate(btnProducts, new ProductView(productController));
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void navigate(Button btn, Node view) {
        if (activeBtn != null) activeBtn.getStyleClass().remove("active");
        activeBtn = btn;
        activeBtn.getStyleClass().add("active");

        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
        contentArea.setPadding(new Insets(30)); // Breathing room
        AnimationsUtil.fadeIn(view);
    }
}