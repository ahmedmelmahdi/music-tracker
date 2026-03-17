# Deployment and Full System Test Guide

## Purpose

This document combines the deployment instructions and the full system test plan for the Music Tracker project. It is written so that a new user can go from downloading the repository to building, hosting, and verifying the entire application.

## Project Summary

Music Tracker is a layered Java/MySQL application with a browser client.

- **Client layer:** `client/index.html` and `client/app.js`
- **Service layer:** Java HTTP service hosted by `MusicTrackerServiceHost`
- **Business layer:** `MusicTrackerBusinessManager`
- **Data layer:** MySQL database plus DAO classes

The system tracks three related entities:

1. Listening trackers
2. Daily listening logs
3. Listening sessions

## Prerequisites

Before you begin, install and confirm these tools:

- Java 17+
- Maven 3.9+
- MySQL 8.x
- VS Code or another Java IDE
- A browser
- Either:
  - VS Code Live Server extension, or
  - Python 3 for a static file server

## Step-by-Step Deployment Instructions

### 1. Download the repository

From GitHub:

1. Open the repository page
2. Click **Code**
3. Click **Download ZIP**
4. Unzip the project to a local folder
5. Open the folder in VS Code

### 2. Configure MySQL

1. Start MySQL
2. Open MySQL Workbench
3. Run `sql/01_create_schema.sql`
4. Run `sql/02_seed_data.sql`
5. Confirm the schema `music_tracker_db` exists

### 3. Configure Java database credentials

Open:

`src/main/java/com/example/musictracker/db/DbConfig.java`

Set:
- JDBC URL
- username
- password

These values must match your local MySQL installation.

### 4. Build the project

From the project root:

```bash
mvn clean package
```

Success indicator:
- Build finishes without errors
- `target/music-tracker-1.0.0.jar` exists

### 5. Host the back end

Open:

`src/main/java/com/example/musictracker/service/MusicTrackerServiceHost.java`

Run the `main` method in VS Code.

Alternative terminal command:

```bash
mvn -q exec:java -Dexec.mainClass=com.example.musictracker.service.MusicTrackerServiceHost
```

Success indicator:

```text
MusicTrackerServiceHost started on http://localhost:8080
Health check: GET http://localhost:8080/health
```

### 6. Host the front end

Use one of these methods.

#### Method A: Live Server
1. Open `client/index.html`
2. Right-click
3. Choose **Open with Live Server**

#### Method B: Python

```bash
cd client
python -m http.server 5173
```

Then open:

`http://localhost:5173`

### 7. Confirm end-to-end success

The deployment succeeded when:

- The backend health check returns `OK`
- The front end loads
- The client connects to `http://localhost:8080`
- Existing seed trackers appear
- Logs appear when a tracker is selected
- Sessions appear when a log is selected

## Full System Test Evidence Plan

This project should be tested end to end. The client proves the service/business layers are running, and MySQL query results prove the data layer changed correctly.

> Important: Real screenshots must be taken on the running system before final submission. The sections below are the exact evidence sequence to capture.

## Test 1 - Health Check

### Client / service evidence
Open:

`http://localhost:8080/health`

Expected result: `OK`

### Suggested screenshot
- Browser tab showing `/health`
- Terminal showing the Java service is running

## Test 2 - Get all trackers

### Client action
Open the front end and click **Connect**.

Expected result:
- A list of trackers appears in the left panel

### Database evidence query

```sql
USE music_tracker_db;
SELECT tracker_id, name, created_at
FROM listening_tracker
ORDER BY tracker_id;
```

### Screenshots to capture
- Client showing tracker list
- Database query results showing matching trackers

## Test 3 - Create a tracker

### Client action
Use the **Add tracker** form and create a new tracker such as:

- Name: `Project 4 Demo Tracker`

Expected result:
- The tracker appears in the client list immediately

### Database evidence query

```sql
SELECT tracker_id, name, created_at
FROM listening_tracker
WHERE name = 'Project 4 Demo Tracker';
```

### Screenshots to capture
- Client showing the new tracker
- Database row showing the inserted tracker

## Test 4 - Update a tracker

### Client action
Select the new tracker and change its name to:

`Project 4 Updated Tracker`

Expected result:
- The new name appears in the client

### Database evidence query

```sql
SELECT tracker_id, name, created_at
FROM listening_tracker
WHERE name = 'Project 4 Updated Tracker';
```

### Screenshots to capture
- Client showing the updated tracker name
- Database row showing the updated name

## Test 5 - Get a single tracker

### Client action
Keep the updated tracker selected in the client.

### Service evidence
Open this in the browser or Postman, replacing the id with the tracker id shown in MySQL:

`http://localhost:8080/trackers/{trackerId}`

### Database evidence query

```sql
SELECT tracker_id, name, created_at
FROM listening_tracker
WHERE tracker_id = <trackerId>;
```

### Screenshots to capture
- Browser/Postman showing the single tracker response
- Database record for the same tracker

## Test 6 - Create a daily log

### Client action
Select the updated tracker, then create a log such as:

- Date: `2026-03-16`
- Total minutes: `90`
- Top artist: `Taylor Swift`
- Top genre: `Pop`

Expected result:
- The new daily log appears under the selected tracker

### Database evidence query

```sql
SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre
FROM daily_listening_log
WHERE tracker_id = <trackerId>
ORDER BY daily_log_id DESC;
```

### Screenshots to capture
- Client showing the new daily log
- Database row showing the inserted daily log

## Test 7 - Update a daily log

### Client action
Edit the same log, for example:

- Total minutes: `120`
- Top artist: `SZA`
- Top genre: `R&B`

Expected result:
- The edited values appear in the client

### Database evidence query

```sql
SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre
FROM daily_listening_log
WHERE daily_log_id = <dailyLogId>;
```

### Screenshots to capture
- Client showing the updated daily log
- Database row showing the updated values

## Test 8 - Get a single daily log

### Service evidence
Open:

`http://localhost:8080/logs/{dailyLogId}`

### Database evidence query

```sql
SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre
FROM daily_listening_log
WHERE daily_log_id = <dailyLogId>;
```

### Screenshots to capture
- Browser/Postman showing the single daily log response
- Matching database record

## Test 9 - Create a listening session

### Client action
Select the daily log and create a session such as:

- Start: `2026-03-16T09:00`
- End: `2026-03-16T09:45`
- Minutes: `45`
- Artist: `SZA`
- Genre: `R&B`

Expected result:
- The session appears in the sessions table

### Database evidence query

```sql
SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre
FROM listening_session
WHERE daily_log_id = <dailyLogId>
ORDER BY session_id DESC;
```

### Screenshots to capture
- Client showing the new session
- Database row showing the inserted session

## Test 10 - Update a listening session

### Client action
Edit the same session, for example:

- End: `2026-03-16T10:00`
- Minutes: `60`
- Artist: `SZA`
- Genre: `R&B`

Expected result:
- The updated session values appear in the client

### Database evidence query

```sql
SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre
FROM listening_session
WHERE session_id = <sessionId>;
```

### Screenshots to capture
- Client showing the updated session
- Database row showing the updated session

## Test 11 - Get a single session

### Service evidence
Open:

`http://localhost:8080/sessions/{sessionId}`

### Database evidence query

```sql
SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre
FROM listening_session
WHERE session_id = <sessionId>;
```

### Screenshots to capture
- Browser/Postman showing the single session response
- Matching database record

## Test 12 - Optional delete tests

Delete is encouraged but optional. If you want stronger evidence, capture it.

### Delete a session

```sql
SELECT *
FROM listening_session
WHERE session_id = <sessionId>;
```

### Delete a daily log

```sql
SELECT *
FROM daily_listening_log
WHERE daily_log_id = <dailyLogId>;
```

### Delete a tracker

```sql
SELECT *
FROM listening_tracker
WHERE tracker_id = <trackerId>;
```

Expected result:
- The deleted record no longer appears in the client
- The query returns zero rows

## Suggested Screenshot File Names

- `01-backend-running.png`
- `02-health-check.png`
- `03-get-all-trackers-client.png`
- `04-get-all-trackers-db.png`
- `05-create-tracker-client.png`
- `06-create-tracker-db.png`
- `07-update-tracker-client.png`
- `08-update-tracker-db.png`
- `09-get-tracker-by-id-service.png`
- `10-get-tracker-by-id-db.png`
- `11-create-log-client.png`
- `12-create-log-db.png`
- `13-update-log-client.png`
- `14-update-log-db.png`
- `15-get-log-by-id-service.png`
- `16-get-log-by-id-db.png`
- `17-create-session-client.png`
- `18-create-session-db.png`
- `19-update-session-client.png`
- `20-update-session-db.png`
- `21-get-session-by-id-service.png`
- `22-get-session-by-id-db.png`

## Final Submission Checklist

Before submitting the Blackboard repo link, verify that the GitHub repository contains:

- Updated code
- A populated `README.md`
- `Deployment_and_System_Test_Guide.pdf` in the repo root
- Any supporting markdown/source files you want to keep
- Optional screenshot image files if you want the repo itself to show evidence

## Success Criteria

A reviewer should be able to:

1. Download the ZIP from GitHub
2. Set up MySQL using the provided SQL scripts
3. Update `DbConfig.java`
4. Build the project with Maven
5. Run the Java service
6. Host the front end
7. Use the client to create, update, and retrieve records
8. Compare the client behavior with the database state
9. Read the README and deployment guide without needing extra explanation
