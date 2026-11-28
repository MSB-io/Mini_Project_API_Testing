import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated API Test Suite for FakeStoreAPI (Shop API).
 * Reads environment configuration directly from the exported Postman environment JSON
 * and executes all CRUD + query scenarios via Java 21 HttpClient and JUnit 5.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ShopApiTest {

    private static HttpClient client;
    private static String baseUrl;

    @BeforeAll
    static void setupEnvironment() throws IOException {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        // Load baseUrl from exported Postman environment file
        String envJson = Files.readString(Path.of("postman/FakeStoreAPI.postman_environment.json"));
        JsonObject envObj = JsonParser.parseString(envJson).getAsJsonObject();
        JsonArray values = envObj.getAsJsonArray("values");
        for (JsonElement element : values) {
            JsonObject var = element.getAsJsonObject();
            if ("baseUrl".equals(var.get("key").getAsString())) {
                baseUrl = var.get("value").getAsString();
                break;
            }
        }
        assertNotNull(baseUrl, "baseUrl must be configured in FakeStoreAPI.postman_environment.json");
        System.out.println("Loaded Postman Environment baseUrl: " + baseUrl);
    }

    private record ApiResult(int statusCode, String body, long elapsedMs) {}

    private ApiResult sendRequest(String method, String endpoint, String jsonPayload)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("User-Agent", "Java-HttpClient-API-Tester");

        if (jsonPayload != null) {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(jsonPayload));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        long start = System.currentTimeMillis();
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        long elapsedMs = System.currentTimeMillis() - start;

        System.out.printf("[%s] %s -> HTTP %d (%d ms)%n", method, endpoint, response.statusCode(), elapsedMs);
        return new ApiResult(response.statusCode(), response.body(), elapsedMs);
    }

    @Test
    @Order(1)
    @DisplayName("1. GET /products - List all products")
    void testGetAllProducts() throws IOException, InterruptedException {
        ApiResult res = sendRequest("GET", "/products", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");
        assertTrue(res.elapsedMs() < 5000, "Response time should be under 5000 ms");

        JsonArray products = JsonParser.parseString(res.body()).getAsJsonArray();
        assertFalse(products.isEmpty(), "Products list should not be empty");
        JsonObject first = products.get(0).getAsJsonObject();
        assertTrue(first.has("id") && first.has("title") && first.has("price"),
                "Product must include id, title, and price");
    }

    @Test
    @Order(2)
    @DisplayName("2. GET /products/1 - Fetch single product details")
    void testGetProductById() throws IOException, InterruptedException {
        ApiResult res = sendRequest("GET", "/products/1", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonObject product = JsonParser.parseString(res.body()).getAsJsonObject();
        assertEquals(1, product.get("id").getAsInt(), "Product ID should be 1");
        assertFalse(product.get("title").getAsString().isBlank(), "Product title should not be blank");
        assertTrue(product.get("price").getAsDouble() > 0, "Product price should be positive");
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /products?limit=5 - Limit returned products")
    void testGetLimitedProducts() throws IOException, InterruptedException {
        ApiResult res = sendRequest("GET", "/products?limit=5", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonArray products = JsonParser.parseString(res.body()).getAsJsonArray();
        assertEquals(5, products.size(), "Should return exactly 5 products");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /products/category/electronics - Filter by category")
    void testFilterProductsByCategory() throws IOException, InterruptedException {
        ApiResult res = sendRequest("GET", "/products/category/electronics", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonArray products = JsonParser.parseString(res.body()).getAsJsonArray();
        assertFalse(products.isEmpty(), "Electronics category should return items");
        for (JsonElement element : products) {
            assertEquals("electronics", element.getAsJsonObject().get("category").getAsString(),
                    "Every item must belong to electronics category");
        }
    }

    @Test
    @Order(5)
    @DisplayName("5. POST /products - Create new product")
    void testCreateProduct() throws IOException, InterruptedException {
        String payload = """
                {
                  "title": "Wireless Bluetooth Headphones",
                  "price": 79.99,
                  "description": "High-quality wireless headphones with noise cancellation",
                  "image": "https://i.pravatar.cc",
                  "category": "electronics"
                }
                """;
        ApiResult res = sendRequest("POST", "/products", payload);
        assertEquals(201, res.statusCode(), "Expected HTTP 201 Created");

        JsonObject created = JsonParser.parseString(res.body()).getAsJsonObject();
        assertTrue(created.has("id"), "Created response must include generated id");
        assertEquals("Wireless Bluetooth Headphones", created.get("title").getAsString());
    }

    @Test
    @Order(6)
    @DisplayName("6. PATCH /products/7 - Update product price")
    void testUpdateProductPrice() throws IOException, InterruptedException {
        String payload = "{\"price\": 59.99}";
        ApiResult res = sendRequest("PATCH", "/products/7", payload);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonObject updated = JsonParser.parseString(res.body()).getAsJsonObject();
        assertEquals(59.99, updated.get("price").getAsDouble(), 0.001, "Updated price should match 59.99");
    }

    @Test
    @Order(7)
    @DisplayName("7. DELETE /products/7 - Delete product")
    void testDeleteProduct() throws IOException, InterruptedException {
        ApiResult res = sendRequest("DELETE", "/products/7", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonObject deleted = JsonParser.parseString(res.body()).getAsJsonObject();
        assertEquals(7, deleted.get("id").getAsInt(), "Deleted object should reference id 7");
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /carts/1 - Verify cart details")
    void testGetCartById() throws IOException, InterruptedException {
        ApiResult res = sendRequest("GET", "/carts/1", null);
        assertEquals(200, res.statusCode(), "Expected HTTP 200 OK");

        JsonObject cart = JsonParser.parseString(res.body()).getAsJsonObject();
        assertEquals(1, cart.get("id").getAsInt(), "Cart ID should be 1");
        assertTrue(cart.has("userId"), "Cart should contain userId");
        assertTrue(cart.get("products").isJsonArray(), "Cart should contain products array");
    }
}
