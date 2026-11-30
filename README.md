# Purdue CoRec Tracker

## About the Project

Finding a good time to visit the Purdue CoRec can be difficult, especially during busy hours when certain facilities get crowded. Purdue already provides a website that displays the current occupancy of its recreational facilities, but it only gives students a snapshot of how busy things are at that moment. It doesn't provide a simple way to look at previous occupancy readings or compare how different facilities are used over time.

I decided to build the Purdue CoRec Tracker to make better use of this information. It is a Java application that retrieves occupancy data from Purdue Recreation and Wellness (RecWell), stores the information in a local database, and uses the collected readings to analyze facility usage.

The idea is to go beyond simply displaying the current number of people at the CoRec. By saving readings over time, the application can start building a history of how busy different facilities are. This could eventually help students decide when to visit certain areas and avoid the busiest times.

This project also gave me an opportunity to work with several technologies that I wanted to get more familiar with, including HTTP requests, JSON parsing, SQL databases, and scheduled tasks in Java.

I also understand that the crowd levels at the CoRec can have a big impact on a person's motivation.

## Current Features

### 1. Live Facility Occupancy

The application retrieves current occupancy information directly from Purdue's RecWell API using Java's built-in `HttpClient`.

It displays the available recreational facilities along with their current occupancy, maximum capacity, and open or closed status. This gives users a quick overview of how busy different parts of the CoRec are without having to manually check each facility.

For example, a facility with 20 people and a capacity of 50 is displayed as `20 / 50`.

The application also handles closed facilities separately so that they are not treated as if they have zero occupancy.

### 2. Saving Data with SQLite

One of the main parts of this project is storing occupancy information instead of only displaying live data.

Every time the application retrieves information from the API, it saves a new set of readings in an SQLite database. Each reading includes the facility ID, name, current occupancy, capacity, open or closed status, the API's last update time, and the time the application recorded the data.

I chose SQLite because it is lightweight and doesn't require setting up a separate database server. The database is stored locally with the project, making it straightforward to work with through Java and JDBC.

Over time, these saved readings build a dataset that can be used for historical analysis.

### 3. Busiest and Quietest Facilities

The application uses SQL queries to identify the five busiest and five quietest facilities.

Instead of only comparing the number of people in each facility, it calculates occupancy as a percentage of the facility's total capacity. This makes comparisons more meaningful because facilities have different maximum capacities.

For example, 20 people in a facility with a capacity of 25 represents much higher usage than 20 people in a facility with a capacity of 100.

Closed facilities and facilities with invalid capacities are excluded from these rankings.

### 4. Historical Occupancy

Users can enter the name of a facility to view its previously recorded occupancy readings.

The application retrieves the saved information from SQLite and displays the recorded time along with the occupancy and capacity. This makes it possible to see how the number of people in a particular facility has changed across different snapshots.

For example, users can look up the Upper Gym and compare its occupancy across multiple readings rather than relying only on the current count.

The historical data is collected each time the application runs and saves a snapshot.

### 5. Average Occupancy

The application also calculates the average occupancy for each facility using all the readings saved in the database.

It displays two values:
- Average number of people in the facility.
- Average occupancy as a percentage of its capacity.

The results are grouped by facility and ordered by average capacity usage. This provides a better idea of which facilities have generally been busier across the collected readings.

### 6. Automatic Data Collection

To build a larger historical dataset, I added an option to automatically collect occupancy information at regular intervals.

When the application starts, users can choose whether they want to enable automatic collection. If they select yes, the application saves an initial snapshot and then retrieves and saves another snapshot every hour.

This feature uses Java's `ScheduledExecutorService`, which allows the collection task to run repeatedly in the background without requiring the user to manually restart the application each time.

Automatic collection continues while the application is running. The user can stop it by terminating the program.

## Technologies Used

| Technology | How it is used |
|---|---|
| Java 25 | Main programming language used to build the application |
| Java HttpClient | Sends requests to the Purdue RecWell API |
| Gson | Parses the JSON data returned by the API |
| SQLite | Stores facility occupancy readings and historical data |
| JDBC | Allows Java to communicate with the SQLite database |
| Maven | Manages external dependencies and project configuration |
| ScheduledExecutorService | Runs automatic data collection at hourly intervals |

## Data Source

The application uses occupancy information provided by Purdue Recreation and Wellness.

Website: https://www.purdue.edu/recwell/facility-usage/

The data is retrieved through the RecWell facility count API. The API response contains information about individual facilities, including their names, capacities, occupancy counts, and current status.

The application processes this response and uses the information to create Java objects that can be displayed and stored in the database.

## How the Application Works

The general process is:

1. The application starts and sends an HTTP GET request to the Purdue RecWell API.
2. The API returns facility information in JSON format.
3. Gson parses the response and extracts the relevant information.
4. The extracted data is stored in Java `Facility` objects.
5. The application connects to SQLite through JDBC and saves a new snapshot of facility readings.
6. SQL queries are used to calculate facility rankings and average occupancy.
7. Users can enter a facility name to retrieve its historical readings.
8. Users can optionally start automatic collection, which saves another snapshot immediately and then repeats every hour.

This separates the application into different classes, with each class handling a specific part of the program. For example, API requests, database operations, historical lookups, and analytics are handled separately rather than placing everything inside the main class.

## Database Design

The application uses a local SQLite database named `corec_tracker.db`.

The main table is called `facility_readings`. Each time a new snapshot is collected, the application inserts a record for every facility returned by the API.

The table contains the following columns:

| Column | Description |
|---|---|
| `id` | Unique ID assigned to each database record |
| `facility_id` | ID associated with the facility |
| `facility_name` | Name of the recreational facility |
| `occupancy` | Number of people recorded in the facility |
| `capacity` | Maximum capacity of the facility |
| `is_closed` | Indicates whether the facility was closed |
| `last_updated` | Last update timestamp provided by the API |
| `recorded_at` | Timestamp indicating when the application saved the reading |

Keeping both `last_updated` and `recorded_at` is useful because they represent two different things. The first comes from Purdue's API, while the second records when this application actually collected the data.

Since each collection creates a new set of records, the database can gradually build up a history of facility usage.

## Project Structure

The project is organized into multiple Java classes so that each part of the application has its own responsibility.

```text
purdue-corec-tracker/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── edu/
│   │           └── purdue/
│   │               └── corec/
│   │                   ├── CorecTracker.java
│   │                   ├── Facility.java
│   │                   ├── RecWellApi.java
│   │                   ├── DatabaseManager.java
│   │                   ├── AnalyticsManager.java
│   │                   ├── HistoryManager.java
│   │                   ├── AverageOccupancyManager.java
│   │                   └── CollectionScheduler.java
│   └── test/
├── docs/
├── pom.xml
└── README.md
```

Some of the main classes include:

- `CorecTracker.java` – Main entry point that runs the application and connects its different features.
- `Facility.java` – Represents an individual CoRec facility and stores its occupancy information.
- `RecWellApi.java` – Sends API requests and processes the returned JSON data.
- `DatabaseManager.java` – Creates the database table and saves new occupancy readings.
- `AnalyticsManager.java` – Finds the busiest and quietest facilities.
- `HistoryManager.java` – Retrieves historical readings for a selected facility.
- `AverageOccupancyManager.java` – Calculates average occupancy across saved readings.
- `CollectionScheduler.java` – Handles automatic hourly data collection.

## How to Run the Project

### Requirements

- Java Development Kit (JDK) 25
- IntelliJ IDEA or another Java IDE
- Maven

### Setup Instructions

1. Clone or download this GitHub repository.
2. Open the project in IntelliJ IDEA.
3. Make sure the project SDK is set to Java 25.
4. Allow Maven to download the required dependencies from `pom.xml`.
5. Navigate to `src/main/java/edu/purdue/corec/`.
6. Open `CorecTracker.java` and run the `main` method.

When the program starts, it retrieves the latest facility information, saves the readings to SQLite, and displays the current occupancy and analytics.

You will then be asked to enter a facility name to view its history. After the average occupancy results are displayed, the program asks whether you want to start automatic data collection.

If you choose yes, the application continues running and saves another set of readings every hour.

The database is created locally when the application first runs. Automatic collection only continues while the application remains running.

## Future Improvements

There are still several things I would like to work on if I continue developing this project.

- **Occupancy trends:** Add graphs showing how facility occupancy changes throughout the day.
- **Day comparisons:** Compare facility usage across different days of the week to identify patterns.
- **Busy and quiet hours:** Use historical readings to estimate the best times to visit different facilities.
- **Search and filtering:** Allow users to search for facilities and filter results instead of relying on manually entering a facility name.
- **Graphical interface:** Replace the current console-based interface with a graphical interface that makes the information easier to explore.
- **More historical data:** Keep collecting readings over longer periods so that the analytics are based on a larger dataset.

## Project Documentation

The planning and design materials for this project include:

- Eisenhower Matrix
- System Diagram

## Author

Jerin Paul  

#additional note for commit history
Commit	author date
7f691c2	Nov 20, 4:04 PM
3c23172	Nov 22, 6:20 PM
608fafb	Nov 23, 6:59 PM
eab397c	Nov 26, 10:19 PM
3f94068	Nov 27, 6:02 AM
