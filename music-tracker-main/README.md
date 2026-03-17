# Music Tracker

A full-stack music listening tracker built with Java, MySQL, and a browser-based client. The project includes:

- **Data layer**: MySQL schema and seed data
- **Business layer**: Java business manager that validates and coordinates operations
- **Service layer**: Java HTTP service hosted with `HttpServer`
- **Client layer**: User-friendly front end in `client/`

This repo is set up for a Project 4 style submission where the backend is hosted locally, the client is hosted as static files, and all major CRUD functionality can be demonstrated end to end.

## Repository Contents

- `src/main/java/com/example/musictracker/db` - database config and connection utilities
- `src/main/java/com/example/musictracker/dao` - DAO classes for trackers, daily logs, and sessions
- `src/main/java/com/example/musictracker/business` - business logic manager
- `src/main/java/com/example/musictracker/service` - HTTP host, router, handlers, request DTOs, and JSON utilities
- `client/` - browser-based front end
- `sql/` - schema creation and seed data scripts
- `Deployment_and_System_Test_Guide.pdf` - deployment + testing document for submission
- `DEPLOYMENT_AND_SYSTEM_TEST.md` - editable source version of the deployment/testing guide

## Prerequisites

Install these before running the project:

- **Java 17 or newer**
- **Maven 3.9 or newer**
- **MySQL 8.x**
- **VS Code** or another Java IDE
- A simple static file host for the client:
  - VS Code **Live Server** extension, or
  - Python 3 (`python -m http.server`)

## Database Setup

1. Open MySQL Workbench or another MySQL client.
2. Run these scripts in order:
   1. `sql/01_create_schema.sql`
   2. `sql/02_seed_data.sql`
3. Confirm that the database `music_tracker_db` now exists.

## Configure Database Credentials

Open:

`src/main/java/com/example/musictracker/db/DbConfig.java`

Update the JDBC URL, username, and password so they match your local MySQL setup.

## Build the Project

From the project root:

```bash
mvn clean package
```

A successful build creates:

`target/music-tracker-1.0.0.jar`

## Run the Backend Service

### Option A: VS Code
Open:

`src/main/java/com/example/musictracker/service/MusicTrackerServiceHost.java`

Run the `main` method.

### Option B: Terminal
From the project root:

```bash
mvn -q exec:java -Dexec.mainClass=com.example.musictracker.service.MusicTrackerServiceHost
```

When it starts successfully, the terminal should show a message similar to:

```text
MusicTrackerServiceHost started on http://localhost:8080
Health check: GET http://localhost:8080/health
```

## Run the Front End

### Option A: VS Code Live Server
1. Open `client/index.html`
2. Right-click the file
3. Choose **Open with Live Server**

### Option B: Python static server
From the project root:

```bash
cd client
python -m http.server 5173
```

Then open:

`http://localhost:5173`

## Verify the Setup

The setup is working when all of these are true:

- The backend responds at `http://localhost:8080/health`
- The browser client loads without showing raw JSON
- Clicking **Connect** in the client loads trackers
- Selecting a tracker loads daily logs
- Selecting a daily log loads sessions
- Create and update actions change both the client and the database

## Main Endpoints

### Trackers
- `GET /trackers`
- `POST /trackers`
- `GET /trackers/{id}`
- `PUT /trackers/{id}`
- `DELETE /trackers/{id}`

### Daily Logs
- `GET /logs`
- `POST /logs`
- `GET /logs/{id}`
- `PUT /logs/{id}`
- `DELETE /logs/{id}`
- `GET /trackers/{trackerId}/logs`

### Sessions
- `GET /sessions`
- `POST /sessions`
- `GET /sessions/{id}`
- `PUT /sessions/{id}`
- `DELETE /sessions/{id}`
- `GET /logs/{dailyLogId}/sessions`

## Full System Test Suggestions

For the Project 4 submission, capture screenshots that prove the client, service, business, and data layers are working together. A strong evidence set includes:

- Health check working
- Get all trackers
- Create tracker
- Update tracker
- Get single tracker
- Get logs for a tracker
- Create daily log
- Update daily log
- Get single daily log
- Get sessions for a daily log
- Create session
- Update session
- Get single session
- Optional delete operations and database proof

Use the included `Deployment_and_System_Test_Guide.pdf` for a step-by-step testing sequence and database queries to run while taking screenshots.

## Notes

- Foreign keys are configured with `ON DELETE CASCADE`, so deleting a tracker removes its logs and sessions.
- CORS is enabled so the browser client can call the Java service.
- The front end is intentionally simple and readable so non-technical users can understand what they see.
