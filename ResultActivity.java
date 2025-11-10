package com.example.livescoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.livescoreapp.DatabaseHelper.BattingScore;
import com.example.livescoreapp.DatabaseHelper.BowlingScore;
import com.example.livescoreapp.DatabaseHelper.Match;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long matchId = -1;
    private boolean isGuest = false;

    private TextView tvWinnerName, tvWinMargin;
    private TextView tvTeam1Name, tvTeam1Score, tvTeam1Overs, tvTeam1Rr;
    private TextView tvTeam2Name, tvTeam2Score, tvTeam2Overs, tvTeam2Rr;
    private TextView tvTopBatsmanName, tvTopBatsmanScore, tvTopBatsmanSr;
    private TextView tvTopBowlerName, tvTopBowlerWickets, tvTopBowlerEconomy;
    private TextView tvVenue, tvDate, tvOversDetails, tvToss;
    private AppCompatButton btnNewMatch, btnBackToHome;
    private CardView team1ScoreCard, team2ScoreCard;

    private Match displayMatchDetails; // Stores the match details (from DB or Intent)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.matchresult);

        // NOTE: DatabaseHelper object instantiation assumes a public constructor
        dbHelper = new DatabaseHelper(this);

        initViews();

        isGuest = getIntent().getBooleanExtra("IS_GUEST", false);
        matchId = getIntent().getLongExtra("MATCH_ID", -1);

        if (!isGuest && matchId == -1) {
            Toast.makeText(this, "Error: Match ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadAndDisplayResults();
        setupClickListeners();
    }

    private void initViews() {
        tvWinnerName = findViewById(R.id.tv_winner_name);
        tvWinMargin = findViewById(R.id.tv_win_margin);
        team1ScoreCard = findViewById(R.id.team1_score_card);
        tvTeam1Name = findViewById(R.id.tv_team1_name);
        tvTeam1Score = findViewById(R.id.tv_team1_score);
        tvTeam1Overs = findViewById(R.id.tv_team1_overs);
        tvTeam1Rr = findViewById(R.id.tv_team1_rr);
        team2ScoreCard = findViewById(R.id.team2_score_card);
        tvTeam2Name = findViewById(R.id.tv_team2_name);
        tvTeam2Score = findViewById(R.id.tv_team2_score);
        tvTeam2Overs = findViewById(R.id.tv_team2_overs);
        tvTeam2Rr = findViewById(R.id.tv_team2_rr);
        tvTopBatsmanName = findViewById(R.id.tv_top_batsman_name);
        tvTopBatsmanScore = findViewById(R.id.tv_top_batsman_score);
        tvTopBatsmanSr = findViewById(R.id.tv_top_batsman_sr);
        tvTopBowlerName = findViewById(R.id.tv_top_bowler_name);
        tvTopBowlerWickets = findViewById(R.id.tv_top_bowler_wickets);
        tvTopBowlerEconomy = findViewById(R.id.tv_top_bowler_economy);
        tvVenue = findViewById(R.id.tv_venue);
        tvDate = findViewById(R.id.tv_date);
        tvOversDetails = findViewById(R.id.tv_overs_details);
        tvToss = findViewById(R.id.tv_toss);
        btnNewMatch = findViewById(R.id.btn_new_match);
        btnBackToHome = findViewById(R.id.btn_back_to_home);
        // Set back button listener
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    /** Determine innings order based on toss winner and decision */
    private String[] determineInningsOrder(Match match) {
        String teamA = match.teamA.trim();
        String teamB = match.teamB.trim();
        String firstBattingTeam = teamA;
        String secondBattingTeam = teamB;

        if (match.tossWinner != null && match.tossDecision != null) {
            String tossWinnerTrimmed = match.tossWinner.trim();
            String tossDecisionTrimmed = match.tossDecision.trim();

            if (tossWinnerTrimmed.equalsIgnoreCase(teamA)) {
                firstBattingTeam = tossDecisionTrimmed.equalsIgnoreCase("Bat") ? teamA : teamB;
            } else if (tossWinnerTrimmed.equalsIgnoreCase(teamB)) {
                firstBattingTeam = tossDecisionTrimmed.equalsIgnoreCase("Bat") ? teamB : teamA;
            }

            secondBattingTeam = firstBattingTeam.equals(teamA) ? teamB : teamA;
        }

        return new String[]{firstBattingTeam, secondBattingTeam};
    }

    /** Main method — loads and displays all match data */
    private void loadAndDisplayResults() {
        if (isGuest) {
            loadGuestResults();
        } else {
            loadRegisteredResults();
        }
    }

    // Handles data loading and display for registered users
    private void loadRegisteredResults() {
        Match match = dbHelper.getMatchById(matchId);
        if (match == null) return;
        this.displayMatchDetails = match; // Store match details

        String teamA = match.teamA.trim();
        String teamB = match.teamB.trim();

        String[] inningsOrder = determineInningsOrder(match);
        String firstBatting = inningsOrder[0];
        String secondBatting = inningsOrder[1];

        // 1. Fetch ALL data (Batting/Bowling lists)
        List<BattingScore> teamABattingList = dbHelper.getBattingScores(matchId, teamA);
        List<BattingScore> teamBBattingList = dbHelper.getBattingScores(matchId, teamB);

        List<BowlingScore> teamABowlingList = dbHelper.getBowlingScores(matchId, teamA);
        List<BowlingScore> teamBBowlingList = dbHelper.getBowlingScores(matchId, teamB);

        // 2. Calculate Team A Score/Wkts/Balls
        int teamARuns = teamABattingList.stream().mapToInt(b -> b.runsScored).sum();
        int teamAWkts = (int) teamABattingList.stream().filter(b -> !b.dismissalInfo.equalsIgnoreCase("Not Out")).count();
        int teamABalls = teamABattingList.stream().mapToInt(b -> b.ballsFaced).sum();

        // 3. Calculate Team B Score/Wkts/Balls
        int teamBRuns = teamBBattingList.stream().mapToInt(b -> b.runsScored).sum();
        int teamBWkts = (int) teamBBattingList.stream().filter(b -> !b.dismissalInfo.equalsIgnoreCase("Not Out")).count();
        int teamBBalls = teamBBattingList.stream().mapToInt(b -> b.ballsFaced).sum();

        // 4. Use the saved result from the database
        String resultText = match.result;

        String winner;
        String margin;

        if (resultText.contains("won by")) {
            winner = resultText.substring(0, resultText.indexOf(" won by"));
            margin = resultText.substring(resultText.indexOf(" won by"));
        } else if (resultText.contains("Match Tied")) {
            winner = "Match Tied";
            margin = "";
        } else {
            winner = "Match Incomplete";
            margin = match.status;
        }


        // Display Data
        displayResult(match, teamA, teamB, teamABattingList, teamBBattingList, teamABowlingList, teamBBowlingList,
                teamARuns, teamAWkts, teamABalls, teamBRuns, teamBWkts, teamBBalls, winner, margin);
    }

    // Handles data loading and display for guest users (from Intent)
    private void loadGuestResults() {
        Intent intent = getIntent();

        // Get the completed Match object passed from ScoringActivity or MainActivity (temporary history)
        Match match = (Match) intent.getSerializableExtra(MainActivity.EXTRA_GUEST_MATCH_RESULT);

        if (match == null) {
            Toast.makeText(this, "Guest match details incomplete (Match object missing).", Toast.LENGTH_LONG).show();
            return;
        }

        this.displayMatchDetails = match; // Store match details

        // Extract static match info
        String teamA = match.teamA;
        String teamB = match.teamB;
        String resultText = match.result;

        // Determine Winner from result string
        String winner = resultText.contains("won by") ? resultText.substring(0, resultText.indexOf(" won by")) : resultText;
        String margin = resultText.contains("won by") ? resultText.substring(resultText.indexOf(" won by")) : "";

        // --- CRITICAL FIX: Get the score maps from the new bundle extra ---
        Bundle scoreBundle = intent.getBundleExtra(MainActivity.EXTRA_GUEST_DETAILED_SCORES);

        // Fallback for immediate navigation from ScoringActivity (where individual maps might be sent)
        if (scoreBundle == null) {
            scoreBundle = new Bundle();
            scoreBundle.putSerializable("I1_BATTING_SCORES_GUEST", intent.getSerializableExtra("I1_BATTING_SCORES_GUEST"));
            scoreBundle.putSerializable("I2_BATTING_SCORES_GUEST", intent.getSerializableExtra("I2_BATTING_SCORES_GUEST"));
            scoreBundle.putSerializable("I1_BOWLING_SCORES_GUEST", intent.getSerializableExtra("I1_BOWLING_SCORES_GUEST"));
            scoreBundle.putSerializable("I2_BOWLING_SCORES_GUEST", intent.getSerializableExtra("I2_BOWLING_SCORES_GUEST"));
            scoreBundle.putString("I1_TEAM_NAME", intent.getStringExtra("I1_TEAM_NAME"));
            scoreBundle.putString("I2_TEAM_NAME", intent.getStringExtra("I2_TEAM_NAME"));
        }


        // --- Get Innings Team Names from Bundle/Intent ---
        // Prioritize the bundle if it exists
        String i1TeamName = scoreBundle.getString("I1_TEAM_NAME", intent.getStringExtra("I1_TEAM_NAME"));
        String i2TeamName = scoreBundle.getString("I2_TEAM_NAME", intent.getStringExtra("I2_TEAM_NAME"));

        if (i1TeamName == null || i2TeamName == null) {
            Toast.makeText(this, "Error: Innings team names missing for guest result mapping.", Toast.LENGTH_LONG).show();
            // Fallback to zero score display in case of missing data
            displayResult(match, teamA, teamB, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), 0, 0, 0, 0, 0, 0, winner, margin);
            return;
        }

        // --- Complex Guest Score Parsing (Uses the data from the Bundle) ---
        List<BattingScore> i1BattingList = new ArrayList<>();
        List<BattingScore> i2BattingList = new ArrayList<>();
        List<BowlingScore> i1BowlingList = new ArrayList<>();
        List<BowlingScore> i2BowlingList = new ArrayList<>();

        // Use the bundle for retrieval
        HashMap<String, BattingScore> i1BattingMap = (HashMap<String, BattingScore>) scoreBundle.getSerializable("I1_BATTING_SCORES_GUEST");
        HashMap<String, BattingScore> i2BattingMap = (HashMap<String, BattingScore>) scoreBundle.getSerializable("I2_BATTING_SCORES_GUEST");
        HashMap<String, BowlingScore> i1BowlingMap = (HashMap<String, BowlingScore>) scoreBundle.getSerializable("I1_BOWLING_SCORES_GUEST");
        HashMap<String, BowlingScore> i2BowlingMap = (HashMap<String, BowlingScore>) scoreBundle.getSerializable("I2_BOWLING_SCORES_GUEST");

        if (i1BattingMap != null) i1BattingList.addAll(i1BattingMap.values());
        if (i2BattingMap != null) i2BattingList.addAll(i2BattingMap.values());
        if (i1BowlingMap != null) i1BowlingList.addAll(i1BowlingMap.values());
        if (i2BowlingMap != null) i2BowlingList.addAll(i2BowlingMap.values());

        // Calculate I1 and I2 totals
        int i1Runs = i1BattingList.stream().mapToInt(b -> b.runsScored).sum();
        int i1Wkts = (int) i1BattingList.stream().filter(b -> !b.dismissalInfo.equalsIgnoreCase("Not Out")).count();
        int i1Balls = i1BattingList.stream().mapToInt(b -> b.ballsFaced).sum();

        int i2Runs = i2BattingList.stream().mapToInt(b -> b.runsScored).sum();
        int i2Wkts = (int) i2BattingList.stream().filter(b -> !b.dismissalInfo.equalsIgnoreCase("Not Out")).count();
        int i2Balls = i2BattingList.stream().mapToInt(b -> b.ballsFaced).sum();

        // --- CRITICAL MAPPING LOGIC ---
        int teamARuns, teamAWkts, teamABalls;
        int teamBRuns, teamBWkts, teamBBalls;
        List<BattingScore> teamABattingList, teamBBattingList;
        List<BowlingScore> teamABowlingList, teamBBowlingList;

        // Check which static Team (Team A or Team B) corresponds to Innings 1 (I1TeamName)
        if (teamA.equals(i1TeamName)) {
            // Team A batted first (I1), Team B batted second (I2)
            teamARuns = i1Runs; teamAWkts = i1Wkts; teamABalls = i1Balls;
            teamBRuns = i2Runs; teamBWkts = i2Wkts; teamBBalls = i2Balls;
            teamABattingList = i1BattingList; teamBBattingList = i2BattingList;
            // The team that bowled in I1 is the team that batted in I2 (Team B)
            teamABowlingList = i2BowlingList;
            // The team that bowled in I2 is the team that batted in I1 (Team A)
            teamBBowlingList = i1BowlingList;
        } else {
            // Team B batted first (I1), Team A batted second (I2)
            teamARuns = i2Runs; teamAWkts = i2Wkts; teamABalls = i2Balls;
            teamBRuns = i1Runs; teamBWkts = i1Wkts; teamBBalls = i1Balls;
            teamABattingList = i2BattingList; teamBBattingList = i1BattingList;
            // The team that bowled in I1 is the team that batted in I2 (Team A)
            teamABowlingList = i1BowlingList;
            // The team that bowled in I2 is the team that batted in I1 (Team B)
            teamBBowlingList = i2BowlingList;
        }
        // --- END MAPPING LOGIC ---

        // Display Data using the correctly mapped scores and lists
        displayResult(match, teamA, teamB, teamABattingList, teamBBattingList, teamABowlingList, teamBBowlingList,
                teamARuns, teamAWkts, teamABalls, teamBRuns, teamBWkts, teamBBalls, winner, margin);
    }

    // Centralized display logic
    private void displayResult(Match match, String teamA, String teamB, List<BattingScore> teamABattingList,
                               List<BattingScore> teamBBattingList, List<BowlingScore> teamABowlingList,
                               List<BowlingScore> teamBBowlingList, int teamARuns, int teamAWkts, int teamABalls,
                               int teamBRuns, int teamBWkts, int teamBBalls, String winner, String margin) {

        tvWinnerName.setText(winner);
        tvWinMargin.setText(margin);

        // Scorecards
        populateScorecard(tvTeam1Name, tvTeam1Score, tvTeam1Overs, tvTeam1Rr, teamA,
                teamARuns, teamAWkts, teamABalls);

        populateScorecard(tvTeam2Name, tvTeam2Score, tvTeam2Overs, tvTeam2Rr, teamB,
                teamBRuns, teamBWkts, teamBBalls);

        // Highlight winner (R.color.btn_green_background is assumed to be defined)
        int colorGreen = ContextCompat.getColor(this, R.color.btn_green_background);
        int colorWhite = ContextCompat.getColor(this, android.R.color.white);

        if (winner.equals(teamA)) {
            team1ScoreCard.setCardBackgroundColor(colorGreen);
            team2ScoreCard.setCardBackgroundColor(colorWhite);
        } else if (winner.equals(teamB)) {
            team2ScoreCard.setCardBackgroundColor(colorGreen);
            team1ScoreCard.setCardBackgroundColor(colorWhite);
        } else {
            // For Tie/Incomplete, leave both as default white/light theme
            team1ScoreCard.setCardBackgroundColor(colorWhite);
            team2ScoreCard.setCardBackgroundColor(colorWhite);
        }

        // Top performers
        List<BattingScore> allBatting = new ArrayList<>(teamABattingList);
        allBatting.addAll(teamBBattingList);
        allBatting.stream().max(Comparator.comparingInt(b -> b.runsScored)).ifPresent(this::displayTopBatsman);

        List<BowlingScore> allBowling = new ArrayList<>(teamABowlingList);
        allBowling.addAll(teamBBowlingList);
        if (!allBowling.isEmpty()) {
            int maxWickets = allBowling.stream().mapToInt(BowlingScore::getWicketsTaken).max().orElse(0);
            allBowling.stream()
                    .filter(b -> b.getWicketsTaken() == maxWickets)
                    .min(Comparator.comparingDouble(BowlingScore::getEconomy))
                    .ifPresent(this::displayTopBowler);
        }

        // Other match details
        tvVenue.setText("Venue: " + match.venue);
        tvDate.setText("Date: " + match.matchDate);
        tvOversDetails.setText("Overs: " + match.overs);

        // CRITICAL FIX: Use the toss details from the Match object
        String tossDetail;
        if (match.tossWinner != null && !match.tossWinner.trim().isEmpty() &&
                match.tossDecision != null && !match.tossDecision.trim().isEmpty()) {
            tossDetail = match.tossWinner + " won the toss and chose to " + match.tossDecision;
        } else {
            tossDetail = "N/A";
        }
        tvToss.setText("Toss: " + tossDetail);
    }

    private void populateScorecard(TextView name, TextView score, TextView overs, TextView rr,
                                   String teamName, int runs, int wickets, int balls) {
        name.setText(teamName);
        score.setText(String.format(Locale.getDefault(), "%d/%d", runs, wickets));

        int ov = balls / 6;
        int rem = balls % 6;

        if (balls > 0) {
            overs.setText(String.format(Locale.getDefault(), "%d.%d overs", ov, rem));
            double runRate = (double) runs * 6 / balls;
            rr.setText(String.format(Locale.getDefault(), "RR: %.2f", runRate));
        } else {
            overs.setText("0.0 overs");
            rr.setText("RR: 0.00");
        }
    }

    private void displayTopBatsman(BattingScore b) {
        tvTopBatsmanName.setText(b.playerName);
        tvTopBatsmanScore.setText(String.format(Locale.getDefault(), "%d (%d)", b.runsScored, b.ballsFaced));
        double sr = (b.ballsFaced > 0) ? (b.runsScored * 100.0 / b.ballsFaced) : 0.0;
        tvTopBatsmanSr.setText(String.format(Locale.getDefault(), "SR: %.1f", sr));
    }

    private void displayTopBowler(BowlingScore b) {
        tvTopBowlerName.setText(b.playerName);
        tvTopBowlerWickets.setText(String.format(Locale.getDefault(), "%d/%d", b.wicketsTaken, b.runsGiven));
        tvTopBowlerEconomy.setText(String.format(Locale.getDefault(), "ECO: %.2f", b.getEconomy()));
    }

    private void setupClickListeners() {
        btnNewMatch.setOnClickListener(v -> {
            Intent i = new Intent(this, NewMatchActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });

        // CRITICAL FIX: Ensures MainActivity is reloaded cleanly, passing back the result for Guest history update.
        btnBackToHome.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("IS_GUEST", isGuest);

            if (isGuest && displayMatchDetails != null) {
                // Pass the completed Match object back to MainActivity for temporary storage
                i.putExtra(MainActivity.EXTRA_GUEST_MATCH_RESULT, displayMatchDetails);

                // CRITICAL FIX: Get the detailed scores bundle from the current intent and pass it back
                Bundle detailedScoresBundle = getIntent().getBundleExtra(MainActivity.EXTRA_GUEST_DETAILED_SCORES);

                // If the bundle is null, it means we came directly from ScoringActivity where the maps
                // are passed individually. We must bundle them up now.
                if (detailedScoresBundle == null && getIntent().getSerializableExtra("I1_BATTING_SCORES_GUEST") != null) {
                    detailedScoresBundle = new Bundle();
                    detailedScoresBundle.putSerializable("I1_BATTING_SCORES_GUEST", getIntent().getSerializableExtra("I1_BATTING_SCORES_GUEST"));
                    detailedScoresBundle.putSerializable("I2_BATTING_SCORES_GUEST", getIntent().getSerializableExtra("I2_BATTING_SCORES_GUEST"));
                    detailedScoresBundle.putSerializable("I1_BOWLING_SCORES_GUEST", getIntent().getSerializableExtra("I1_BOWLING_SCORES_GUEST"));
                    detailedScoresBundle.putSerializable("I2_BOWLING_SCORES_GUEST", getIntent().getSerializableExtra("I2_BOWLING_SCORES_GUEST"));
                    detailedScoresBundle.putString("I1_TEAM_NAME", getIntent().getStringExtra("I1_TEAM_NAME"));
                    detailedScoresBundle.putString("I2_TEAM_NAME", getIntent().getStringExtra("I2_TEAM_NAME"));
                }

                if (detailedScoresBundle != null) {
                    i.putExtra(MainActivity.EXTRA_GUEST_DETAILED_SCORES, detailedScoresBundle);
                }
            }

            startActivity(i);
            finish();
        });
    }
}