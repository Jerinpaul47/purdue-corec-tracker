
package edu.purdue.corec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Retrieves historical occupancy information for CoRec facilities.
 *
 * @author Jerin
 * @version 2.0
 */
public class HistoryManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:corec_tracker.db";

    /**
     * Displays the saved occupancy history for a facility.
     *
     * @param facilityName name of the facility
     * @throws SQLException if the database query fails
     */
    public void showFacilityHistory(String facilityName)
            throws SQLException {

        String sql = """
                SELECT occupancy, capacity, recorded_at
                FROM facility_readings
                WHERE facility_name = ?
                ORDER BY recorded_at ASC
                """;

        try (Connection connection =
                     DriverManager.getConnection(DATABASE_URL);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, facilityName);

            try (ResultSet results = statement.executeQuery()) {

                System.out.println();
                System.out.println("===== " + facilityName.toUpperCase()
                        + " HISTORY =====");

                System.out.printf("%-30s %-15s%n",
                        "RECORDED AT", "OCCUPANCY");

                System.out.println("---------------------------------------------");

                int count = 0;

                while (results.next()) {

                    String recordedAt =
                            results.getString("recorded_at");

                    int occupancy = results.getInt("occupancy");
                    int capacity = results.getInt("capacity");

                    System.out.printf("%-30s %-15s%n",
                            recordedAt,
                            occupancy + " / " + capacity);

                    count++;
                }

                if (count == 0) {
                    System.out.println(
                            "No historical readings found for this facility."
                    );
                } else {
                    System.out.println("---------------------------------------------");
                    System.out.println("Total readings: " + count);
                }
            }
        }
    }
}
