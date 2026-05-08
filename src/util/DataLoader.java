package util;

import com.google.gson.*;
import controller.ProductController;

import java.io.InputStream;
import java.io.InputStreamReader;

public class DataLoader {

    public static void loadProducts(ProductController controller) {

        InputStream is = DataLoader.class
                .getResourceAsStream("/data/sample-data.json");

        if (is == null) {
            throw new RuntimeException(
                    "❌ sample-products.json not found in resources/data folder"
            );
        }

        try (InputStreamReader reader = new InputStreamReader(is)) {

            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray products = root.getAsJsonArray("products");

            for (JsonElement e : products) {
                JsonObject p = e.getAsJsonObject();

                controller.addProduct(
                        p.get("id").getAsInt(),
                        p.get("name").getAsString(),
                        p.get("quantity").getAsInt(),
                        p.get("price").getAsDouble()
                );
            }

            System.out.println("✔ Sample products loaded successfully");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
