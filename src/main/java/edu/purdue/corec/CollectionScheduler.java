package edu.purdue.corec;

import java.net.URI;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.io.IOException;

/**
 * Automatically collects facility occupancy readings at regular intervals.
 *
 * @author Jerin
 * @version 1.0
 */
public class CollectionScheduler {

    private static final String API_URL =
            "https://goboardapi.azurewebsites.net/api/FacilityCount/GetCountsByAccount?AccountAPIKey=aedeaf92-036d-4848-980b-7eb5526ea40c";

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    /**
     * Starts automatic occupancy collection every five minutes.
     */
    public void startCollection() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                RecWellApi api = new RecWellApi();

                var facilities = api.fetchFacilities(
                        URI.create(API_URL)
                );

                DatabaseManager database = new DatabaseManager();
                database.createTable();
                database.saveReadings(facilities);

                System.out.println(
                        "Scheduled collection saved "
                                + facilities.size()
                                + " readings."
                );

            } catch (IOException | InterruptedException
                     | SQLException e) {
                System.out.println(
                        "Scheduled collection failed: " + e.getMessage()
                );
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
            }
        }, 0, 1, TimeUnit.HOURS);

        System.out.println(
                "Automatic collection started. Interval: 1 hour."
        );
        System.out.println("Press Ctrl+C to stop.");
    }

    /**
     * Stops automatic occupancy collection.
     */
    public void stopCollection() {
        scheduler.shutdown();
    }
}
