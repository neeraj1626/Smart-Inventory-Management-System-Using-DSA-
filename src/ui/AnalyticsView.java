package ui;

import analytics.AnalyticsEngine;
import controller.ProductController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import model.Product;
import util.AnimationsUtil;

import java.util.*;

public class AnalyticsView extends BorderPane {

    private final AnalyticsEngine engine = new AnalyticsEngine();
    private final ProductController controller;

    // Charts declared as fields so we can update them later
    private final PieChart pieChart = new PieChart();
    private final BarChart<String, Number> barChart;

    public AnalyticsView(ProductController controller) {
        this.controller = controller;
        this.setPadding(new javafx.geometry.Insets(20));

        // --- 1. Top Header (Title + Refresh Button) ---
        Label title = new Label("Live Analytics Dashboard");
        title.getStyleClass().add("section-title");

        Button btnRefresh = new Button("🔄 Refresh Data");
        btnRefresh.getStyleClass().add("button-outline");
        btnRefresh.setOnAction(e -> refreshData()); // Call refresh on click

        HBox header = new HBox(20, title, btnRefresh);
        header.setAlignment(Pos.CENTER_LEFT);
        setTop(header);

        // --- 2. Setup Charts (Empty initially) ---

        // Setup Pie Chart
        pieChart.setTitle("Inventory Distribution (Top 5)");
        pieChart.getStyleClass().add("card");

        // Setup Bar Chart
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Product Index");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price Value (Moving Avg)");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Price Trend Analysis");
        barChart.getStyleClass().add("card");
        barChart.setLegendVisible(false);

        // Layout Charts in a Grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new javafx.geometry.Insets(20, 0, 0, 0));

        grid.add(pieChart, 0, 0);
        grid.add(barChart, 1, 0);

        // Make charts grow
        GridPane.setHgrow(pieChart, Priority.ALWAYS);
        GridPane.setHgrow(barChart, Priority.ALWAYS);

        setCenter(grid);

        // --- 3. Load Data Immediately ---
        refreshData();
    }

    /**
     * This method fetches fresh data from the Controller
     * and updates the charts dynamically.
     */
    public void refreshData() {
        // A. Clear old data
        pieChart.getData().clear();
        barChart.getData().clear();

        // B. Get Fresh Data from System
        List<Product> products = controller.getAllProducts();
        if (products.isEmpty()) return; // Stop if no products

        // --- Prepare Data Maps ---
        Map<String, Integer> stockMap = new HashMap<>();
        List<Integer> priceList = new ArrayList<>();

        for (Product p : products) {
            stockMap.put(p.getName(), p.getQuantity());
            priceList.add((int) p.getPrice());
        }

        // --- Update Pie Chart (Top Stock) ---
        List<String> topStockNames = engine.topProducts(stockMap);
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        int limit = Math.min(5, topStockNames.size());
        for (int i = 0; i < limit; i++) {
            String name = topStockNames.get(i);
            pieData.add(new PieChart.Data(name, stockMap.get(name)));
        }
        pieChart.setData(pieData);

        // --- Update Bar Chart (Price Trends) ---
        List<Integer> smoothPrices = engine.weeklyTrend(priceList, 3);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Price Trend");

        for (int i = 0; i < smoothPrices.size(); i++) {
            series.getData().add(new XYChart.Data<>(String.valueOf(i + 1), smoothPrices.get(i)));
        }
        barChart.getData().add(series);

        // Add a nice fade animation to show update happened
        AnimationsUtil.fadeIn(this.getCenter());
    }
}