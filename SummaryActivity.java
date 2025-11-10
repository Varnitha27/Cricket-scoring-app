package com.example.livescoreapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import com.example.livescoreapp.DatabaseHelper.BattingScore;
import com.example.livescoreapp.DatabaseHelper.BowlingScore;
import com.example.livescoreapp.DatabaseHelper.Match;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class SummaryActivity extends AppCompatActivity {

    private LinearLayout battingSummaryContainer, bowlingSummaryContainer;
    private TextView tvSummaryScore, tvSummaryOvers, tvSummaryRunRate, tvInningsTeamName;
    private TextView btnStartSecondInnings, btnEndMatch;
    private DatabaseHelper dbHelper;
    private long matchId;
    private boolean isGuest = false;

    private String battingTeam;
    private String bowlingTeam;
    private List<BattingScore> battingScores = new ArrayList<>();
    private List<BowlingScore> bowlingScores = new ArrayList<>();

    private final int BATTING_ROW_LAYOUT = R.layout.batsman_summary_row;
    private final int BOWLING_ROW_LAYOUT = R.layout.bowler_summary_row;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.innings_summary);

        dbHelper = new DatabaseHelper(this);

        matchId = getIntent().getLongExtra("MATCH_ID", -1);
        isGuest = getIntent().getBooleanExtra("IS_GUEST", false);

        if (matchId == -1 && !isGuest) {
            Toast.makeText(this, "Match not found", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize views
        battingSummaryContainer = findViewById(R.id.batting_summary_container);
        bowlingSummaryContainer = findViewById(R.id.bowling_summary_container);
        tvSummaryScore = findViewById(R.id.tv_summary_score);
        tvSummaryOvers = findViewById(R.id.tv_summary_overs);
        tvSummaryRunRate = findViewById(R.id.tv_summary_run_rate);
        tvInningsTeamName = findViewById(R.id.tv_innings_team_name);

        btnStartSecondInnings = findViewById(R.id.btn_start_second_innings);
        btnEndMatch = findViewById(R.id.btn_end_match);

        // Back button implementation
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        loadAndDisplayData();

        btnStartSecondInnings.setOnClickListener(v -> startSecondInnings());
        btnEndMatch.setOnClickListener(v -> endMatch());

        // Guest restriction
        if (isGuest) {
            btnEndMatch.setVisibility(View.GONE);
        }
    }

    private void loadAndDisplayData() {
        int totalRuns = 0;
        int totalBalls = 0;
        int dismissals = 0;
        String oversText = "";

        // Clear previous data
        battingScores.clear();
        bowlingScores.clear();


        if (isGuest) {
            // GUEST FLOW
            battingTeam = getIntent().getStringExtra("BATTING_TEAM_NAME");
            bowlingTeam = getIntent().getStringExtra("BOWLING_TEAM_NAME");
            oversText = getIntent().getStringExtra("OVERS_TEXT");

            HashMap<String, BattingScore> bsMap = (HashMap<String, BattingScore>) getIntent().getSerializableExtra("I1_BATTING_SCORES_GUEST");
            HashMap<String, BowlingScore> bwMap = (HashMap<String, BowlingScore>) getIntent().getSerializableExtra("I1_BOWLING_SCORES_GUEST");

            if (bsMap != null) battingScores.addAll(bsMap.values());
            if (bwMap != null) bowlingScores.addAll(bwMap.values());

        } else {
            // REGISTERED FLOW
            Match match = dbHelper.getMatchById(matchId);
            if (match == null) return;
            oversText = match.overs;

            String teamA = match.teamA.trim();
            String teamB = match.teamB.trim();

            // Determine I1 teams based on toss (reliable logic)
            String i1BattingTeam, i1BowlingTeam;
            if (match.tossWinner.equalsIgnoreCase(teamA) || match.tossWinner.equalsIgnoreCase("Team A")) {
                i1BattingTeam = match.tossDecision.equalsIgnoreCase("Bat") ? teamA : teamB;
            } else if (match.tossWinner.equalsIgnoreCase(teamB) || match.tossWinner.equalsIgnoreCase("Team B")) {
                i1BattingTeam = match.tossDecision.equalsIgnoreCase("Bat") ? teamB : teamA;
            } else {
                i1BattingTeam = teamA;
            }
            i1BowlingTeam = i1BattingTeam.equals(teamA) ? teamB : teamA;

            // Fetch scores based on the determined Innings 1 batting team
            battingScores = dbHelper.getBattingScores(matchId, i1BattingTeam);
            bowlingScores = dbHelper.getBowlingScores(matchId, i1BowlingTeam);

            // Confirm data integrity and assign local variables (including fallback check)
            if (battingScores != null && !battingScores.isEmpty()) {
                battingTeam = i1BattingTeam;
                bowlingTeam = i1BowlingTeam;
            } else {
                String alternateBattingTeam = i1BowlingTeam;
                String alternateBowlingTeam = i1BattingTeam;

                battingScores = dbHelper.getBattingScores(matchId, alternateBattingTeam);
                if (battingScores != null && !battingScores.isEmpty()) {
                    battingTeam = alternateBattingTeam;
                    bowlingTeam = alternateBowlingTeam;
                    bowlingScores = dbHelper.getBowlingScores(matchId, alternateBowlingTeam);
                } else {
                    Toast.makeText(this, "Error: No Innings 1 scores found in database for either team.", Toast.LENGTH_LONG).show();
                    return;
                }
            }
        }

        // --- Calculation ---
        for (DatabaseHelper.BattingScore bs : battingScores) {
            totalRuns += bs.runsScored;
            totalBalls += bs.ballsFaced;
            if (!bs.dismissalInfo.trim().equalsIgnoreCase("Not Out")) {
                dismissals++;
            }
        }

        int completeOvers = totalBalls / 6;
        int remainingBalls = totalBalls % 6;
        String oversFormatted = String.format(Locale.getDefault(), "%d.%d", completeOvers, remainingBalls);
        double runRate = totalBalls > 0 ? (double) totalRuns / totalBalls * 6 : 0;

        // --- Display ---
        tvInningsTeamName.setText(battingTeam);
        tvSummaryScore.setText(totalRuns + " / " + dismissals);
        tvSummaryOvers.setText(oversFormatted + " / " + oversText.split(" ")[0] + " overs");
        tvSummaryRunRate.setText(String.format(Locale.getDefault(), "RR: %.2f", runRate));

        displayBattingSummary(battingScores);
        displayBowlingSummary(bowlingScores);
    }

    private void displayBattingSummary(List<DatabaseHelper.BattingScore> battingScores) {
        battingSummaryContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (battingScores == null || battingScores.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No batting data available");
            tv.setPadding(16, 16, 16, 16);
            battingSummaryContainer.addView(tv);
            return;
        }

        for (DatabaseHelper.BattingScore bs : battingScores) {
            View row = inflater.inflate(BATTING_ROW_LAYOUT, battingSummaryContainer, false);

            // Clean up dismissal status (show blank if Not Out)
            String dismissalInfo = bs.dismissalInfo.trim();
            String dismissalDisplay = dismissalInfo.equalsIgnoreCase("Not Out") ? "" : dismissalInfo;

            // Set data (alignment is enforced by batsman_summary_row.xml weights)
            ((TextView) row.findViewById(R.id.tv_player_name)).setText(bs.playerName);
            ((TextView) row.findViewById(R.id.tv_runs)).setText(String.valueOf(bs.runsScored));
            ((TextView) row.findViewById(R.id.tv_balls)).setText(String.valueOf(bs.ballsFaced));
            ((TextView) row.findViewById(R.id.tv_fours)).setText(String.valueOf(bs.fours));
            ((TextView) row.findViewById(R.id.tv_sixes)).setText(String.valueOf(bs.sixes));
            ((TextView) row.findViewById(R.id.tv_dismissal)).setText(dismissalDisplay);

            // The code inside displayBattingSummary uses the correct container
            battingSummaryContainer.addView(row);
        }
    }

    private void displayBowlingSummary(List<DatabaseHelper.BowlingScore> bowlingScores) {
        bowlingSummaryContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (bowlingScores == null || bowlingScores.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No bowling data available");
            tv.setPadding(16, 16, 16, 16);
            bowlingSummaryContainer.addView(tv);
            return;
        }

        for (DatabaseHelper.BowlingScore bw : bowlingScores) {
            View row = inflater.inflate(BOWLING_ROW_LAYOUT, bowlingSummaryContainer, false);

            // Calculate overs display correctly (X.Y where Y < 6)
            int totalBalls = bw.ballsBowled;
            int completeOvers = totalBalls / 6;
            int remainingBalls = totalBalls % 6;
            String oversDisplay = String.format(Locale.getDefault(), "%d.%d", completeOvers, remainingBalls);

            // Set data (alignment is enforced by bowler_summary_row.xml weights)
            ((TextView) row.findViewById(R.id.tv_bowler_name)).setText(bw.playerName);
            ((TextView) row.findViewById(R.id.tv_overs)).setText(oversDisplay);
            ((TextView) row.findViewById(R.id.tv_runs_given)).setText(String.valueOf(bw.runsGiven));
            ((TextView) row.findViewById(R.id.tv_wickets_taken)).setText(String.valueOf(bw.wicketsTaken));

            // The code inside displayBowlingSummary must use the bowling container
            bowlingSummaryContainer.addView(row);
        }
    }

    private void startSecondInnings() {
        if (battingTeam == null || bowlingTeam == null) {
            Toast.makeText(this, "Error: Team data not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(SummaryActivity.this, SecondInningsOpeningActivity.class);
        intent.putExtra("MATCH_ID", matchId);
        intent.putExtra("IS_GUEST", isGuest);

        // Pass the correct teams for the second innings (swap roles)
        intent.putExtra("BATTING_TEAM_NAME", bowlingTeam);
        intent.putExtra("BOWLING_TEAM_NAME", battingTeam);

        if (isGuest) {
            // CRITICAL: Pass Innings 1 scores for calculation in I2 and final result
            intent.putExtra("I1_BATTING_SCORES_GUEST", getIntent().getSerializableExtra("I1_BATTING_SCORES_GUEST"));
            intent.putExtra("I1_BOWLING_SCORES_GUEST", getIntent().getSerializableExtra("I1_BOWLING_SCORES_GUEST"));

            // Pass match details
            intent.putExtra("MATCH_NAME", getIntent().getStringExtra("MATCH_NAME"));
            intent.putExtra("VENUE", getIntent().getStringExtra("VENUE"));
            intent.putExtra("DATE", getIntent().getStringExtra("DATE"));
            intent.putExtra("OVERS_TEXT", getIntent().getStringExtra("OVERS_TEXT"));
            // 🚨 ENSURE THESE ARE PASSED: TOSS WINNER AND TOSS DECISION 🚨
            intent.putExtra("TOSS_WINNER", getIntent().getStringExtra("TOSS_WINNER"));
            intent.putExtra("TOSS_DECISION", getIntent().getStringExtra("TOSS_DECISION"));
            // ENSURE YOU ALSO PASS TEAM A/B FULL NAMES IF USED
            intent.putExtra("TEAM_A_NAME", getIntent().getStringExtra("TEAM_A_NAME"));
            intent.putExtra("TEAM_B_NAME", getIntent().getStringExtra("TEAM_B_NAME"));
        }

        startActivity(intent);
        finish();
    }

    private void endMatch() {
        // Only executes for registered users
        if (!isGuest && matchId != -1) {
            dbHelper.endMatch(matchId);
            Toast.makeText(this, "Match Ended and Saved", Toast.LENGTH_SHORT).show();
            // Redirect to MainActivity or Match History (assuming MainActivity is your home screen)
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}