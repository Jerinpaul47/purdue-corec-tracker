
package edu.purdue.corec;

import java.sql.SQLException;
import java.util.Scanner;
import java.io.IOException;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main entry point for the Purdue CoRec Tracker application.
 *
 * @author Jerin
 * @version 6.0
 */
public class CorecTracker {

    private static final String API_URL =
            "https://goboardapi.azurewebsites.net/api/FacilityCount/"
                    + "GetCountsByAccount?AccountAPIKey="
                    + "aedeaf92-036d-4848-980b-7eb5526ea40c";

    /**
     * Starts the CoRec Tracker application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("          PURDUE COREC TRACKER");
        System.out.println("==========================================");

        RecWellApi api = new RecWellApi();

        try {
            List<Facility> facilities = api.fetchFacilities(
                    URI.create(API_URL)
            );

            // Save the latest occupancy readings to the database.
            DatabaseManager database = new DatabaseManager();

            database.createTable();
            database.saveReadings(facilities);

            System.out.println("\nSaved " + facilities.size()
                    + " facility readings to SQLite.");

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("MMM dd, hh:mm a");

            System.out.printf("%-30s %-15s %-10s%n",
                    "FACILITY", "OCCUPANCY", "STATUS");

            System.out.println(
                    "----------------------------------------------------------"
            );

            for (Facility facility : facilities) {

                String occupancy = facility.isClosed()
                        ? "--"
                        : facility.getCurrentOccupancy()
                        + " / " + facility.getCapacity();

                String status = facility.isClosed()
                        ? "CLOSED"
                        : "OPEN";

                System.out.printf("%-30s %-15s %-10s%n",
                        facility.getName(),
                        occupancy,
                        status);
            }

            System.out.println(
                    "\nTotal facilities: " + facilities.size()
            );

            // Display occupancy rankings.
            AnalyticsManager analytics = new AnalyticsManager();

            analytics.showBusiestFacilities();
            analytics.showQuietestFacilities();

            // Allow the user to view historical facility readings.
            Scanner scanner = new Scanner(System.in);

            System.out.println(
                    "\nEnter a facility name to view its history:"
            );

            String facilityName = scanner.nextLine();

            HistoryManager history = new HistoryManager();
            history.showFacilityHistory(facilityName);

            // Display average occupancy across all saved readings.
            AverageOccupancyManager averageManager =
                    new AverageOccupancyManager();

            averageManager.showAverageOccupancy();

            // Display the last API update time.
            if (!facilities.isEmpty()) {
                System.out.println("Last update: "
                        + facilities.get(0)
                        .getLastUpdated()
                        .format(formatter));
            }

            // Ask whether to start automatic data collection.
            System.out.println();
            System.out.println(
                    "Start automatic data collection? (yes/no)"
            );

            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("yes")) {
                CollectionScheduler scheduler =
                        new CollectionScheduler();

                scheduler.startCollection();
            } else {
                System.out.println(
                        "Automatic data collection was not started."
                );
            }

        } catch (IOException e) {
            System.out.println(
                    "Could not retrieve Purdue facility data."
            );
            System.out.println("Error: " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(
                    "The API request was interrupted."
            );

        } catch (SQLException e) {
            System.out.println(
                    "Database error: " + e.getMessage()
            );
        }
    }
}
