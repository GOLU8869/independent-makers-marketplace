package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:market-api-tests;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class MarketplaceApiIntegrationTests {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) builder.method(method, HttpRequest.BodyPublishers.noBody());
        else builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
    private JsonNode read(HttpResponse<String> response, int status) throws Exception {
        assertEquals(status, response.statusCode(), response.body());
        return json.readTree(response.body());
    }
    @Test void profileAndListingWorkflow() throws Exception {
        String profile = """
            {"shopName":"Clay Studio","contactEmail":"clay-test@example.test",
             "shopDescription":"Makes ceramic kitchenware","categories":["ceramics"]}
            """;
        long owner = read(request("POST", "/api/profiles", profile), 201).get("id").asLong();
        assertEquals(409, request("POST", "/api/profiles", profile).statusCode());
        assertEquals(400, request("POST", "/api/profiles", "{\"shopName\":\"Invalid\",\"contactEmail\":\"bad\"}").statusCode());
        assertEquals(1, read(request("GET", "/api/profiles/search?tag=CeRaMiCs", null), 200).size());
        assertEquals(0, read(request("GET", "/api/profiles/search?tag=missing", null), 200).size());
        assertEquals("Clay Studio", read(request("GET", "/api/profiles/" + owner, null), 200).get("shopName").asText());
        read(request("PATCH", "/api/profiles/" + owner, "{\"shopName\":\"Clay Studio Updated\"}"), 200);
        read(request("PUT", "/api/profiles/" + owner, profile), 200);
        String listing = "{\"name\":\"Glazed tea mug\",\"description\":\"Blue stoneware\",\"tags\":[\"drinkware\"],\"ownerId\":" + owner + "}";
        long id = read(request("POST", "/api/listings", listing), 201).get("id").asLong();
        assertEquals(1, read(request("GET", "/api/listings/search?tag=DRINKWARE", null), 200).size());
        assertEquals(1, read(request("GET", "/api/listings/by-owner/" + owner, null), 200).size());
        assertEquals(404, request("GET", "/api/listings/by-owner/999999", null).statusCode());
        assertEquals(404, request("POST", "/api/listings", listing.replace("\"ownerId\":" + owner, "\"ownerId\":999999")).statusCode());
        JsonNode patched = read(request("PATCH", "/api/listings/" + id, "{\"name\":\"Blue mug\"}"), 200);
        assertEquals("Blue stoneware", patched.get("description").asText());
        read(request("PUT", "/api/listings/" + id, listing), 200);
        assertEquals("Glazed tea mug", read(request("GET", "/api/listings/" + id, null), 200).get("name").asText());
        assertTrue(read(request("GET", "/api/profiles", null), 200).size() > 0);
        assertTrue(read(request("GET", "/api/listings", null), 200).size() > 0);
    }
}
