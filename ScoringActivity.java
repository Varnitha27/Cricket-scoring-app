package com.example.livescoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.livescoreapp.DatabaseHelper.Match;
import com.example.livescoreapp.DatabaseHelper.BattingScore;
import com.example.livescoreapp.DatabaseHelper.BowlingScore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.io.Serializable;

public class ScoringActivity extends AppCompatActivity implements NewBowlerDialogFragment.NewBowlerDialogListener {

    // --- UI Elements ---
    private TextView tvTeamName, tvScore, tvOvers, tvRunRate, tvLastBall;
    private TextView tvStrikerName, tvStrikerScore, tvStrikerStats, tvNonStrikerName, tvNonStrikerScore, tvNonStrikerStats;
    private TextView tvBowlerName, tvBowlerFigures;
    private LinearLayout thisOverContainer;
    private TextView tvToss;
    private AppCompatButton btnRun0, btnRun1, btnRun2, btnRun3, btnRun4, btnRun6;
    private AppCompatButton btnWide, btnNoBall, btnBye, btnLegBye, btnWicket;
    private LinearLayout dismissalTypeSection, nextBatsmanSection;
    private Spinner spinnerNextBatsman;
    private AppCompatButton btnConfirmWicket, btnCancelWicketSelection;
    private TextView tvWicketInfo;
    private AppCompatButton btnDismissalBowled, btnDismissalCaught, btnDismissalLbw, btnDismissalStumped,
            btnDismissalRunOut, btnDismissalHitWicket, btnDismissalHandledBall, btnDismissalCancel;
    private AppCompatButton btnUndo, btnEndInnings;

    // --- Database Helper ---
    private DatabaseHelper dbHelper;

    // --- Undo History ---
    private List<BallEvent> historyStack = new ArrayList<>();

    // --- Scoring Logic Variables ---
    private int totalScore = 0;
    private int wicketsDown = 0;
    private int legalBallsInOver = 0;
    private List<String> currentOverBalls = new ArrayList<>();
    private int totalBallsBowledInInnings = 0;

    // --- Match & Player Data ---
    private long matchId;
    private boolean isGuest = false;
    private String matchVenue, matchDate, matchName;
    private String battingTeamName, bowlingTeamName;
    private String currentStrikerName, currentNonStrikerName, currentBowlerName;
    private List<String> battingPlayerList;
    private List<String> bowlingPlayerList;

    // --- ADDED: Store original team names for guest mode ---
    private String teamAName_Full;
    private String teamBName_Full;
    private String tossWinner;
    private String tossDecision;

    private HashMap<String, BattingScore> battingTeamScores;
    private HashMap<String, BowlingScore> bowlingTeamScores;

    // --- GUEST FLOW STORAGE (Innings 1 data) ---
    private HashMap<String, BattingScore> innings1BattingScoresGuest;
    private HashMap<String, BowlingScore> innings1BowlingScoresGuest;

    private String dismissalType = "";
    private int maxOvers = 20;
    private boolean isSecondInnings = false;
    private int initialBattingPlayersCount = 0;

    // =================================================================
    // NEW CLASS: BALL EVENT FOR UNDO
    // =================================================================
    private class BallEvent {
        String actionCode; // e.g., "1", "Wd", "W", "Nb+1"
        int totalScoreBefore;
        int wicketsDownBefore;
        int legalBallsInOverBefore;
        int totalBallsBowledInInningsBefore;

        List<String> currentOverBallsBefore;

        String strikerName;
        String nonStrikerName;
        String bowlerName;

        boolean isLegalBall;
        String outBatsmanName; // Null unless it was a wicket

        public BallEvent(String actionCode, int totalScore, int wicketsDown, int legalBalls, int totalBallsInInnings, List<String> overHistory,
                         String striker, String nonStriker, String bowler, boolean isLegalBall, String outBatsman) {
            this.actionCode = actionCode;
            this.totalScoreBefore = totalScore;
            this.wicketsDownBefore = wicketsDown;
            this.legalBallsInOverBefore = legalBalls;
            this.totalBallsBowledInInningsBefore = totalBallsInInnings;
            this.currentOverBallsBefore = new ArrayList<>(overHistory);
            this.strikerName = striker;
            this.nonStrikerName = nonStriker;
            this.bowlerName = bowler;
            this.isLegalBall = isLegalBall;
            this.outBatsmanName = outBatsman;
        }
    }
    // =================================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_livescoring);

        dbHelper = new DatabaseHelper(this);

        if (!getIntentData()) {
            Toast.makeText(this, "Error: Match data not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        maxOvers = getIntent().getIntExtra("OVERS_SELECTED", 20);
        isSecondInnings = getIntent().getBooleanExtra("IS_SECOND_INNINGS", false);

        if (isGuest && isSecondInnings) {
            loadInningsOneGuestData();
        }

        initializeScoreTrackers();
        initViews();
        setupClickListeners();
        updateUi();
    }


    private void loadInningsOneGuestData() {
        Intent intent = getIntent();
        innings1BattingScoresGuest = (HashMap<String, BattingScore>) intent.getSerializableExtra("I1_BATTING_SCORES_GUEST");
        innings1BowlingScoresGuest = (HashMap<String, BowlingScore>) intent.getSerializableExtra("I1_BOWLING_SCORES_GUEST");

        if (innings1BattingScoresGuest == null || innings1BowlingScoresGuest == null) {
            Toast.makeText(this, "Error loading Innings 1 guest data. Scores reset.", Toast.LENGTH_LONG).show();
            innings1BattingScoresGuest = new HashMap<>();
            innings1BowlingScoresGuest = new HashMap<>();
        }
    }


    private void initViews() {
        tvTeamName = findViewById(R.id.tv_team_name);
        tvScore = findViewById(R.id.tv_score);
        tvOvers = findViewById(R.id.tv_overs);
        tvRunRate = findViewById(R.id.tv_run_rate);
        tvLastBall = findViewById(R.id.tv_last_ball);
        tvToss = findViewById(R.id.tv_toss);

        tvStrikerName = findViewById(R.id.tv_striker_name);
        tvStrikerScore = findViewById(R.id.tv_striker_score);
        tvStrikerStats = findViewById(R.id.tv_striker_stats);
        tvNonStrikerName = findViewById(R.id.tv_non_striker_name);
        tvNonStrikerScore = findViewById(R.id.tv_non_striker_score);
        tvNonStrikerStats = findViewById(R.id.tv_non_striker_stats);

        tvBowlerName = findViewById(R.id.tv_bowler_name);
        tvBowlerFigures = findViewById(R.id.tv_bowler_figures);
        thisOverContainer = findViewById(R.id.this_over_container);

        btnRun0 = findViewById(R.id.btn_run_0);
        btnRun1 = findViewById(R.id.btn_run_1);
        btnRun2 = findViewById(R.id.btn_run_2);
        btnRun3 = findViewById(R.id.btn_run_3);
        btnRun4 = findViewById(R.id.btn_run_4);
        btnRun6 = findViewById(R.id.btn_run_6);
        btnWide = findViewById(R.id.btn_wide);
        btnNoBall = findViewById(R.id.btn_noball);
        btnBye = findViewById(R.id.btn_bye);
        btnLegBye = findViewById(R.id.btn_legbye);
        btnWicket = findViewById(R.id.btn_take_wicket);

        dismissalTypeSection = findViewById(R.id.dismissal_type_section);
        nextBatsmanSection = findViewById(R.id.next_batsman_section);
        spinnerNextBatsman = findViewById(R.id.spinner_next_batsman);
        btnConfirmWicket = findViewById(R.id.btn_confirm_wicket);
        btnCancelWicketSelection = findViewById(R.id.btn_cancel_wicket);
        tvWicketInfo = findViewById(R.id.tv_wicket_info);

        btnDismissalBowled = findViewById(R.id.btn_dismissal_bowled);
        btnDismissalCaught = findViewById(R.id.btn_dismissal_caught);
        btnDismissalLbw = findViewById(R.id.btn_dismissal_lbw);
        btnDismissalStumped = findViewById(R.id.btn_dismissal_stumped);
        btnDismissalRunOut = findViewById(R.id.btn_dismissal_runout);
        btnDismissalHitWicket = findViewById(R.id.btn_dismissal_hitwicket);
        btnDismissalHandledBall = findViewById(R.id.btn_dismissal_handledball);
        btnDismissalCancel = findViewById(R.id.btn_dismissal_cancel);

        btnUndo = findViewById(R.id.btn_undo_last_ball);
        btnEndInnings = findViewById(R.id.btn_end_innings);
    }

    private void setupClickListeners() {
        View.OnClickListener scoringListener = v -> {
            int id = v.getId();
            if (id == R.id.btn_run_0) processRun(0);
            else if (id == R.id.btn_run_1) processRun(1);
            else if (id == R.id.btn_run_2) processRun(2);
            else if (id == R.id.btn_run_3) processRun(3);
            else if (id == R.id.btn_run_4) processRun(4);
            else if (id == R.id.btn_run_6) processRun(6);
            else if (id == R.id.btn_wide) processExtra("Wd", 1);
            else if (id == R.id.btn_noball) processExtra("Nb", 1);
            else if (id == R.id.btn_bye) processExtra("B", 1);
            else if (id == R.id.btn_legbye) processExtra("Lb", 1);
            else if (id == R.id.btn_take_wicket) dismissalTypeSection.setVisibility(View.VISIBLE);
        };

        btnRun0.setOnClickListener(scoringListener);
        btnRun1.setOnClickListener(scoringListener);
        btnRun2.setOnClickListener(scoringListener);
        btnRun3.setOnClickListener(scoringListener);
        btnRun4.setOnClickListener(scoringListener);
        btnRun6.setOnClickListener(scoringListener);
        btnWide.setOnClickListener(scoringListener);
        btnNoBall.setOnClickListener(scoringListener);
        btnBye.setOnClickListener(scoringListener);
        btnLegBye.setOnClickListener(scoringListener);
        btnWicket.setOnClickListener(scoringListener);

        View.OnClickListener dismissalListener = v -> {
            int id = v.getId();
            if (id == R.id.btn_dismissal_bowled) handleDismissalSelection("Bowled");
            else if (id == R.id.btn_dismissal_caught) handleDismissalSelection("Caught");
            else if (id == R.id.btn_dismissal_lbw) handleDismissalSelection("LBW");
            else if (id == R.id.btn_dismissal_stumped) handleDismissalSelection("Stumped");
            else if (id == R.id.btn_dismissal_runout) handleDismissalSelection("Run Out");
            else if (id == R.id.btn_dismissal_hitwicket) handleDismissalSelection("Hit Wicket");
            else if (id == R.id.btn_dismissal_handledball) handleDismissalSelection("Handled Ball");
            else if (id == R.id.btn_dismissal_cancel) dismissalTypeSection.setVisibility(View.GONE);
        };

        btnDismissalBowled.setOnClickListener(dismissalListener);
        btnDismissalCaught.setOnClickListener(dismissalListener);
        btnDismissalLbw.setOnClickListener(dismissalListener);
        btnDismissalStumped.setOnClickListener(dismissalListener);
        btnDismissalRunOut.setOnClickListener(dismissalListener);
        btnDismissalHitWicket.setOnClickListener(dismissalListener);
        btnDismissalHandledBall.setOnClickListener(dismissalListener);
        btnDismissalCancel.setOnClickListener(dismissalListener);

        btnConfirmWicket.setOnClickListener(v -> confirmWicket());
        btnCancelWicketSelection.setOnClickListener(v -> {
            // This logic is flawed, it doesn't revert score. Should only be used *before* confirm.
            // A better cancel would be to just hide the sections.
            // For now, let's assume it's just hiding.
            dismissalTypeSection.setVisibility(View.GONE);
            nextBatsmanSection.setVisibility(View.GONE);
            // Revert the premature wicket count if needed (though it should happen in handleDismissal)
            // This button is complex, let's stick to the undo button for reversal.
        });

        btnEndInnings.setOnClickListener(v -> {
            if (isSecondInnings) endSecondInnings();
            else endInnings();
        });

        btnUndo.setOnClickListener(v -> undoLastBall());
    }

    private void processRun(int runs) {
        if (currentBowlerName == null || currentStrikerName == null) {
            Toast.makeText(this, "Error: No bowler or striker selected.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. CAPTURE STATE
        historyStack.add(new BallEvent(
                String.valueOf(runs),
                totalScore, wicketsDown, legalBallsInOver, totalBallsBowledInInnings, currentOverBalls,
                currentStrikerName, currentNonStrikerName, currentBowlerName, true, null
        ));

        // 2. APPLY CHANGES
        totalScore += runs;

        BowlingScore bowler = Objects.requireNonNull(bowlingTeamScores.get(currentBowlerName));
        BattingScore striker = Objects.requireNonNull(battingTeamScores.get(currentStrikerName));

        striker.runsScored += runs;
        striker.ballsFaced++;
        if (runs == 4) striker.fours++;
        if (runs == 6) striker.sixes++;

        bowler.runsGiven += runs;

        handleBallCount(true); // isLegalBall = true

        if (runs % 2 != 0 && legalBallsInOver != 6) { // Don't swap on last ball
            swapStrike();
        }

        currentOverBalls.add(String.valueOf(runs));
        tvLastBall.setText("Last: " + runs);
        updateUi();
        checkTarget(); // Check if target is chased
    }

    private void processExtra(String type, int runsOnExtra) {
        if (currentBowlerName == null) {
            Toast.makeText(this, "Error: No bowler selected.", Toast.LENGTH_SHORT).show();
            return;
        }

        String actionCode = runsOnExtra + type.toLowerCase();
        boolean isLegalBall = type.equals("B") || type.equals("Lb");

        // 1. CAPTURE STATE
        historyStack.add(new BallEvent(
                actionCode,
                totalScore, wicketsDown, legalBallsInOver, totalBallsBowledInInnings, currentOverBalls,
                currentStrikerName, currentNonStrikerName, currentBowlerName, isLegalBall, null
        ));

        // 2. APPLY CHANGES
        BowlingScore bowler = Objects.requireNonNull(bowlingTeamScores.get(currentBowlerName));

        if ("Wd".equals(type) || "Nb".equals(type)) {
            totalScore += runsOnExtra;
            bowler.runsGiven += runsOnExtra;
            currentOverBalls.add(runsOnExtra + type.toLowerCase());
            tvLastBall.setText("Last: " + runsOnExtra + type);
            // Not a legal ball, so don't call handleBallCount(true)
        } else if ("B".equals(type) || "Lb".equals(type)) {
            totalScore += runsOnExtra;
            handleBallCount(true); // This is a legal ball
            currentOverBalls.add(runsOnExtra + type.toLowerCase());
            tvLastBall.setText("Last: " + runsOnExtra + " " + type);
            if (runsOnExtra % 2 != 0 && legalBallsInOver != 6) {
                swapStrike();
            }
        }

        updateUi();
        checkTarget(); // Check if target is chased
    }

    private void handleDismissalSelection(String type) {
        if (currentBowlerName == null || currentStrikerName == null) {
            Toast.makeText(this, "Error: No bowler or striker.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. CAPTURE STATE
        historyStack.add(new BallEvent(
                "W", // Simple action code for Wicket
                totalScore, wicketsDown, legalBallsInOver, totalBallsBowledInInnings, currentOverBalls,
                currentStrikerName, currentNonStrikerName, currentBowlerName, true, currentStrikerName // Store who got out
        ));

        // 2. APPLY CHANGES
        this.dismissalType = type; // Store dismissal type for the wicket
        dismissalTypeSection.setVisibility(View.GONE);

        wicketsDown++;
        currentOverBalls.add("W");
        tvLastBall.setText("Last: WICKET!");

        BattingScore outBatsman = Objects.requireNonNull(battingTeamScores.get(currentStrikerName));
        outBatsman.dismissalInfo = dismissalType;
        outBatsman.ballsFaced++; // Wicket counts as a ball faced

        battingPlayerList.remove(currentStrikerName); // Remove from available list

        BowlingScore bowler = Objects.requireNonNull(bowlingTeamScores.get(currentBowlerName));
        if (!type.equals("Run Out") && !type.equals("Handled Ball")) {
            bowler.wicketsTaken++;
        }

        handleBallCount(true); // Wicket is a legal ball

        if (wicketsDown >= (initialBattingPlayersCount - 1)) {
            // All out
            if (isSecondInnings) endSecondInnings();
            else endInnings();
            return;
        } else {
            tvWicketInfo.setText(String.format("%s is out (%s)", currentStrikerName, dismissalType));
            populateNextBatsmanSpinner();
            nextBatsmanSection.setVisibility(View.VISIBLE);
        }
    }

    private void undoLastBall() {
        if (historyStack.isEmpty()) {
            Toast.makeText(this, "No actions to undo.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Get the last event and remove it from the stack
        BallEvent lastEvent = historyStack.remove(historyStack.size() - 1);
        String action = lastEvent.actionCode;

        // 2. Restore global match state from BEFORE the event
        totalScore = lastEvent.totalScoreBefore;
        wicketsDown = lastEvent.wicketsDownBefore;
        legalBallsInOver = lastEvent.legalBallsInOverBefore;
        totalBallsBowledInInnings = lastEvent.totalBallsBowledInInningsBefore;
        currentStrikerName = lastEvent.strikerName;
        currentNonStrikerName = lastEvent.nonStrikerName;
        currentBowlerName = lastEvent.bowlerName;
        currentOverBalls = new ArrayList<>(lastEvent.currentOverBallsBefore); // Restore over list

        // Update last ball text
        tvLastBall.setText("Last: " + (currentOverBalls.isEmpty() ? "-" : currentOverBalls.get(currentOverBalls.size() - 1)));

        // 3. Reverse the specific changes of the event
        BattingScore striker = battingTeamScores.get(lastEvent.strikerName);
        BowlingScore bowler = bowlingTeamScores.get(lastEvent.bowlerName);

        if (lastEvent.outBatsmanName != null) {
            // ----- It was a WICKET -----
            String outName = lastEvent.outBatsmanName;
            BattingScore outBatsman = battingTeamScores.get(outName);

            if (outBatsman != null) {
                outBatsman.dismissalInfo = "Not Out";
                outBatsman.ballsFaced--; // Revert the ball faced for the wicket
                if (!battingPlayerList.contains(outName)) {
                    battingPlayerList.add(outName);
                }
            }

            if (bowler != null) {
                // Revert bowler's stats for the legal ball
                if(lastEvent.isLegalBall) bowler.ballsBowled--;

                // Revert wicket if bowler was credited
                String outDismissalType = outBatsman != null ? outBatsman.dismissalInfo : "";
                if (!outDismissalType.equals("Run Out") && !outDismissalType.equals("Handled Ball")) {
                    if (bowler.wicketsTaken > 0) bowler.wicketsTaken--;
                }
            }
            // Hide wicket UI
            dismissalTypeSection.setVisibility(View.GONE);
            nextBatsmanSection.setVisibility(View.GONE);

        } else if (action.matches("[0-6]")) {
            // ----- It was RUNS -----
            int runs = Integer.parseInt(action);
            if (striker != null) {
                striker.runsScored -= runs;
                striker.ballsFaced--;
                if (runs == 4) striker.fours--;
                if (runs == 6) striker.sixes--;
            }
            if (bowler != null) {
                bowler.runsGiven -= runs;
                if(lastEvent.isLegalBall) bowler.ballsBowled--; // Should always be true here
            }
        } else if (action.toLowerCase().endsWith("wd") || action.toLowerCase().endsWith("nb")) {
            // ----- It was a Wide or No Ball -----
            int extraRuns = Integer.parseInt(action.substring(0, 1)); // Get the '1' from '1wd'
            if (bowler != null) {
                bowler.runsGiven -= extraRuns;
                // No ball count reversal (wasn't incremented)
            }
        } else if (action.toLowerCase().endsWith("b") || action.toLowerCase().endsWith("lb")) {
            // ----- It was Byes or Leg Byes -----
            // No batting stats change
            if (bowler != null) {
                if(lastEvent.isLegalBall) bowler.ballsBowled--; // Revert legal ball
                // Runs are not credited to bowler, so no change to runsGiven
            }
        }

        Toast.makeText(this, "Undo successful: " + action + " reversed.", Toast.LENGTH_SHORT).show();
        updateUi();
    }


    private void confirmWicket() {
        if (spinnerNextBatsman.getSelectedItem() == null) {
            if(battingPlayerList.isEmpty()) { // Check if all out
                Toast.makeText(this, "All players are out!", Toast.LENGTH_SHORT).show();
                if (isSecondInnings) endSecondInnings();
                else endInnings();
            } else {
                Toast.makeText(this, "Please select a batsman.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        currentStrikerName = spinnerNextBatsman.getSelectedItem().toString();
        nextBatsmanSection.setVisibility(View.GONE);
        updateUi();
    }

    private void handleBallCount(boolean isLegalBall) {
        if (isLegalBall) {
            if (currentBowlerName != null) {
                BowlingScore bowler = bowlingTeamScores.get(currentBowlerName);
                if (bowler != null) {
                    bowler.ballsBowled++;
                }
            }
            legalBallsInOver++;
            totalBallsBowledInInnings++;
        }

        int oversBowled = totalBallsBowledInInnings / 6;

        if (oversBowled >= maxOvers) {
            Toast.makeText(this, "Innings complete!", Toast.LENGTH_SHORT).show();
            if (isSecondInnings) endSecondInnings();
            else endInnings();
            return;
        }

        if (legalBallsInOver == 6) {
            swapStrike();
            currentOverBalls.clear();
            legalBallsInOver = 0;
            showNewBowlerDialog(oversBowled + 1);
        }
    }

    private void checkTarget() {
        if (!isSecondInnings) return; // Only check in second innings

        int i1Runs = 0;
        if (isGuest) {
            if (innings1BattingScoresGuest != null && !innings1BattingScoresGuest.isEmpty()) {
                i1Runs = innings1BattingScoresGuest.values().stream().mapToInt(b -> b.runsScored).sum();
            }
        } else {
            Match match = dbHelper.getMatchById(matchId);
            if (match == null) return;
            String i1BattingTeam = match.teamA.equals(battingTeamName) ? match.teamB : match.teamA;
            i1Runs = dbHelper.getTeamTotalRuns(matchId, i1BattingTeam);
        }

        if (i1Runs > 0 && totalScore > i1Runs) { // Only end if I1 score is valid
            Toast.makeText(this, "Target Chased!", Toast.LENGTH_LONG).show();
            endSecondInnings();
        }
    }


    private void showNewBowlerDialog(int nextOverNumber) {
        String previousBowler = currentBowlerName;
        ArrayList<String> bowlingPlayersArray = new ArrayList<>(bowlingPlayerList);

        NewBowlerDialogFragment dialog = NewBowlerDialogFragment.newInstance(
                bowlingPlayersArray,
                previousBowler,
                nextOverNumber
        );
        dialog.show(getSupportFragmentManager(), "NewBowlerDialog");
    }

    private void swapStrike() {
        String temp = currentStrikerName;
        currentStrikerName = currentNonStrikerName;
        currentNonStrikerName = temp;
    }

    private void updateUi() {
        tvTeamName.setText(battingTeamName);
        tvScore.setText(String.format(Locale.getDefault(), "%d/%d", totalScore, wicketsDown));

        int overs = totalBallsBowledInInnings / 6;
        int ballsInCurrentOver = totalBallsBowledInInnings % 6;
        tvOvers.setText(String.format(Locale.getDefault(), "%d.%d / %d overs", overs, ballsInCurrentOver, maxOvers));

        double rr = totalBallsBowledInInnings > 0 ? (double) totalScore / totalBallsBowledInInnings * 6 : 0.0;
        tvRunRate.setText(String.format(Locale.getDefault(), "Run Rate: %.2f", rr));

        if (currentStrikerName != null) {
            BattingScore striker = battingTeamScores.get(currentStrikerName);
            if (striker != null) {
                tvStrikerName.setText(String.format("%s *", currentStrikerName));
                tvStrikerScore.setText(String.format(Locale.getDefault(), "%d (%d)", striker.runsScored, striker.ballsFaced));
                tvStrikerStats.setText(String.format(Locale.getDefault(), "4s: %d 6s: %d", striker.fours, striker.sixes));
            } else {
                tvStrikerName.setText(currentStrikerName + " *");
                tvStrikerScore.setText("0 (0)");
                tvStrikerStats.setText("4s: 0 6s: 0");
            }
        }

        if (currentNonStrikerName != null) {
            BattingScore nonStriker = battingTeamScores.get(currentNonStrikerName);
            if (nonStriker != null) {
                tvNonStrikerName.setText(currentNonStrikerName);
                tvNonStrikerScore.setText(String.format(Locale.getDefault(), "%d (%d)", nonStriker.runsScored, nonStriker.ballsFaced));
                tvNonStrikerStats.setText(String.format(Locale.getDefault(), "4s: %d 6s: %d", nonStriker.fours, nonStriker.sixes));
            } else {
                tvNonStrikerName.setText(currentNonStrikerName);
                tvNonStrikerScore.setText("0 (0)");
                tvNonStrikerStats.setText("4s: 0 6s: 0");
            }
        }

        if (currentBowlerName != null) {
            BowlingScore bowler = bowlingTeamScores.get(currentBowlerName);
            if (bowler != null) {
                int bowlerBalls = bowler.ballsBowled;
                int bowlerOvers = bowlerBalls / 6;
                int bowlerBallsInOver = bowlerBalls % 6;
                tvBowlerName.setText(currentBowlerName);
                tvBowlerFigures.setText(String.format(Locale.getDefault(), "%d.%d - %d - %d", bowlerOvers, bowlerBallsInOver, bowler.runsGiven, bowler.wicketsTaken));
            } else {
                tvBowlerName.setText(currentBowlerName);
                tvBowlerFigures.setText("0.0 - 0 - 0");
            }
        }

        if (tossWinner != null && tossDecision != null && tvToss != null) {
            String tossMessage = String.format(Locale.getDefault(),
                    "%s won the toss and elected to %s.", tossWinner, tossDecision.toLowerCase());
            tvToss.setText(tossMessage);
        }

        thisOverContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String ball : currentOverBalls) {
            TextView ballView = (TextView) inflater.inflate(R.layout.ball_view, thisOverContainer, false);
            ballView.setText(ball);

            int backgroundRes;
            if ("W".equals(ball)) {
                backgroundRes = R.drawable.ballwicket;
            } else if (ball.equals("4")) {
                backgroundRes = R.drawable.ball4;
            } else if (ball.equals("6")) {
                backgroundRes = R.drawable.ball6;
            } else if (ball.toLowerCase().contains("nb")) {
                backgroundRes = R.drawable.ballnoball;
            } else if (ball.toLowerCase().contains("wd")) {
                backgroundRes = R.drawable.ballnoball;
            } else if (ball.toLowerCase().contains("lb")) {
                backgroundRes = R.drawable.ballleg;
            } else if (ball.toLowerCase().contains("b")) {
                backgroundRes = R.drawable.ballbye;
            } else if (ball.matches("[0-3]")) {
                backgroundRes = R.drawable.ballrun;
            } else {
                backgroundRes = R.drawable.ballrun;
            }

            try {
                ballView.setBackground(ContextCompat.getDrawable(this, backgroundRes));
            } catch (Exception e) {
                ballView.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            }

            thisOverContainer.addView(ballView);
        }
    }

    private void populateNextBatsmanSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, battingPlayerList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNextBatsman.setAdapter(adapter);
    }

    private void endInnings() {
        if (isGuest) {
            goToSummaryActivityGuest();
            return;
        }

        Match existingMatch = dbHelper.getMatchById(matchId);
        if (existingMatch == null) {
            Toast.makeText(this, "Error: Could not find match in DB.", Toast.LENGTH_SHORT).show();
            return;
        }

        Match matchData = new Match(
                matchId, existingMatch.matchName, existingMatch.teamA, existingMatch.teamB,
                existingMatch.venue, existingMatch.matchDate, "In Progress",
                existingMatch.overs, tossWinner, tossDecision, "In Progress"
        );

        List<BattingScore> finalBattingScores = new ArrayList<>(battingTeamScores.values());
        List<BowlingScore> finalBowlingScores = new ArrayList<>(bowlingTeamScores.values());

        boolean success = dbHelper.saveMatch(matchData, finalBattingScores, finalBowlingScores);

        if (success) {
            goToSummaryActivity();
        } else {
            Toast.makeText(this, "Error saving innings data.", Toast.LENGTH_SHORT).show();
        }
    }

    private void endSecondInnings() {
        if (isGuest) {
            goToResultActivityGuest();
            return;
        }

        Match existingMatch = dbHelper.getMatchById(matchId);
        if (existingMatch == null) {
            Toast.makeText(this, "Error: Could not find match in DB.", Toast.LENGTH_SHORT).show();
            return;
        }

        String firstBattingTeamName = existingMatch.teamA.equals(battingTeamName) ? existingMatch.teamB : existingMatch.teamA;
        String firstBowlingTeamName = battingTeamName; // I2 batting team == I1 bowling team

        List<BattingScore> innings1BattingScores = dbHelper.getBattingScores(matchId, firstBattingTeamName);
        List<BowlingScore> innings1BowlingScores = dbHelper.getBowlingScores(matchId, firstBowlingTeamName);

        List<BattingScore> finalBattingScores = new ArrayList<>(innings1BattingScores);
        finalBattingScores.addAll(battingTeamScores.values());

        List<BowlingScore> finalBowlingScores = new ArrayList<>(innings1BowlingScores);
        finalBowlingScores.addAll(bowlingTeamScores.values());

        // Save scores first so getFinalResultString can calculate based on *all* data
        boolean successSave = dbHelper.saveMatch(existingMatch, finalBattingScores, finalBowlingScores);
        if (!successSave) {
            Toast.makeText(this, "Error saving final scores.", Toast.LENGTH_SHORT).show();
        }

        String finalResultText = dbHelper.getFinalResultString(matchId);

        DatabaseHelper.Match matchData = new DatabaseHelper.Match(
                matchId, existingMatch.matchName, existingMatch.teamA, existingMatch.teamB,
                existingMatch.venue, existingMatch.matchDate, finalResultText,
                existingMatch.overs, tossWinner, tossDecision, "Completed"
        );

        boolean successUpdate = dbHelper.saveMatch(matchData, finalBattingScores, finalBowlingScores);

        if (successUpdate) {
            Intent intent = new Intent(ScoringActivity.this, ResultActivity.class);
            intent.putExtra("MATCH_ID", matchId);
            intent.putExtra("IS_GUEST", false);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error updating match data.", Toast.LENGTH_SHORT).show();
        }
    }


    private void goToSummaryActivity() {
        Intent intent = new Intent(ScoringActivity.this, SummaryActivity.class);
        intent.putExtra("MATCH_ID", matchId);
        intent.putExtra("IS_GUEST", false);
        startActivity(intent);
        finish();
    }

    private void goToSummaryActivityGuest() {
        Intent intent = new Intent(ScoringActivity.this, SummaryActivity.class);
        intent.putExtra("MATCH_ID", -1L);
        intent.putExtra("IS_GUEST", true);
        intent.putExtra("MATCH_NAME", matchName);
        intent.putExtra("VENUE", matchVenue);
        intent.putExtra("DATE", matchDate);
        intent.putExtra("OVERS_TEXT", maxOvers + " overs");
        intent.putExtra("BATTING_TEAM_NAME", battingTeamName);
        intent.putExtra("BOWLING_TEAM_NAME", bowlingTeamName);

        intent.putExtra("TEAM_A_NAME", teamAName_Full);
        intent.putExtra("TEAM_B_NAME", teamBName_Full);
        intent.putExtra("TOSS_WINNER", tossWinner);
        intent.putExtra("TOSS_DECISION", tossDecision);

        intent.putExtra("I1_BATTING_SCORES_GUEST", battingTeamScores);
        intent.putExtra("I1_BOWLING_SCORES_GUEST", bowlingTeamScores);

        startActivity(intent);
        finish();
    }

    // INSIDE ScoringActivity.java

    private void goToResultActivityGuest() {
        // Use the reliable team names passed from the start
        String teamA = teamAName_Full;
        String teamB = teamBName_Full;

        if (innings1BattingScoresGuest == null || innings1BattingScoresGuest.isEmpty() || battingTeamScores.isEmpty()) {
            Toast.makeText(this, "Error: Missing Innings 1 or Innings 2 data for result.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Determine the names associated with the fetched scores (CRITICAL FOR RESULT ACTIVITY MAPPING)
        // We assume the teamName field in BattingScore is populated correctly during scoring.
        String firstBattingTeamName = innings1BattingScoresGuest.values().iterator().next().teamName;
        String secondBattingTeamName = battingTeamName;

        int i1Runs = innings1BattingScoresGuest.values().stream().mapToInt(b -> b.runsScored).sum();
        int i2Runs = battingTeamScores.values().stream().mapToInt(b -> b.runsScored).sum();

        // Wickets and wickets in hand calculation (already looks correct from prior steps)
        int totalPlayers = initialBattingPlayersCount;
        int i2Wkts = wicketsDown;
        int wicketsInHand = (totalPlayers - 1) - i2Wkts;
        if (wicketsInHand < 0) wicketsInHand = 0;

        String winner, margin;
        if (i1Runs > i2Runs) {
            winner = firstBattingTeamName;
            margin = "won by " + (i1Runs - i2Runs) + " runs";
        } else if (i2Runs > i1Runs) {
            winner = secondBattingTeamName;
            margin = "won by " + wicketsInHand + " wickets";
        } else {
            winner = "Match Tied";
            margin = "";
        }
        String finalResultText = winner + (margin.isEmpty() ? "" : " " + margin);

        // Create the Match object containing the final result string
        Match completedMatch = new Match(
                -1L,
                matchName,
                teamA,
                teamB,
                matchVenue,
                matchDate,
                finalResultText,
                maxOvers + " overs",
                tossWinner, tossDecision,
                "Completed"
        );

        Intent intent = new Intent(ScoringActivity.this, ResultActivity.class);
        intent.putExtra("MATCH_ID", -1L);
        intent.putExtra("IS_GUEST", true);

        // CRITICAL: Pass the completed Match object containing the result string
        intent.putExtra(MainActivity.EXTRA_GUEST_MATCH_RESULT, completedMatch);

        // CRITICAL: Pass ALL raw score HashMaps for ResultActivity to build scorecards/stats
        intent.putExtra("I1_BATTING_SCORES_GUEST", (Serializable) innings1BattingScoresGuest);
        intent.putExtra("I1_BOWLING_SCORES_GUEST", (Serializable) innings1BowlingScoresGuest);
        intent.putExtra("I2_BATTING_SCORES_GUEST", (Serializable) battingTeamScores);
        intent.putExtra("I2_BOWLING_SCORES_GUEST", (Serializable) bowlingTeamScores);

        // CRITICAL: Pass the innings names for ResultActivity to map I1/I2 data to Team A/Team B scorecards
        intent.putExtra("I1_TEAM_NAME", firstBattingTeamName);
        intent.putExtra("I2_TEAM_NAME", secondBattingTeamName);

        // Pass redundant data (just to be safe)
        intent.putExtra("TEAM_A", teamA);
        intent.putExtra("TEAM_B", teamB);
        intent.putExtra("MATCH_NAME", matchName);
        intent.putExtra("VENUE", matchVenue);
        intent.putExtra("DATE", matchDate);
        intent.putExtra("OVERS_TEXT", maxOvers + " overs");

        startActivity(intent);
        finish();
    }


    private boolean getIntentData() {
        Intent intent = getIntent();
        if (intent == null) return false;

        matchId = intent.getLongExtra("MATCH_ID", -1);
        isGuest = intent.getBooleanExtra("IS_GUEST", false);

        matchName = intent.getStringExtra("MATCH_NAME");
        matchVenue = intent.getStringExtra("VENUE");
        matchDate = intent.getStringExtra("DATE");
        battingTeamName = intent.getStringExtra("BATTING_TEAM_NAME");
        bowlingTeamName = intent.getStringExtra("BOWLING_TEAM_NAME");

        // --- ADDED NULL CHECKS ---
        String tossWinnerExtra = intent.getStringExtra("TOSS_WINNER");
        String tossDecisionExtra = intent.getStringExtra("TOSS_DECISION");

        tossWinner = (tossWinnerExtra != null) ? tossWinnerExtra.trim() : "";
        tossDecision = (tossDecisionExtra != null) ? tossDecisionExtra.trim() : "";
        // --- END NULL CHECKS ---

        teamAName_Full = intent.getStringExtra("TEAM_A_NAME");
        teamBName_Full = intent.getStringExtra("TEAM_B_NAME");

        if (matchName == null || battingTeamName == null || bowlingTeamName == null) return false;

        if (isGuest && (teamAName_Full == null || teamBName_Full == null)) {
            //
            // ----- ##### THE FIX IS HERE ##### -----
            // We now compare to "Bat First" instead of "Bat"
            //
            if (battingTeamName.equals(tossWinner) && tossDecision.equalsIgnoreCase("Bat First")) {
                teamAName_Full = battingTeamName;
                teamBName_Full = bowlingTeamName;
            } else if (bowlingTeamName.equals(tossWinner) && !tossDecision.equalsIgnoreCase("Bat First")) { // i.e., Bowl/Field
                teamAName_Full = battingTeamName;
                teamBName_Full = bowlingTeamName;
            } else {
                teamAName_Full = bowlingTeamName;
                teamBName_Full = battingTeamName;
            }
        }

        battingPlayerList = intent.getStringArrayListExtra("BATTING_TEAM_PLAYERS");
        bowlingPlayerList = intent.getStringArrayListExtra("BOWLING_TEAM_PLAYERS");

        if (battingPlayerList == null || bowlingPlayerList == null) return false;

        initialBattingPlayersCount = battingPlayerList.size();

        battingTeamScores = new HashMap<>();
        for (String player : battingPlayerList) {
            battingTeamScores.put(player, new BattingScore(player, 0, 0, 0, 0, "Not Out", battingTeamName));
        }

        bowlingTeamScores = new HashMap<>();
        for (String player : bowlingPlayerList) {
            bowlingTeamScores.put(player, new BowlingScore(player, 0, 0, 0, bowlingTeamName));
        }

        currentStrikerName = intent.getStringExtra("STRIKER");
        currentNonStrikerName = intent.getStringExtra("NON_STRIKER");
        currentBowlerName = intent.getStringExtra("BOWLER");

        if (currentStrikerName == null || currentNonStrikerName == null || currentBowlerName == null) {
            if (!battingPlayerList.isEmpty()) {
                currentStrikerName = battingPlayerList.get(0);
                currentNonStrikerName = battingPlayerList.size() > 1 ? battingPlayerList.get(1) : battingPlayerList.get(0);
            } else {
                Toast.makeText(this, "Error: No batting players found.", Toast.LENGTH_LONG).show();
                return false;
            }
            if (!bowlingPlayerList.isEmpty()) {
                currentBowlerName = bowlingPlayerList.get(0);
            } else {
                Toast.makeText(this, "Error: No bowling players found.", Toast.LENGTH_LONG).show();
                return false;
            }
        }
        return true;
    }

    private void initializeScoreTrackers() {
        totalScore = 0;
        wicketsDown = 0;
        legalBallsInOver = 0;
        currentOverBalls.clear();
        totalBallsBowledInInnings = 0;
    }

    @Override
    public void onBowlerSelected(String bowlerName) {
        currentBowlerName = bowlerName;
        Toast.makeText(this, bowlerName + " is the new bowler!", Toast.LENGTH_SHORT).show();
        updateUi();
    }

}