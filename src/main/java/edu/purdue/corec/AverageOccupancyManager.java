
package edu.purdue.corec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * Calculates average occupancy across historical facility readings.
 *
 * @author Jerin
 * @version 1.0
 */
public class AverageOccupancyManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:corec_tracker.db";

    /**
     * Displays average occupancy for every facility.
     *
     * @throws SQLException if the database query fails
     */
    public void showAverageOccupancy() throws SQLException {

        String sql = """
                SELECT facility_name,
                       AVG(occupancy) AS average_occupancy,
                       AVG(CAST(occupancy AS REAL) / capacity * 100)
                       AS average_percentage
                FROM facility_readings
                WHERE is_closed = 0 AND capacity > 0
                GROUP BY facility_id, facility_name
                ORDER BY average_percentage DESC
                """;

        try (Connection connection =
                     DriverManager.getConnection(DATABASE_URL);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {

            System.out.println();
            System.out.println("===== AVERAGE FACILITY OCCUPANCY =====");

            System.out.printf("%-30s %-18s %-12s%n",
                    "FACILITY", "AVG. PEOPLE", "AVG. USAGE");

            System.out.println("------------------------------------------------------------");

            while (results.next()) {

                String name = results.getString("facility_name");

                double averageOccupancy =
                        results.getDouble("average_occupancy");

                double averagePercentage =
                        results.getDouble("average_percentage");

                System.out.printf("%-30s %-18.1f %6.1f%%%n",
                        name, averageOccupancy, averagePercentage);
            }
        }
    }
}
