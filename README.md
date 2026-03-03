# Music Listening Tracker (Java + MySQL)

## Project Overview
This project is a console-based Java application that tracks music listening activity.
It models listening data using a relational database and provides a data access layer
with full CRUD operations.

The application allows users to:
- Manage listening trackers (profiles)
- Record daily listening summaries
- Record individual listening sessions
- Retrieve and modify records through a console-based front end

---

## Technologies Used
- Java
- MySQL
- JDBC
- VS Code

---

## Database Design
The database consists of three related tables:
1. `listening_tracker` – represents a listening profile
2. `daily_listening_log` – daily roll-up of listening activity
3. `listening_session` – individual listening sessions

Primary keys and foreign key relationships are enforced to maintain data integrity.

---

## SQL Setup
The SQL scripts are located in the `sql/` folder.

Run the scripts in the following order using MySQL Workbench:
1. `01_create_schema.sql` – creates the database schema and tables
2. `02_seed_data.sql` – inserts test data (50+ total rows across tables)

---

## Java Application Structure
- `db/` – database configuration and connection utilities
- `model/` – Java classes representing database tables
- `dao/` – data access layer implementing CRUD operations
- `app/` – console-based front end and database connection test

---

## Running the Application
1. Ensure MySQL is running and the SQL scripts have been executed.
2. Update database credentials in:
   `DbConfig.java`
3. Open `ConsoleApp.java` in VS Code.
4. Click **Run** to start the console application.
5. Use the menu options to retrieve and modify database records.

---

## Features Implemented
- Relational database with foreign keys
- 50+ rows of test data
- Full CRUD operations for all tables
- Console-based front end for data retrieval and interaction
- Separation of concerns using models, DAOs, and application layer


## Project 3: Simple Front-End Client (Web)

This repository includes a minimal browser client in `client/` that calls the Project 2 HTTP service.

### 1) Start the Project 2 HTTP Service

From the project root:

```bash
mvn -q clean package
mvn -q exec:java -Dexec.mainClass=com.example.musictracker.service.MusicTrackerServiceHost
```

The service should listen on `http://localhost:8080`.

### 2) Start the Web Client

In a *separate* terminal, from the project root:

```bash
cd client
python -m http.server 5173
```

Open:
- `http://localhost:5173`

### 3) Use the Buttons / Take Screenshots

Use the buttons to call:
- GET `/trackers` and GET `/trackers/{id}`
- GET `/logs`, GET `/logs/{id}`, and GET `/trackers/{id}/logs`
- GET `/sessions`, GET `/sessions/{id}`, and GET `/logs/{id}/sessions`

Take screenshots showing returned JSON.

> Note: CORS is enabled in `HttpUtil.applyCors(...)` and `MusicTrackerRouterHandler` handles `OPTIONS`.
