// weird way to check the
// database code since it may not update properly due to weird errors.
package edu.purdue.corec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Checks the records stored in the CoRec database.
 *
 * @author Jerin
 * @version 7b3
 */
public class DatabaseTest {

    public static void main(String[] args) {

        String url = "jdbc:sqlite:corec_tracker.db";

        String sql = """
                SELECT facility_name, occupancy, capacity, recorded_at
                FROM facility_readings
                LIMIT 10
                """;

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {

            int count = 0;

            System.out.println("DATABASE RECORDS");
            System.out.println("----------------------------------------");

            while (results.next()) {
                System.out.println(
                        results.getString("facility_name")
                                + " | "
                                + results.getInt("occupancy")
                                + " / "
                                + results.getInt("capacity")
                                + " | "
                                + results.getString("recorded_at")
                );

                count++;
            }

            System.out.println("----------------------------------------");
            System.out.println("Records displayed: " + count);

        } catch (Exception e) {
            System.out.println("Database test failed: " + e.getMessage());
        }
    }
}
