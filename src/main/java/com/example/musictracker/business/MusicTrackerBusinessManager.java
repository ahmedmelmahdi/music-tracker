package com.example.musictracker.business;

import com.example.musictracker.dao.DailyListeningLogDao;
import com.example.musictracker.dao.ListeningSessionDao;
import com.example.musictracker.dao.ListeningTrackerDao;
import com.example.musictracker.model.DailyListeningLog;
import com.example.musictracker.model.ListeningSession;
import com.example.musictracker.model.ListeningTracker;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business-layer manager for the Music Tracker application.
 *
 * <p>This class models a professional "business/service" layer by acting as the single entry point
 * to application operations. It invokes the data layer (DAO classes), and exposes all CRUD-style
 * operations through a stable, application-oriented API.</p>
 *
 * <p>Assignment alignment:
 * <ul>
 *   <li>All CRUD methods present in the data layer are made available here.</li>
 *   <li>Service/microservice layer calls this class instead of calling DAOs directly.</li>
 * </ul>
 * </p>
 */
public class MusicTrackerBusinessManager {

    /**
     * Data access object for {@link ListeningTracker}.
     */
    private final ListeningTrackerDao trackerDao = new ListeningTrackerDao();

    /**
     * Data access object for {@link DailyListeningLog}.
     */
    private final DailyListeningLogDao dailyLogDao = new DailyListeningLogDao();

    /**
     * Data access object for {@link ListeningSession}.
     */
    private final ListeningSessionDao sessionDao = new ListeningSessionDao();

    // ============================================================
    // LISTENING TRACKER (CRUD)
    // ============================================================

    /**
     * Creates a new {@link ListeningTracker}.
     *
     * @param name tracker name
     * @return newly created tracker (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public ListeningTracker createListeningTracker(String name) throws SQLException {
        return trackerDao.create(name);
    }

    /**
     * Reads a {@link ListeningTracker} by primary key.
     *
     * @param trackerId tracker primary key
     * @return tracker or {@code null} if not found
     * @throws SQLException if the database operation fails
     */
    public ListeningTracker getListeningTrackerById(long trackerId) throws SQLException {
        return trackerDao.getById(trackerId);
    }

    /**
     * Reads all {@link ListeningTracker} rows.
     *
     * @return list of trackers
     * @throws SQLException if the database operation fails
     */
    public List<ListeningTracker> getAllListeningTrackers() throws SQLException {
        return trackerDao.getAll();
    }

    /**
     * Updates the name for an existing {@link ListeningTracker}.
     *
     * @param trackerId tracker primary key
     * @param newName new tracker name
     * @return {@code true} if a row was updated; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean updateListeningTrackerName(long trackerId, String newName) throws SQLException {
        return trackerDao.updateName(trackerId, newName);
    }

    /**
     * Deletes a {@link ListeningTracker}.
     *
     * @param trackerId tracker primary key
     * @return {@code true} if a row was deleted; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean deleteListeningTracker(long trackerId) throws SQLException {
        return trackerDao.delete(trackerId);
    }

    /**
     * Saves a tracker (create if id==0, otherwise update).
     *
     * <p>This mirrors the "save" approach shown in the professor's PbjProject business manager.</p>
     *
     * @param tracker tracker to save
     * @return saved tracker (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public ListeningTracker saveListeningTracker(ListeningTracker tracker) throws SQLException {
        if (tracker == null) {
            throw new IllegalArgumentException("tracker must not be null");
        }
        if (tracker.getTrackerId() == 0) {
            return createListeningTracker(tracker.getName());
        }
        updateListeningTrackerName(tracker.getTrackerId(), tracker.getName());
        return getListeningTrackerById(tracker.getTrackerId());
    }

    // ============================================================
    // DAILY LISTENING LOG (CRUD)
    // ============================================================

    /**
     * Creates a new {@link DailyListeningLog}.
     *
     * @param trackerId parent tracker id
     * @param logDate date of the log
     * @param totalMinutes total minutes listened that day
     * @param topArtist top artist for the day
     * @param topGenre top genre for the day
     * @return newly created daily log (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public DailyListeningLog createDailyLog(long trackerId, LocalDate logDate, int totalMinutes,
                                           String topArtist, String topGenre) throws SQLException {
        return dailyLogDao.create(trackerId, logDate, totalMinutes, topArtist, topGenre);
    }

    /**
     * Reads a {@link DailyListeningLog} by primary key.
     *
     * @param dailyLogId daily log primary key
     * @return log or {@code null} if not found
     * @throws SQLException if the database operation fails
     */
    public DailyListeningLog getDailyLogById(long dailyLogId) throws SQLException {
        return dailyLogDao.getById(dailyLogId);
    }

    /**
     * Reads all {@link DailyListeningLog} rows for a tracker.
     *
     * @param trackerId parent tracker id
     * @return list of logs for the tracker
     * @throws SQLException if the database operation fails
     */
    public List<DailyListeningLog> getDailyLogsByTracker(long trackerId) throws SQLException {
        return dailyLogDao.getByTracker(trackerId);
    }


    /**
     * Reads all {@link DailyListeningLog} rows.
     *
     * @return list of daily logs
     * @throws SQLException if the database operation fails
     */
    public List<DailyListeningLog> getAllDailyLogs() throws SQLException {
        return dailyLogDao.getAll();
    }

    /**
     * Updates the summary fields for a daily log.
     *
     * @param dailyLogId daily log primary key
     * @param totalMinutes new total minutes
     * @param topArtist new top artist
     * @param topGenre new top genre
     * @return {@code true} if a row was updated; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean updateDailyLog(long dailyLogId, int totalMinutes, String topArtist, String topGenre) throws SQLException {
        return dailyLogDao.update(dailyLogId, totalMinutes, topArtist, topGenre);
    }

    /**
     * Deletes a daily log.
     *
     * @param dailyLogId daily log primary key
     * @return {@code true} if a row was deleted; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean deleteDailyLog(long dailyLogId) throws SQLException {
        return dailyLogDao.delete(dailyLogId);
    }

    /**
     * Saves a daily log (create if id==0, otherwise update).
     *
     * @param log log to save
     * @return saved log (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public DailyListeningLog saveDailyLog(DailyListeningLog log) throws SQLException {
        if (log == null) {
            throw new IllegalArgumentException("log must not be null");
        }
        if (log.getDailyLogId() == 0) {
            return createDailyLog(
                    log.getTrackerId(),
                    log.getLogDate(),
                    log.getTotalMinutes(),
                    log.getTopArtist(),
                    log.getTopGenre()
            );
        }
        updateDailyLog(log.getDailyLogId(), log.getTotalMinutes(), log.getTopArtist(), log.getTopGenre());
        return getDailyLogById(log.getDailyLogId());
    }

    // ============================================================
    // LISTENING SESSION (CRUD)
    // ============================================================

    /**
     * Creates a new {@link ListeningSession}.
     *
     * @param dailyLogId parent daily log id
     * @param start start time
     * @param end end time
     * @param minutes minutes listened in the session
     * @param artist artist listened to
     * @param genre genre listened to
     * @return newly created session (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public ListeningSession createListeningSession(long dailyLogId, LocalDateTime start, LocalDateTime end,
                                                  int minutes, String artist, String genre) throws SQLException {
        return sessionDao.create(dailyLogId, start, end, minutes, artist, genre);
    }

    /**
     * Reads a {@link ListeningSession} by primary key.
     *
     * @param sessionId session primary key
     * @return session or {@code null} if not found
     * @throws SQLException if the database operation fails
     */
    public ListeningSession getListeningSessionById(long sessionId) throws SQLException {
        return sessionDao.getById(sessionId);
    }

    /**
     * Reads all sessions for a daily log.
     *
     * @param dailyLogId parent daily log id
     * @return sessions for the daily log
     * @throws SQLException if the database operation fails
     */
    public List<ListeningSession> getListeningSessionsByDailyLog(long dailyLogId) throws SQLException {
        return sessionDao.getByDailyLog(dailyLogId);
    }


    /**
     * Reads all {@link ListeningSession} rows.
     *
     * @return list of listening sessions
     * @throws SQLException if the database operation fails
     */
    public List<ListeningSession> getAllListeningSessions() throws SQLException {
        return sessionDao.getAll();
    }

    /**
     * Updates a listening session.
     *
     * @param sessionId session primary key
     * @param start new start
     * @param end new end
     * @param minutes new minutes
     * @param artist new artist
     * @param genre new genre
     * @return {@code true} if a row was updated; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean updateListeningSession(long sessionId, LocalDateTime start, LocalDateTime end,
                                         int minutes, String artist, String genre) throws SQLException {
        return sessionDao.update(sessionId, start, end, minutes, artist, genre);
    }

    /**
     * Deletes a listening session.
     *
     * @param sessionId session primary key
     * @return {@code true} if a row was deleted; otherwise {@code false}
     * @throws SQLException if the database operation fails
     */
    public boolean deleteListeningSession(long sessionId) throws SQLException {
        return sessionDao.delete(sessionId);
    }

    /**
     * Saves a session (create if id==0, otherwise update).
     *
     * @param session session to save
     * @return saved session (re-read from database)
     * @throws SQLException if the database operation fails
     */
    public ListeningSession saveListeningSession(ListeningSession session) throws SQLException {
        if (session == null) {
            throw new IllegalArgumentException("session must not be null");
        }
        if (session.getSessionId() == 0) {
            return createListeningSession(
                    session.getDailyLogId(),
                    session.getStartTime(),
                    session.getEndTime(),
                    session.getMinutes(),
                    session.getArtist(),
                    session.getGenre()
            );
        }
        updateListeningSession(
                session.getSessionId(),
                session.getStartTime(),
                session.getEndTime(),
                session.getMinutes(),
                session.getArtist(),
                session.getGenre()
        );
        return getListeningSessionById(session.getSessionId());
    }
}
