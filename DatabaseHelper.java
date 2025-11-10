package com.example.livescoreapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.lang.Math;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 8; // Use the higher version
    private static final String DATABASE_NAME = "CricketScorer.db";

    // TABLES
    public static final String TABLE_USERS = "Users";
    private static final String TABLE_MATCHES = "Matches";
    private static final String TABLE_PLAYERS = "Players";
    private static final String TABLE_BATTING = "BattingScores";
    private static final String TABLE_BOWLING = "BowlingScores";
    private static final String TABLE_GUEST_LOGINS = "GuestLogins";
    private static final String TABLE_TOURNAMENTS = "Tournaments";

    // TOURNAMENTS COLUMNS
    private static final String KEY_TOURNAMENT_ID = "id";
    private static final String KEY_TOURNAMENT_NAME = "tournament_name";
    private static final String KEY_TOURNAMENT_START_DATE = "start_date";
    private static final String KEY_TOURNAMENT_END_DATE = "end_date";
    private static final String KEY_TOURNAMENT_VENUE = "venue";
    private static final String KEY_TOURNAMENT_STATUS = "status";

    // USERS COLUMNS
    public static final String KEY_USER_ID = "id";
    public static final String KEY_USER_NAME = "name";
    public static final String KEY_USER_EMAIL = "email";
    private static final String KEY_USER_PASSWORD = "password";
    public static final String KEY_USER_PROFILE_PIC = "profile_picture";

    // MATCHES COLUMNS
    private static final String KEY_MATCH_ID = "id";
    private static final String KEY_MATCH_NAME = "match_name";
    private static final String KEY_TEAM_A = "team_a";
    private static final String KEY_TEAM_B = "team_b";
    private static final String KEY_VENUE = "venue";
    private static final String KEY_MATCH_DATE = "match_date";
    private static final String KEY_RESULT = "result";
    private static final String KEY_OVERS = "overs";
    private static final String KEY_TOSS_WINNER = "toss_winner";
    private static final String KEY_TOSS_DECISION = "toss_decision";
    private static final String KEY_STATUS = "status";
    private static final String KEY_TOURNAMENT_REF = "tournament_id";

    // PLAYERS COLUMNS
    private static final String COLUMN_PLAYER_ID = "id";
    private static final String COLUMN_PLAYER_NAME = "player_name";
    private static final String COLUMN_TEAM_NAME = "team_name";

    // BATTING COLUMNS
    private static final String COLUMN_BATTING_ID = "id";
    private static final String COLUMN_BATTING_MATCH_ID = "match_id";
    private static final String COLUMN_BATTING_TEAM = "team_name";
    private static final String COLUMN_BATTING_PLAYER = "player_name";
    private static final String COLUMN_BATTING_RUNS = "runs";
    private static final String COLUMN_BATTING_BALLS = "balls";
    private static final String COLUMN_BATTING_FOURS = "fours";
    private static final String COLUMN_BATTING_SIXES = "sixes";
    private static final String COLUMN_BATTING_DISMISSAL = "dismissal";

    // BOWLING COLUMNS
    private static final String COLUMN_BOWLING_ID = "id";
    private static final String COLUMN_BOWLING_MATCH_ID = "match_id";
    private static final String COLUMN_BOWLING_TEAM = "team_name";
    private static final String COLUMN_BOWLING_PLAYER = "player_name";
    private static final String COLUMN_BOWLING_OVERS = "overs";
    private static final String COLUMN_BOWLING_RUNS = "runs";
    private static final String COLUMN_BOWLING_WICKETS = "wickets";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. TOURNAMENTS TABLE
        String CREATE_TOURNAMENTS_TABLE = "CREATE TABLE " + TABLE_TOURNAMENTS + "("
                + KEY_TOURNAMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_TOURNAMENT_NAME + " TEXT,"
                + KEY_TOURNAMENT_START_DATE + " TEXT,"
                + KEY_TOURNAMENT_END_DATE + " TEXT,"
                + KEY_TOURNAMENT_VENUE + " TEXT,"
                + KEY_TOURNAMENT_STATUS + " TEXT)";

        // 2. USERS TABLE
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_NAME + " TEXT,"
                + KEY_USER_EMAIL + " TEXT UNIQUE,"
                + KEY_USER_PASSWORD + " TEXT,"
                + KEY_USER_PROFILE_PIC + " TEXT)";

        // 3. MATCHES TABLE (Includes FOREIGN KEY for Tournaments)
        String CREATE_MATCHES_TABLE = "CREATE TABLE " + TABLE_MATCHES + "("
                + KEY_MATCH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_MATCH_NAME + " TEXT,"
                + KEY_TEAM_A + " TEXT,"
                + KEY_TEAM_B + " TEXT,"
                + KEY_VENUE + " TEXT,"
                + KEY_MATCH_DATE + " TEXT,"
                + KEY_RESULT + " TEXT,"
                + KEY_OVERS + " TEXT,"
                + KEY_TOSS_WINNER + " TEXT,"
                + KEY_TOSS_DECISION + " TEXT,"
                + KEY_STATUS + " TEXT,"
                + KEY_TOURNAMENT_REF + " INTEGER,"
                + "FOREIGN KEY(" + KEY_TOURNAMENT_REF + ") REFERENCES " + TABLE_TOURNAMENTS + "(" + KEY_TOURNAMENT_ID + "))";

        // 4. PLAYERS TABLE
        String CREATE_PLAYERS_TABLE = "CREATE TABLE " + TABLE_PLAYERS + "("
                + COLUMN_PLAYER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PLAYER_NAME + " TEXT,"
                + COLUMN_TEAM_NAME + " TEXT)";

        // 5. BATTING TABLE
        String CREATE_BATTING_TABLE = "CREATE TABLE " + TABLE_BATTING + "("
                + COLUMN_BATTING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_BATTING_MATCH_ID + " INTEGER,"
                + COLUMN_BATTING_TEAM + " TEXT,"
                + COLUMN_BATTING_PLAYER + " TEXT,"
                + COLUMN_BATTING_RUNS + " INTEGER,"
                + COLUMN_BATTING_BALLS + " INTEGER,"
                + COLUMN_BATTING_FOURS + " INTEGER,"
                + COLUMN_BATTING_SIXES + " INTEGER,"
                + COLUMN_BATTING_DISMISSAL + " TEXT)";

        // 6. BOWLING TABLE
        String CREATE_BOWLING_TABLE = "CREATE TABLE " + TABLE_BOWLING + "("
                + COLUMN_BOWLING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_BOWLING_MATCH_ID + " INTEGER,"
                + COLUMN_BOWLING_TEAM + " TEXT,"
                + COLUMN_BOWLING_PLAYER + " TEXT,"
                + COLUMN_BOWLING_OVERS + " REAL,"
                + COLUMN_BOWLING_RUNS + " INTEGER,"
                + COLUMN_BOWLING_WICKETS + " INTEGER)";

        // 7. GUEST LOGINS TABLE
        String CREATE_GUESTS_TABLE = "CREATE TABLE " + TABLE_GUEST_LOGINS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "timestamp TEXT)";

        db.execSQL(CREATE_TOURNAMENTS_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_MATCHES_TABLE);
        db.execSQL(CREATE_PLAYERS_TABLE);
        db.execSQL(CREATE_BATTING_TABLE);
        db.execSQL(CREATE_BOWLING_TABLE);
        db.execSQL(CREATE_GUESTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all tables and recreate them
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TOURNAMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATCHES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BATTING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOWLING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GUEST_LOGINS);
        onCreate(db);
    }

    // ---------------- MATCH DATA MODEL (Inner Class) ----------------
    public static class Match implements Serializable {
        public long id;
        public String matchName, teamA, teamB, venue, matchDate, result, overs, tossWinner, tossDecision, status;

        public Match(long id, String matchName, String teamA, String teamB, String venue,
                     String matchDate, String result, String overs, String tossWinner, String tossDecision, String status) {
            this.id = id;
            this.matchName = matchName;
            this.teamA = teamA;
            this.teamB = teamB;
            this.venue = venue;
            this.matchDate = matchDate;
            this.result = result;
            this.overs = overs;
            this.tossWinner = tossWinner;
            this.tossDecision = tossDecision;
            this.status = status;
        }

        public Match(long id, String matchName, String teamA, String teamB, String venue, String matchDate, String result) {
            this(id, matchName, teamA, teamB, venue, matchDate, result, "", "", "", "");
        }
    }
    // ---------------- END MATCH DATA MODEL ----------------

    // ---------------- SCORE DATA MODELS (Inner Classes) ----------------
    public static class BattingScore implements Serializable {
        public String playerName, teamName, dismissalInfo;
        public int runsScored, ballsFaced, fours, sixes;

        public BattingScore(String playerName, int runsScored, int ballsFaced, int fours, int sixes, String dismissalInfo, String teamName) {
            this.playerName = playerName;
            this.runsScored = runsScored;
            this.ballsFaced = ballsFaced;
            this.fours = fours;
            this.sixes = sixes;
            this.dismissalInfo = dismissalInfo;
            this.teamName = teamName;
        }
    }

    public static class BowlingScore implements Serializable {
        public String playerName, teamName;
        public int ballsBowled, runsGiven, wicketsTaken;

        public BowlingScore(String playerName, int ballsBowled, int runsGiven, int wicketsTaken, String teamName) {
            this.playerName = playerName;
            this.ballsBowled = ballsBowled;
            this.runsGiven = runsGiven;
            this.wicketsTaken = wicketsTaken;
            this.teamName = teamName;
        }

        public double getOvers() {
            return ballsBowled / 6.0;
        }

        public double getEconomy() {
            return ballsBowled > 0 ? ((double) runsGiven / ballsBowled) * 6 : 0.0;
        }

        public int getWicketsTaken() {
            return wicketsTaken;
        }
    }
    // ---------------- END SCORE DATA MODELS ----------------


    // ---------------- TOURNAMENT METHODS ----------------

    public long createTournament(String name, String startDate, String endDate, String venue, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TOURNAMENT_NAME, name);
        values.put(KEY_TOURNAMENT_START_DATE, startDate);
        values.put(KEY_TOURNAMENT_END_DATE, endDate);
        values.put(KEY_TOURNAMENT_VENUE, venue);
        values.put(KEY_TOURNAMENT_STATUS, status);
        long id = db.insert(TABLE_TOURNAMENTS, null, values);
        db.close();
        return id;
    }

    public List<String> getAllTournaments() {
        List<String> tournaments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_TOURNAMENT_NAME + " FROM " + TABLE_TOURNAMENTS + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                tournaments.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tournaments;
    }

    public long getTournamentIdByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOURNAMENTS, new String[]{KEY_TOURNAMENT_ID},
                KEY_TOURNAMENT_NAME + "=?", new String[]{name}, null, null, null);
        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();
        db.close();
        return id;
    }

    public boolean updateTournamentStatus(long tournamentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TOURNAMENT_STATUS, status);
        int rows = db.update(TABLE_TOURNAMENTS, values, KEY_TOURNAMENT_ID + "=?", new String[]{String.valueOf(tournamentId)});
        db.close();
        return rows > 0;
    }

    public boolean deleteTournament(long tournamentId, boolean deleteMatches) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            if (deleteMatches) {
                // Delete associated matches
                db.delete(TABLE_MATCHES, KEY_TOURNAMENT_REF + "=?", new String[]{String.valueOf(tournamentId)});
            }
            // Delete the tournament
            int rows = db.delete(TABLE_TOURNAMENTS, KEY_TOURNAMENT_ID + "=?", new String[]{String.valueOf(tournamentId)});
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public List<Match> getMatchesByTournament(long tournamentId) {
        List<Match> matches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MATCHES, null, KEY_TOURNAMENT_REF + "=?",
                new String[]{String.valueOf(tournamentId)}, null, null, KEY_MATCH_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                matches.add(new Match(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_MATCH_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_A)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_B)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_VENUE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RESULT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_OVERS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_WINNER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_DECISION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return matches;
    }

    // ---------------- END TOURNAMENT METHODS ----------------

    // ---------------- GUEST LOGIN METHODS ----------------
    public void insertGuestLogin() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("timestamp", String.valueOf(System.currentTimeMillis()));
        db.insert(TABLE_GUEST_LOGINS, null, values);
        db.close();
    }

    public int getGuestLoginCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_GUEST_LOGINS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
    // ---------------- END GUEST LOGIN METHODS ----------------


    // ---------------- MATCH SCORE GETTERS (CRITICAL FOR DISPLAY) ----------------

    /**
     * Retrieves the total runs scored by a team in a match.
     */
    public int getTeamTotalRuns(long matchId, String teamName) {
        SQLiteDatabase db = this.getReadableDatabase();
        int totalRuns = 0;

        String query = "SELECT SUM(" + COLUMN_BATTING_RUNS + ") FROM " + TABLE_BATTING +
                " WHERE " + COLUMN_BATTING_MATCH_ID + " = ? AND " + COLUMN_BATTING_TEAM + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(matchId), teamName});

        if (cursor.moveToFirst()) {
            totalRuns = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return totalRuns;
    }

    /**
     * Retrieves the total wickets lost by a team in a match.
     */
    public int getTeamTotalWickets(long matchId, String teamName) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(" + COLUMN_BATTING_DISMISSAL + ") FROM " + TABLE_BATTING +
                " WHERE " + COLUMN_BATTING_MATCH_ID + " = ? AND " + COLUMN_BATTING_TEAM + " = ? AND " +
                COLUMN_BATTING_DISMISSAL + " != 'Not Out'";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(matchId), teamName});

        int totalWickets = 0;
        if (cursor.moveToFirst()) {
            totalWickets = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return totalWickets;
    }

    // ---------------- END MATCH SCORE GETTERS ----------------

    // ---------------- FULL USER METHODS ----------------
    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_NAME, name);
        values.put(KEY_USER_EMAIL, email);
        values.put(KEY_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, password});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    public boolean isUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_USER_ID},
                KEY_USER_EMAIL + "=?",
                new String[]{email},
                null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    public boolean changeUserPassword(int userId, String currentPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_PASSWORD},
                KEY_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        boolean result = false;
        if (cursor.moveToFirst()) {
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD));
            if (storedPassword.equals(currentPassword)) {
                ContentValues values = new ContentValues();
                values.put(KEY_USER_PASSWORD, newPassword);
                int rows = db.update(TABLE_USERS, values, KEY_USER_ID + "=?", new String[]{String.valueOf(userId)});
                result = rows > 0;
            }
        }
        cursor.close();
        db.close();
        return result;
    }

    public boolean changePasswordByEmail(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_PASSWORD, newPassword);
        int rowsAffected = db.update(TABLE_USERS, values, KEY_USER_EMAIL + "=?", new String[]{email});
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateUserProfile(int userId, String name, String email, Uri profileImageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_NAME, name);
        values.put(KEY_USER_EMAIL, email);
        if (profileImageUri != null) {
            values.put(KEY_USER_PROFILE_PIC, profileImageUri.toString());
        }
        int rows = db.update(TABLE_USERS, values, KEY_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    public String getUsernameByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String username = null;
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_NAME},
                KEY_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            username = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME));
        }
        cursor.close();
        db.close();
        return username;
    }

    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_ID}, KEY_USER_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID));
        }
        cursor.close();
        db.close();
        return userId;
    }
    // ---------------- END USER METHODS ----------------

    // ---------------- MATCH MANAGEMENT METHODS ----------------

    public long saveFullMatch(Match match, List<String> teamAPlayers, List<String> teamBPlayers) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        long matchId = -1;
        try {
            ContentValues matchValues = new ContentValues();
            matchValues.put(KEY_MATCH_NAME, match.matchName);
            matchValues.put(KEY_TEAM_A, match.teamA);
            matchValues.put(KEY_TEAM_B, match.teamB);
            matchValues.put(KEY_VENUE, match.venue);
            matchValues.put(KEY_MATCH_DATE, match.matchDate);
            matchValues.put(KEY_RESULT, match.result);
            matchValues.put(KEY_OVERS, match.overs);
            matchValues.put(KEY_TOSS_WINNER, match.tossWinner);
            matchValues.put(KEY_TOSS_DECISION, match.tossDecision);
            matchValues.put(KEY_STATUS, match.status);

            matchId = db.insert(TABLE_MATCHES, null, matchValues);
            if (matchId == -1) return -1;

            for (String playerName : teamAPlayers) {
                ContentValues playerValues = new ContentValues();
                playerValues.put(COLUMN_PLAYER_NAME, playerName);
                playerValues.put(COLUMN_TEAM_NAME, match.teamA);
                db.insert(TABLE_PLAYERS, null, playerValues);
            }

            for (String playerName : teamBPlayers) {
                ContentValues playerValues = new ContentValues();
                playerValues.put(COLUMN_PLAYER_NAME, playerName);
                playerValues.put(COLUMN_TEAM_NAME, match.teamB);
                db.insert(TABLE_PLAYERS, null, playerValues);
            }

            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
            matchId = -1;
        } finally {
            db.endTransaction();
            db.close();
        }
        return matchId;
    }

    public long getLastMatchId() {
        SQLiteDatabase db = this.getReadableDatabase();
        long lastId = -1;
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_MATCHES + " ORDER BY id DESC LIMIT 1", null);
        if (cursor.moveToFirst()) {
            lastId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_MATCH_ID));
        }
        cursor.close();
        db.close();
        return lastId;
    }

    public Match getMatchByIdObject(long matchId) {
        return getMatchById(matchId);
    }

    public Match getMatchById(long matchId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MATCHES, null, KEY_MATCH_ID + "=?",
                new String[]{String.valueOf(matchId)}, null, null, null);
        Match match = null;
        if (cursor.moveToFirst()) {
            match = new Match(
                    cursor.getLong(cursor.getColumnIndexOrThrow(KEY_MATCH_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_A)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_B)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_VENUE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_RESULT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_OVERS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_WINNER)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_DECISION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS))
            );
        }
        cursor.close();
        db.close();
        return match;
    }

    public List<String> getTeamsByMatch(long matchId) {
        List<String> teams = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MATCHES, new String[]{KEY_TEAM_A, KEY_TEAM_B},
                KEY_MATCH_ID + "=?", new String[]{String.valueOf(matchId)}, null, null, null);
        if (cursor.moveToFirst()) {
            teams.add(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_A)));
            teams.add(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_B)));
        }
        cursor.close();
        db.close();
        return teams;
    }

    public List<Match> getAllCompletedMatches() {
        List<Match> matches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String orderBy = KEY_MATCH_ID + " DESC";
        Cursor cursor = db.query(TABLE_MATCHES, null, KEY_STATUS + "=?",
                new String[]{"Completed"}, null, null, orderBy);
        if (cursor.moveToFirst()) {
            do {
                matches.add(new Match(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_MATCH_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_A)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEAM_B)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_VENUE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_MATCH_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RESULT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_OVERS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_WINNER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TOSS_DECISION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return matches;
    }

    public int deleteMatch(long matchId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = 0;
        db.beginTransaction();
        try {
            db.delete(TABLE_BATTING, COLUMN_BATTING_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});
            db.delete(TABLE_BOWLING, COLUMN_BOWLING_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});

            rowsDeleted = db.delete(TABLE_MATCHES, KEY_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
        return rowsDeleted;
    }

    public void endMatch(long matchId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_STATUS, "Completed");
        db.update(TABLE_MATCHES, values, KEY_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});
        db.close();
    }

    public boolean updateMatchStatus(Match match) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_STATUS, match.status);
        int rows = db.update(TABLE_MATCHES, values, KEY_MATCH_ID + "=?", new String[]{String.valueOf(match.id)});
        db.close();
        return rows > 0;
    }
    // ---------------- END MATCH MANAGEMENT METHODS ----------------

    // ---------------- PLAYER & SCORE RETRIEVAL/MANAGEMENT METHODS ----------------

    public List<String> getPlayersByTeam(String teamName) {
        List<String> players = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PLAYERS, new String[]{COLUMN_PLAYER_NAME},
                COLUMN_TEAM_NAME + "=?", new String[]{teamName}, null, null, COLUMN_PLAYER_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do {
                players.add(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PLAYER_NAME)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return players;
    }


    public List<BattingScore> getBattingScores(long matchId, String teamName) {
        List<BattingScore> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_BATTING +
                " WHERE " + COLUMN_BATTING_MATCH_ID + "=? " +
                "AND TRIM(LOWER(" + COLUMN_BATTING_TEAM + ")) = TRIM(LOWER(?)) " +
                "ORDER BY " + COLUMN_BATTING_PLAYER + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(matchId), teamName});

        if (cursor.moveToFirst()) {
            do {
                scores.add(new BattingScore(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATTING_PLAYER)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATTING_RUNS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATTING_BALLS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATTING_FOURS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATTING_SIXES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATTING_DISMISSAL)).trim(),
                        teamName.trim()
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return scores;
    }

    public List<BowlingScore> getBowlingScores(long matchId, String teamName) {
        List<BowlingScore> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_BOWLING +
                " WHERE " + COLUMN_BOWLING_MATCH_ID + "=? " +
                "AND TRIM(LOWER(" + COLUMN_BOWLING_TEAM + ")) = TRIM(LOWER(?)) " +
                "ORDER BY " + COLUMN_BOWLING_PLAYER + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(matchId), teamName});

        if (cursor.moveToFirst()) {
            do {
                double overs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BOWLING_OVERS));
                int ballsBowled = (int) (Math.floor(overs) * 6 + Math.round((overs - Math.floor(overs)) * 10));

                scores.add(new BowlingScore(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOWLING_PLAYER)),
                        ballsBowled,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOWLING_RUNS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOWLING_WICKETS)),
                        teamName.trim()
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return scores;
    }


    /**
     * Calculates and returns the final match result string based on stored scores.
     */
    public String getFinalResultString(long matchId) {
        Match match = getMatchById(matchId);
        if (match == null) return "Error: Match not found";

        String firstInningsBattingTeamName, secondInningsBattingTeamName;

        if (match.tossWinner != null && match.tossDecision != null) {
            if ((match.tossWinner.equals(match.teamA) && match.tossDecision.equalsIgnoreCase("Bat")) ||
                    (match.tossWinner.equals(match.teamB) && match.tossDecision.equalsIgnoreCase("Bowl"))) {
                firstInningsBattingTeamName = match.teamA;
            } else {
                firstInningsBattingTeamName = match.teamB;
            }
        } else {
            firstInningsBattingTeamName = match.teamA;
        }

        secondInningsBattingTeamName = firstInningsBattingTeamName.equals(match.teamA) ? match.teamB : match.teamA;

        // Fetch scores
        int firstInningsScore = getTeamTotalRuns(matchId, firstInningsBattingTeamName);
        int secondInningsScore = getTeamTotalRuns(matchId, secondInningsBattingTeamName);
        int secondInningsWickets = getTeamTotalWickets(matchId, secondInningsBattingTeamName);

        String winnerText = "";

        if (match.status.equalsIgnoreCase("Completed") || secondInningsScore > 0) {
            if (firstInningsScore > secondInningsScore) {
                // Win by Runs
                int runsDifference = firstInningsScore - secondInningsScore;
                winnerText = firstInningsBattingTeamName + " won by " + runsDifference + " runs";
            } else if (secondInningsScore > firstInningsScore) {
                // Win by Wickets
                int wicketsLeft = 10 - secondInningsWickets;
                winnerText = secondInningsBattingTeamName + " won by " + wicketsLeft + " wickets";
            } else if (secondInningsScore == firstInningsScore && firstInningsScore > 0) {
                winnerText = "Match Tied";
            } else {
                winnerText = match.status;
            }
        } else {
            winnerText = match.status;
        }

        return winnerText.isEmpty() ? match.status : winnerText;
    }

    public boolean saveMatch(Match match, List<BattingScore> battingScores, List<BowlingScore> bowlingScores) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        long matchId = -1;
        try {
            ContentValues matchValues = new ContentValues();
            matchValues.put(KEY_MATCH_NAME, match.matchName);
            matchValues.put(KEY_TEAM_A, match.teamA);
            matchValues.put(KEY_TEAM_B, match.teamB);
            matchValues.put(KEY_VENUE, match.venue);
            matchValues.put(KEY_MATCH_DATE, match.matchDate);
            matchValues.put(KEY_TOSS_WINNER, match.tossWinner);
            matchValues.put(KEY_TOSS_DECISION, match.tossDecision);
            matchValues.put(KEY_RESULT, match.result);
            matchValues.put(KEY_STATUS, match.status);

            if (match.overs != null && !match.overs.isEmpty()) {
                matchValues.put(KEY_OVERS, match.overs);
            }

            if (match.id > 0) {
                // Update existing match
                db.update(TABLE_MATCHES, matchValues, KEY_MATCH_ID + "=?", new String[]{String.valueOf(match.id)});
                matchId = match.id;
            } else {
                // Insert new match
                matchId = db.insert(TABLE_MATCHES, null, matchValues);
            }

            if (matchId == -1) {
                return false;
            }

            // Delete old scores before saving new ones (for updates)
            if(match.id > 0) {
                db.delete(TABLE_BATTING, COLUMN_BATTING_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});
                db.delete(TABLE_BOWLING, COLUMN_BOWLING_MATCH_ID + "=?", new String[]{String.valueOf(matchId)});
            }

            // Insert new batting scores
            for (BattingScore bs : battingScores) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_BATTING_MATCH_ID, matchId);
                values.put(COLUMN_BATTING_PLAYER, bs.playerName);
                values.put(COLUMN_BATTING_RUNS, bs.runsScored);
                values.put(COLUMN_BATTING_BALLS, bs.ballsFaced);
                values.put(COLUMN_BATTING_FOURS, bs.fours);
                values.put(COLUMN_BATTING_SIXES, bs.sixes);
                values.put(COLUMN_BATTING_DISMISSAL, bs.dismissalInfo);
                values.put(COLUMN_BATTING_TEAM, bs.teamName);
                db.insert(TABLE_BATTING, null, values);
            }

            // Insert new bowling scores
            for (BowlingScore bw : bowlingScores) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_BOWLING_MATCH_ID, matchId);
                values.put(COLUMN_BOWLING_PLAYER, bw.playerName);
                values.put(COLUMN_BOWLING_OVERS, bw.getOvers()); // Save calculated overs (e.g., 5.3)
                values.put(COLUMN_BOWLING_RUNS, bw.runsGiven);
                values.put(COLUMN_BOWLING_WICKETS, bw.wicketsTaken);
                values.put(COLUMN_BOWLING_TEAM, bw.teamName);
                db.insert(TABLE_BOWLING, null, values);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }
    // Get profile picture URI string for a user by email
    public String getUserProfileUri(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String profileUri = null;
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_PROFILE_PIC},
                KEY_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            profileUri = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PROFILE_PIC));
        }
        cursor.close();
        db.close();
        return profileUri;
    }
}