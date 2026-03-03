-- =====================================================
-- 01_create_schema.sql
-- Music Listening Tracker schema
-- =====================================================

DROP DATABASE IF EXISTS music_tracker_db;
CREATE DATABASE music_tracker_db;
USE music_tracker_db;

-- -----------------------------
-- listening_tracker
-- -----------------------------
CREATE TABLE listening_tracker (
    tracker_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------
-- daily_listening_log
-- -----------------------------
CREATE TABLE daily_listening_log (
    daily_log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracker_id BIGINT NOT NULL,
    log_date DATE NOT NULL,
    total_minutes INT NOT NULL,
    top_artist VARCHAR(100),
    top_genre VARCHAR(50),

    CONSTRAINT fk_daily_tracker
        FOREIGN KEY (tracker_id)
        REFERENCES listening_tracker(tracker_id)
        ON DELETE CASCADE,

    CONSTRAINT uq_tracker_date
        UNIQUE (tracker_id, log_date)
);

-- -----------------------------
-- listening_session
-- -----------------------------
CREATE TABLE listening_session (
    session_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    daily_log_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    minutes INT NOT NULL,
    artist VARCHAR(100) NOT NULL,
    genre VARCHAR(50) NOT NULL,

    CONSTRAINT fk_session_daily
        FOREIGN KEY (daily_log_id)
        REFERENCES daily_listening_log(daily_log_id)
        ON DELETE CASCADE
);
