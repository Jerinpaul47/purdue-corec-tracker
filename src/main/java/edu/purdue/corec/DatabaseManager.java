package edu.purdue.corec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages the SQLite database and saves facility occupancy history.
 *
 * @author Jerin
 * @version 4.0
 */
public class DatabaseManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:corec_tracker.db";

    /**
     * Creates the database table if it does not already exist.
     *
     * @throws SQLException if the database operation fails
     */
    public void createTable() throws SQLException {

        String sql = """
                CREATE TABLE IF NOT EXISTS facility_readings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    facility_id INTEGER NOT NULL,
                    facility_name TEXT NOT NULL,
                    occupancy INTEGER NOT NULL,
                    capacity INTEGER NOT NULL,
                    is_closed INTEGER NOT NULL,
                    last_updated TEXT,
                    recorded_at TEXT NOT NULL
                )
                """;

        try (Connection connection =
                     DriverManager.getConnection(DATABASE_URL);
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
        }
    }

    /**
     * Saves a snapshot of all facilities to the database.
     *
     * @param facilities facilities retrieved from Purdue
     * @throws this basically SQLException if saving fails
     */
    public void saveReadings(List<Facility> facilities)
            throws SQLException {

        String sql = """
                INSERT INTO facility_readings
                (facility_id, facility_name, occupancy, capacity,
                 is_closed, last_updated, recorded_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DriverManager.getConnection(DATABASE_URL);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String recordedAt = LocalDateTime.now().toString();

            for (Facility facility : facilities) {

                statement.setInt(1, facility.getId());
                statement.setString(2, facility.getName());
                statement.setInt(3, facility.getCurrentOccupancy());
                statement.setInt(4, facility.getCapacity());
                statement.setInt(5, facility.isClosed() ? 1 : 0);

                if (facility.getLastUpdated() == null) {
                    statement.setNull(6, java.sql.Types.VARCHAR);
                } else {
                    statement.setString(
                            6, facility.getLastUpdated().toString()
                    );
                }

                statement.setString(7, recordedAt);
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }
}
