package edu.purdue.corec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Retrieves and processes facility information from Purdue RecWell.
 *
 * @author Jerin
 * @version 3.0 updated for the 3rd time
 */
public class RecWellApi {

    private final HttpClient client;

    /**
     * Creates an HTTP client for retrieving facility information.
     */
    public RecWellApi() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Retrieves current facility information from Purdue.
     *
     * @param requestUri complete API request address
     * @return list of facilities
     * @throws IOException if the request fails
     * @throws InterruptedException if the request is interrupted
     */
    public List<Facility> fetchFacilities(URI requestUri)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(requestUri)
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "API request failed. Status code: "
                            + response.statusCode()
            );
        }

        // Parse the JSON array returned by Purdue.
        JsonArray data = JsonParser.parseString(response.body())
                .getAsJsonArray();

        List<Facility> facilities = new ArrayList<>();

        for (JsonElement element : data) {
            JsonObject item = element.getAsJsonObject();

            int id = item.get("LocationId").getAsInt();
            String name = item.get("LocationName").getAsString().trim();
            int occupancy = item.get("LastCount").getAsInt();
            int capacity = item.get("TotalCapacity").getAsInt();
            boolean closed = item.get("IsClosed").getAsBoolean();

            LocalDateTime lastUpdated = LocalDateTime.parse(
                    item.get("LastUpdatedDateAndTime").getAsString()
            );

            facilities.add(new Facility(
                    id, name, occupancy, capacity, closed, lastUpdated
            ));
        }

        return facilities;
    }
}
