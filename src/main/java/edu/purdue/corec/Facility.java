package edu.purdue.corec;

import java.time.LocalDateTime;

/**
 * Represents a Purdue Recreation and Wellness facility.
 *
 * @author Jerin
 * @version 3.0 updated 3 times
 */
public class Facility {

    private final int id;
    private final String name;
    private final int currentOccupancy;
    private final int capacity;
    private final boolean closed;
    private final LocalDateTime lastUpdated;

    /**
     * Creates a facility with its occupancy information.
     *
     * @param id unique facility location ID
     * @param name facility name
     * @param currentOccupancy current number of people
     * @param capacity maximum facility capacity
     * @param closed whether the facility is closed
     * @param lastUpdated time of the latest counter update
     */
    public Facility(int id, String name, int currentOccupancy,
                    int capacity, boolean closed,
                    LocalDateTime lastUpdated) {
        this.id = id;
        this.name = name;
        this.currentOccupancy = currentOccupancy;
        this.capacity = capacity;
        this.closed = closed;
        this.lastUpdated = lastUpdated;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isClosed() {
        return closed;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Calculates the percentage of facility capacity occupied.
     *
     * @return occupancy percentage
     */
    public double getOccupancyPercentage() {
        if (capacity <= 0) {
            return 0.0;
        }

        return (double) currentOccupancy / capacity * 100;
    }
}
