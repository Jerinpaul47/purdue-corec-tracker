// has 3 critical bug fixed
package edu.purdue.corec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Analyzes historical Purdue CoRec occupancy readings.
 *
 * @author Jerin
 * @version 3/4 $$
 */
public class AnalyticsManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:corec_tracker.db";

    /**
     * Displays the busiest facilities from the latest snapshot.
     *
     * @throws SQLException if the database query fails
     */
    public void showBusiestFacilities() throws SQLException {
        displayRankings(true);
    }

    /**
     * Displays the quietest facilities from the latest snapshot.
     *
     * @throws SQLException if the database query fails
     */
    public void showQuietestFacilities() throws SQLException {
        displayRankings(false);
    }

    /**
     * Retrieves and displays facility occupancy rankings.
     *
     * @param busiest true for busiest, false for quietest
     * @throws SQLException if the database query fails
     */
    private void displayRankings(boolean busiest)
            throws SQLException {

        String order = busiest ? "DESC" : "ASC";

        String sql = """
                SELECT facility_name, occupancy, capacity,
                       (CAST(occupancy AS REAL) / capacity * 100)
                       AS occupancy_percentage
                FROM facility_readings
                WHERE recorded_at = (
                    SELECT MAX(recorded_at)
                    FROM facility_readings
                )
                AND is_closed = 0
                AND capacity > 0
                ORDER BY occupancy_percentage
                """ + order + " LIMIT 5";

        try (Connection connection =
                     DriverManager.getConnection(DATABASE_URL);
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            System.out.println();

            if (busiest) {
                System.out.println("===== TOP 5 BUSIEST FACILITIES =====");
            } else {
                System.out.println("===== TOP 5 QUIETEST FACILITIES =====");
            }

            System.out.printf("%-30s %-15s %-12s%n",
                    "FACILITY", "OCCUPANCY", "UTILIZATION");

            System.out.println("-----------------------------------------------");

            while (results.next()) {
                String name = results.getString("facility_name");

                int occupancy = results.getInt("occupancy");
                int capacity = results.getInt("capacity");

                double percentage =
                        results.getDouble("occupancy_percentage");

                System.out.printf("%-30s %-15s %6.1f%%%n",
                        name,
                        occupancy + " / " + capacity,
                        percentage);
            }
        }
    }
}
