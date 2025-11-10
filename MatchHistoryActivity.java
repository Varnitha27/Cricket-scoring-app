package com.example.livescoreapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.livescoreapp.DatabaseHelper.Match;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class MatchHistoryActivity extends AppCompatActivity {

    private ImageButton backButton;
    private ScrollView matchHistoryScrollView;
    private LinearLayout matchesContainer;
    private CardView emptyStateCard;
    private MaterialButton startNewMatchButton;

    private DatabaseHelper dbHelper;
    private boolean isGuest = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_history);

        dbHelper = new DatabaseHelper(this);

        isGuest = getIntent().getBooleanExtra("IS_GUEST", false);

        backButton = findViewById(R.id.back_button);
        matchHistoryScrollView = findViewById(R.id.match_history_scroll_view);
        matchesContainer = findViewById(R.id.matches_container);
        emptyStateCard = findViewById(R.id.empty_state_card);
        startNewMatchButton = findViewById(R.id.start_new_match_button);

        backButton.setOnClickListener(v -> finish());

        startNewMatchButton.setOnClickListener(v -> {
            Intent intent = new Intent(MatchHistoryActivity.this, NewMatchActivity.class);
            intent.putExtra("IS_GUEST", isGuest);
            startActivity(intent);
        });

        loadMatchHistory();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMatchHistory();
    }

    private void loadMatchHistory() {
        matchesContainer.removeAllViews();
        List<Match> matchList;

        if (isGuest) {
            // CRITICAL: Use the static in-memory list for Guest display
            matchList = MainActivity.guestMatchHistory;
        } else {
            // Registered User: Load from DB
            try {
                matchList = dbHelper.getAllCompletedMatches();
            } catch (Exception e) {
                Toast.makeText(this, "Error loading match history.", Toast.LENGTH_SHORT).show();
                matchList = new java.util.ArrayList<>();
            }
        }

        if (matchList.isEmpty()) {
            emptyStateCard.setVisibility(View.VISIBLE);
            matchHistoryScrollView.setVisibility(View.GONE);

            // Assuming R.id.empty_state_text exists in your XML now
            TextView emptyStateText = findViewById(R.id.empty_state_text);
            if (emptyStateText != null && isGuest) {
                emptyStateText.setText("Matches played in this Guest session will appear here.");
            }
            return;
        }

        emptyStateCard.setVisibility(View.GONE);
        matchHistoryScrollView.setVisibility(View.VISIBLE);

        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        for (Match match : matchList) {
            View matchCard = inflater.inflate(R.layout.item_match_card, matchesContainer, false);

            TextView tvMatchTitle = matchCard.findViewById(R.id.tv_match_title);
            TextView tvTeams = matchCard.findViewById(R.id.tv_teams);
            TextView tvResult = matchCard.findViewById(R.id.tv_location);
            TextView tvDateDetails = matchCard.findViewById(R.id.tv_date);
            ImageButton btnDeleteMatch = matchCard.findViewById(R.id.btn_delete_match);

            // --- 1. Get Match Data ---
            String finalResult;
            String scoreSummary;

            if (isGuest) {
                // For Guest, data is taken directly from the saved Match object
                finalResult = match.result;
                scoreSummary = String.format("%s vs %s", match.teamA, match.teamB);
            } else {
                // For Registered, fetch scores from DB
                int runsA = dbHelper.getTeamTotalRuns(match.id, match.teamA);
                int wktsA = dbHelper.getTeamTotalWickets(match.id, match.teamA);
                int runsB = dbHelper.getTeamTotalRuns(match.id, match.teamB);
                int wktsB = dbHelper.getTeamTotalWickets(match.id, match.teamB);
                finalResult = dbHelper.getFinalResultString(match.id);
                String scoreA = String.format(Locale.getDefault(), "%d/%d", runsA, wktsA);
                String scoreB = String.format(Locale.getDefault(), "%d/%d", runsB, wktsB);
                scoreSummary = String.format("%s (%s) vs %s (%s)", match.teamA, scoreA, match.teamB, scoreB);
            }

            // --- 2. Populate Data ---
            tvMatchTitle.setText(match.matchName);

            String tossSummary = "";
            if (match.tossWinner != null && !match.tossWinner.isEmpty()) {
                tossSummary = "Toss: " + match.tossWinner + " (" + match.tossDecision + ")";
                tvTeams.setText(scoreSummary + " | " + tossSummary);
            } else {
                tvTeams.setText(scoreSummary);
            }

            tvResult.setText(finalResult);

            String dateDetails = String.format(Locale.getDefault(),
                    "Date: %s | Venue: %s | Overs: %s",
                    match.matchDate,
                    match.venue,
                    match.overs);
            tvDateDetails.setText(dateDetails);

            matchCard.setOnClickListener(v -> {
                Intent intent = new Intent(MatchHistoryActivity.this, ResultActivity.class);
                intent.putExtra("MATCH_ID", match.id);
                intent.putExtra("IS_GUEST", isGuest);

                if (isGuest) {
                    intent.putExtra(MainActivity.EXTRA_GUEST_MATCH_RESULT, match);

                    // CRITICAL FIX: Pass the detailed scores bundle from the static map
                    String matchKey = match.matchName + match.matchDate;
                    Bundle detailedScores = MainActivity.guestMatchDetailedScores.get(matchKey);

                    if (detailedScores != null) {
                        intent.putExtra(MainActivity.EXTRA_GUEST_DETAILED_SCORES, detailedScores);
                    }
                }
                startActivity(intent);
            });


            // --- 3. Delete Button Logic (Disabled for Guest) ---
            if (isGuest) {
                btnDeleteMatch.setVisibility(View.GONE);
            } else {
                btnDeleteMatch.setVisibility(View.VISIBLE);
                btnDeleteMatch.setOnClickListener(v -> new AlertDialog.Builder(this)
                        .setTitle("Confirm Delete")
                        .setMessage("Delete match: " + match.matchName + "?")
                        .setPositiveButton("DELETE", (dialog, which) -> {
                            if (dbHelper.deleteMatch(match.id) > 0) {
                                loadMatchHistory();
                                Toast.makeText(this, "Match deleted", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Error deleting match.", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("CANCEL", null)
                        .show());
            }

            matchesContainer.addView(matchCard);
        }
    }
}