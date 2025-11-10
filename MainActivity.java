package com.example.livescoreapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.livescoreapp.DatabaseHelper.Match;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int SETTINGS_REQUEST_CODE = 1;

    private ImageButton btnSettings, btnHelp, btnLogout;
    private CardView cardStartMatch, cardMatchHistory;
    private MaterialButton btnStartMatchFooter;
    private ImageView imgProfile;
    private TextView welcomeTitle, welcomeSubtitle;
    private LinearLayout recentMatchesContainer, recentMatchesEmptyState;

    private DatabaseHelper dbHelper;
    private boolean isGuest = false;

    // CRITICAL: Static List to hold temporary match data for the current guest session
    public static List<Match> guestMatchHistory = new ArrayList<>();

    // CRITICAL FIX: Static Map to hold detailed scores for guest matches (Key: Match Name + Date, Value: Detailed Score Bundle)
    public static HashMap<String, Bundle> guestMatchDetailedScores = new HashMap<>();

    // CRITICAL: Key for receiving final guest match data from ResultActivity
    public static final String EXTRA_GUEST_MATCH_RESULT = "GUEST_MATCH_RESULT";
    // CRITICAL FIX: Key for receiving the detailed score bundle from ResultActivity
    public static final String EXTRA_GUEST_DETAILED_SCORES = "GUEST_DETAILED_SCORES";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // --- Initialize views ---
        imgProfile = findViewById(R.id.img_profile);
        welcomeTitle = findViewById(R.id.welcomeTitle);
        welcomeSubtitle = findViewById(R.id.welcomeSubtitle);

        btnSettings = findViewById(R.id.btn_settings);
        btnHelp = findViewById(R.id.btn_help_support);
        btnLogout = findViewById(R.id.btn_logout);

        cardStartMatch = findViewById(R.id.card_start_match);
        cardMatchHistory = findViewById(R.id.card_match_history);

        recentMatchesContainer = findViewById(R.id.recent_matches_container);
        recentMatchesEmptyState = findViewById(R.id.recent_matches_empty_state);
        btnStartMatchFooter = findViewById(R.id.btn_start_match_footer);

        setupListeners();
    }

    private void setupListeners() {
        btnSettings.setOnClickListener(v -> {
            if (isGuest) {
                Toast.makeText(this, "Guests cannot access settings.", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    .getInt("loggedInUserId", -1);

            if (userId == -1) {
                Toast.makeText(this, "User ID missing. Please log in again.", Toast.LENGTH_LONG).show();
                getSharedPreferences("MyAppPrefs", MODE_PRIVATE).edit().clear().apply();
                startActivity(new Intent(this, SignInActivity.class));
                finish();
                return;
            }

            startActivityForResult(new Intent(MainActivity.this, SettingsActivity.class)
                    .putExtra("userId", userId), SETTINGS_REQUEST_CODE);
        });

        btnHelp.setOnClickListener(v -> startActivity(new Intent(this, HelpAndSupportActivity.class)));

        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    getSharedPreferences("MyAppPrefs", MODE_PRIVATE).edit().clear().apply();
                    // CRITICAL: Clear guest memory on logout
                    guestMatchHistory.clear();
                    // CRITICAL FIX: Clear detailed scores memory on logout
                    guestMatchDetailedScores.clear();
                    startActivity(new Intent(this, SignInActivity.class)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());

        cardStartMatch.setOnClickListener(v -> startNewMatch());
        btnStartMatchFooter.setOnClickListener(v -> startNewMatch());

        cardMatchHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MatchHistoryActivity.class);
            intent.putExtra("IS_GUEST", isGuest);
            startActivity(intent);
        });
    }


    //--------------------------------------------------------------------------
    // Lifecycle & Data Refresh
    //--------------------------------------------------------------------------

    @Override
    protected void onResume() {
        super.onResume();

        // CRITICAL FIX: Re-read session status from SharedPreferences on resume
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        this.isGuest = prefs.getBoolean("IS_GUEST_SESSION", false);

        // Process any match finished in the Guest session
        processIncomingGuestMatch();

        try {
            updateWelcomeUI();
            loadProfileImage();
            loadLastMatchSubtitle();
            loadRecentMatches();
        } catch (Exception e) {
            // Ignore resume errors
        }
    }

    /**
     * Checks for a finished guest match passed from ResultActivity and adds it to the temporary in-memory list.
     * This ensures the full Match object, including TOSS details, is saved for the history view.
     */
    private void processIncomingGuestMatch() {
        Intent intent = getIntent();
        if (intent != null && isGuest) {
            // Retrieve the fully completed match object passed from ResultActivity
            DatabaseHelper.Match completedGuestMatch =
                    (DatabaseHelper.Match) intent.getSerializableExtra(EXTRA_GUEST_MATCH_RESULT);

            // CRITICAL FIX: Retrieve the detailed score bundle
            Bundle detailedScoresBundle = intent.getBundleExtra(EXTRA_GUEST_DETAILED_SCORES);


            if (completedGuestMatch != null && completedGuestMatch.status.equalsIgnoreCase("Completed")) {
                // Unique Key for the match
                String matchKey = completedGuestMatch.matchName + completedGuestMatch.matchDate;

                // 1. Remove any previous incomplete/duplicate entry using name and date as the key
                guestMatchHistory.removeIf(m -> m.matchName.equals(completedGuestMatch.matchName)
                        && m.matchDate.equals(completedGuestMatch.matchDate));

                // 2. Add the complete Match object (which now contains the TOSS WINNER and DECISION)
                // Add to the start (index 0) to ensure it appears as the most recent match.
                guestMatchHistory.add(0, completedGuestMatch);

                // 3. CRITICAL FIX: Save the detailed score bundle to the static map
                if (detailedScoresBundle != null) {
                    guestMatchDetailedScores.put(matchKey, detailedScoresBundle);
                }

                // 4. CRITICAL: Clear the extras so they don't try to re-add the match on subsequent resumes
                intent.removeExtra(EXTRA_GUEST_MATCH_RESULT);
                intent.removeExtra(EXTRA_GUEST_DETAILED_SCORES); // Clear the new extra
                setIntent(intent); // Update the activity's current Intent
            }
        }
    }
    //--------------------------------------------------------------------------
    // UI Update Methods
    //--------------------------------------------------------------------------

    private void updateWelcomeUI() {
        String username = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .getString("loggedInUsername", isGuest ? "Guest" : "User");
        welcomeTitle.setText("Welcome, " + username);

        if (isGuest) {
            btnSettings.setEnabled(false);
            btnSettings.setAlpha(0.5f);
        } else {
            btnSettings.setEnabled(true);
            btnSettings.setAlpha(1.0f);
        }
    }

    private void loadProfileImage() {
        final int defaultIcon = R.drawable.ic_batsman;

        if (isGuest) {
            imgProfile.setImageResource(defaultIcon);
            return;
        }

        String imageUriStr = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .getString("loggedInProfileImageUri", null);

        if (imageUriStr != null) {
            try {
                Uri imageUri = Uri.parse(imageUriStr);
                final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
                imgProfile.setImageURI(imageUri);
            } catch (SecurityException e) {
                imgProfile.setImageResource(defaultIcon);
                getSharedPreferences("MyAppPrefs", MODE_PRIVATE).edit().remove("loggedInProfileImageUri").apply();
                Toast.makeText(this, "Profile image permission lost. Please re-select.", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                imgProfile.setImageResource(defaultIcon);
            }
        } else {
            imgProfile.setImageResource(defaultIcon);
        }
    }

    //--------------------------------------------------------------------------
    // Navigation & Data Loading
    //--------------------------------------------------------------------------

    private void startNewMatch() {
        Intent intent = new Intent(this, NewMatchActivity.class);
        intent.putExtra("IS_GUEST", isGuest);

        int userId = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .getInt("loggedInUserId", -1);
        intent.putExtra("USER_ID", userId);

        startActivity(intent);
    }

    private void loadLastMatchSubtitle() {
        if (isGuest) {
            // Display the most recent match from the temporary list for guests
            if (!guestMatchHistory.isEmpty()) {
                welcomeSubtitle.setText("Last Match: " + guestMatchHistory.get(0).matchName);
                return;
            }
            welcomeSubtitle.setText(getString(R.string.welcome_subtitle));
            return;
        }

        // --- Registered User DB Logic ---
        try {
            long lastMatchId = dbHelper.getLastMatchId();
            if (lastMatchId != -1) {
                Match lastMatch = dbHelper.getMatchByIdObject(lastMatchId);
                if (lastMatch != null && lastMatch.matchName != null && !lastMatch.matchName.isEmpty()) {
                    welcomeSubtitle.setText("Last Match: " + lastMatch.matchName);
                    return;
                }
            }
        } catch (Exception e) {
            // Handle DB error
        }
        welcomeSubtitle.setText(getString(R.string.welcome_subtitle));
    }


    /**
     * Loads recent matches. Uses temporary list for Guest, DB for Registered.
     */
    private void loadRecentMatches() {
        recentMatchesContainer.removeAllViews();
        List<Match> matchList;

        if (isGuest) {
            // CRITICAL: Use the temporary in-memory list for guest display
            List<Match> displayList = new ArrayList<>(guestMatchHistory); // Create a copy for sublist operation
            // Limit display to 4 items
            if (displayList.size() > 4) {
                displayList = displayList.subList(0, 4);
            }
            matchList = displayList;
        } else {
            // Registered User: Load from DB
            try {
                matchList = dbHelper.getAllCompletedMatches();
            } catch (Exception e) {
                Toast.makeText(this, "Error loading match history.", Toast.LENGTH_SHORT).show();
                matchList = new ArrayList<>();
            }
        }

        if (matchList.isEmpty()) {
            recentMatchesEmptyState.setVisibility(LinearLayout.VISIBLE);
            recentMatchesContainer.setVisibility(LinearLayout.GONE);
            return;
        }

        recentMatchesEmptyState.setVisibility(LinearLayout.GONE);
        recentMatchesContainer.setVisibility(LinearLayout.VISIBLE);

        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        for (Match match : matchList) {
            try {
                View matchCard = inflater.inflate(R.layout.item_match_card, recentMatchesContainer, false);

                TextView tvMatchTitle = matchCard.findViewById(R.id.tv_match_title);
                TextView tvTeams = matchCard.findViewById(R.id.tv_teams);
                TextView tvMatchResult = matchCard.findViewById(R.id.tv_location);
                TextView tvDateDetails = matchCard.findViewById(R.id.tv_date);

                ImageButton btnDeleteMatch = matchCard.findViewById(R.id.btn_delete_match);

                if (btnDeleteMatch != null) {
                    btnDeleteMatch.setVisibility(View.GONE); // Always hidden in recent section
                }

                // --- Display Match Details ---
                tvMatchTitle.setText(match.matchName);

                String scoreSummary;
                String finalResult = match.result; // Final result string is now stored in match.result for guests too

                if (isGuest) {
                    // For guest matches, the full score is often baked into the result string,
                    // so we display the teams simply.
                    scoreSummary = String.format("%s vs %s", match.teamA, match.teamB);
                } else {
                    // For registered users, fetch scores from DB for a complete display format
                    int runsA = dbHelper.getTeamTotalRuns(match.id, match.teamA);
                    int wktsA = dbHelper.getTeamTotalWickets(match.id, match.teamA);
                    int runsB = dbHelper.getTeamTotalRuns(match.id, match.teamB);
                    int wktsB = dbHelper.getTeamTotalWickets(match.id, match.teamB);
                    scoreSummary = String.format("%s (%d/%d) vs %s (%d/%d)",
                            match.teamA, runsA, wktsA,
                            match.teamB, runsB, wktsB);
                }

                // Construct the Teams/Toss summary for tv_teams
                String tossSummary = "";
                if (match.tossWinner != null && !match.tossWinner.isEmpty()) {
                    tossSummary = "Toss: " + match.tossWinner + " (" + match.tossDecision + ")";
                    tvTeams.setText(scoreSummary + " | " + tossSummary);
                } else {
                    tvTeams.setText(scoreSummary);
                }


                tvMatchResult.setText(finalResult);

                String dateVenueOvers;
                if (match.matchDate != null) {
                    dateVenueOvers = "Date: " + match.matchDate;
                } else {
                    dateVenueOvers = "Date: N/A";
                }
                if (match.venue != null && !match.venue.isEmpty()) {
                    dateVenueOvers += " | Venue: " + match.venue;
                }
                if (match.overs != null && !match.overs.isEmpty()) {
                    dateVenueOvers += " | Overs: " + match.overs;
                }
                tvDateDetails.setText(dateVenueOvers);

                matchCard.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, ResultActivity.class);
                    intent.putExtra("MATCH_ID", match.id);
                    intent.putExtra("IS_GUEST", isGuest);

                    if (isGuest) {
                        intent.putExtra(EXTRA_GUEST_MATCH_RESULT, match);

                        // CRITICAL FIX: Pass the detailed scores bundle from the static map
                        String matchKey = match.matchName + match.matchDate;
                        Bundle detailedScores = MainActivity.guestMatchDetailedScores.get(matchKey);

                        if (detailedScores != null) {
                            intent.putExtra(EXTRA_GUEST_DETAILED_SCORES, detailedScores);
                        }
                    }
                    startActivity(intent);
                });

                recentMatchesContainer.addView(matchCard);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SETTINGS_REQUEST_CODE && resultCode == RESULT_OK) {
            updateWelcomeUI();
            loadProfileImage();
            Toast.makeText(this, "Profile updated and reloaded!", Toast.LENGTH_SHORT).show();
        }
    }
}