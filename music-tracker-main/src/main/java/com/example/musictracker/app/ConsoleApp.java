package com.example.musictracker.app;

import com.example.musictracker.dao.DailyListeningLogDao;
import com.example.musictracker.dao.ListeningSessionDao;
import com.example.musictracker.dao.ListeningTrackerDao;
import com.example.musictracker.model.DailyListeningLog;
import com.example.musictracker.model.ListeningSession;
import com.example.musictracker.model.ListeningTracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    private final ListeningTrackerDao trackerDao = new ListeningTrackerDao();
    private final DailyListeningLogDao dailyDao = new DailyListeningLogDao();
    private final ListeningSessionDao sessionDao = new ListeningSessionDao();

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    public void run() {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== MUSIC TRACKER ===");
                System.out.println("1) List trackers");
                System.out.println("2) Create tracker");
                System.out.println("3) Update tracker name");
                System.out.println("4) Delete tracker");
                System.out.println("5) List daily logs by tracker");
                System.out.println("6) Create daily log");
                System.out.println("7) Update daily log");
                System.out.println("8) Delete daily log");
                System.out.println("9) List sessions by daily log");
                System.out.println("10) Create session");
                System.out.println("11) Update session");
                System.out.println("12) Delete session");
                System.out.println("0) Exit");
                System.out.print("Choose: ");

                String choice = sc.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> listTrackers();
                        case "2" -> createTracker(sc);
                        case "3" -> updateTracker(sc);
                        case "4" -> deleteTracker(sc);
                        case "5" -> listDailyLogs(sc);
                        case "6" -> createDailyLog(sc);
                        case "7" -> updateDailyLog(sc);
                        case "8" -> deleteDailyLog(sc);
                        case "9" -> listSessions(sc);
                        case "10" -> createSession(sc);
                        case "11" -> updateSession(sc);
                        case "12" -> deleteSession(sc);
                        case "0" -> { System.out.println("Bye ✅"); return; }
                        default -> System.out.println("Unknown option.");
                    }
                } catch (Exception e) {
                    System.out.println("ERROR ❌");
                    e.printStackTrace();
                }
            }
        }
    }

    private void listTrackers() throws Exception {
        List<ListeningTracker> trackers = trackerDao.getAll();
        trackers.forEach(System.out::println);
    }

    private void createTracker(Scanner sc) throws Exception {
        System.out.print("Name: ");
        ListeningTracker t = trackerDao.create(sc.nextLine().trim());
        System.out.println("Created: " + t);
    }

    private void updateTracker(Scanner sc) throws Exception {
        System.out.print("Tracker ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("New name: ");
        boolean ok = trackerDao.updateName(id, sc.nextLine().trim());
        System.out.println(ok ? "Updated ✅" : "Not found ❌");
    }

    private void deleteTracker(Scanner sc) throws Exception {
        System.out.print("Tracker ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        boolean ok = trackerDao.delete(id);
        System.out.println(ok ? "Deleted ✅" : "Not found ❌");
    }

    private void listDailyLogs(Scanner sc) throws Exception {
        System.out.print("Tracker ID: ");
        long trackerId = Long.parseLong(sc.nextLine().trim());
        List<DailyListeningLog> logs = dailyDao.getByTracker(trackerId);
        logs.forEach(System.out::println);
    }

    private void createDailyLog(Scanner sc) throws Exception {
        System.out.print("Tracker ID: ");
        long trackerId = Long.parseLong(sc.nextLine().trim());
        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(sc.nextLine().trim());
        System.out.print("Total minutes: ");
        int mins = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Top artist (blank ok): ");
        String artist = blankToNull(sc.nextLine());
        System.out.print("Top genre (blank ok): ");
        String genre = blankToNull(sc.nextLine());

        DailyListeningLog created = dailyDao.create(trackerId, date, mins, artist, genre);
        System.out.println("Created: " + created);
    }

    private void updateDailyLog(Scanner sc) throws Exception {
        System.out.print("Daily Log ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("New total minutes: ");
        int mins = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New top artist (blank ok): ");
        String artist = blankToNull(sc.nextLine());
        System.out.print("New top genre (blank ok): ");
        String genre = blankToNull(sc.nextLine());

        boolean ok = dailyDao.update(id, mins, artist, genre);
        System.out.println(ok ? "Updated ✅" : "Not found ❌");
    }

    private void deleteDailyLog(Scanner sc) throws Exception {
        System.out.print("Daily Log ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        boolean ok = dailyDao.delete(id);
        System.out.println(ok ? "Deleted ✅" : "Not found ❌");
    }

    private void listSessions(Scanner sc) throws Exception {
        System.out.print("Daily Log ID: ");
        long dailyLogId = Long.parseLong(sc.nextLine().trim());
        List<ListeningSession> sessions = sessionDao.getByDailyLog(dailyLogId);
        sessions.forEach(System.out::println);
    }

    private void createSession(Scanner sc) throws Exception {
        System.out.print("Daily Log ID: ");
        long dailyLogId = Long.parseLong(sc.nextLine().trim());
        System.out.print("Start (YYYY-MM-DDTHH:MM): ");
        LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim());
        System.out.print("End (YYYY-MM-DDTHH:MM): ");
        LocalDateTime end = LocalDateTime.parse(sc.nextLine().trim());
        System.out.print("Minutes: ");
        int mins = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Artist: ");
        String artist = sc.nextLine().trim();
        System.out.print("Genre: ");
        String genre = sc.nextLine().trim();

        ListeningSession created = sessionDao.create(dailyLogId, start, end, mins, artist, genre);
        System.out.println("Created: " + created);
    }

    private void updateSession(Scanner sc) throws Exception {
        System.out.print("Session ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("New start (YYYY-MM-DDTHH:MM): ");
        LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim());
        System.out.print("New end (YYYY-MM-DDTHH:MM): ");
        LocalDateTime end = LocalDateTime.parse(sc.nextLine().trim());
        System.out.print("New minutes: ");
        int mins = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New artist: ");
        String artist = sc.nextLine().trim();
        System.out.print("New genre: ");
        String genre = sc.nextLine().trim();

        boolean ok = sessionDao.update(id, start, end, mins, artist, genre);
        System.out.println(ok ? "Updated ✅" : "Not found ❌");
    }

    private void deleteSession(Scanner sc) throws Exception {
        System.out.print("Session ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        boolean ok = sessionDao.delete(id);
        System.out.println(ok ? "Deleted ✅" : "Not found ❌");
    }

    private String blankToNull(String s) {
        String t = s == null ? "" : s.trim();
        return t.isEmpty() ? null : t;
    }
}
