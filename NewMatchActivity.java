package com.example.livescoreapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class NewMatchActivity extends AppCompatActivity {

    private EditText etMatchName, etVenue, etMatchDate;
    private Spinner spinnerOvers, spinnerTossWinner, spinnerTossDecision;

    private LinearLayout teamAContainer, teamBContainer;
    private EditText etTeamAName, etTeamBName;
    private TextView teamACountText, teamBCountText;
    private Button btnAddPlayer;

    private DatabaseHelper dbHelper;
    private boolean isGuest = false;

    private int currentPlayers = 7;
    private final int MAX_PLAYERS = 11;

    private static final String TAG = "NewMatchActivity";

    // Class-level fields to hold match details (essential for Guest flow data continuity)
    private String matchName, venue, matchDate, oversText;
    private String tossWinner, tossDecision;
    private String teamAName, teamBName;
    private int oversNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.match_setup);

        dbHelper = new DatabaseHelper(this);

        isGuest = getIntent().getBooleanExtra("IS_GUEST", false);

        etMatchName = findViewById(R.id.matchName);
        etVenue = findViewById(R.id.venue);
        etMatchDate = findViewById(R.id.matchDate);
        spinnerOvers = findViewById(R.id.oversSpinner);
        spinnerTossWinner = findViewById(R.id.tossWinnerSpinner);
        spinnerTossDecision = findViewById(R.id.tossDecisionSpinner);

        etMatchDate.setOnClickListener(v -> showDatePicker());

        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        ArrayAdapter<CharSequence> oversAdapter = ArrayAdapter.createFromResource(this,
                R.array.overs_list, android.R.layout.simple_spinner_item);
        oversAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOvers.setAdapter(oversAdapter);

        // Assuming R.array.toss_decision contains "Bat" and "Field"
        ArrayAdapter<CharSequence> tossDecisionAdapter = ArrayAdapter.createFromResource(this,
                R.array.toss_decision, android.R.layout.simple_spinner_item);
        tossDecisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTossDecision.setAdapter(tossDecisionAdapter);

        teamAContainer = findViewById(R.id.teamAContainer);
        teamBContainer = findViewById(R.id.teamBContainer);

        etTeamAName = findViewById(R.id.teamAName);
        etTeamBName = findViewById(R.id.teamBName);

        View.OnFocusChangeListener tossUpdateListener = (v, hasFocus) -> {
            if (!hasFocus) {
                updateTossSpinner();
            }
        };

        etTeamAName.setOnFocusChangeListener(tossUpdateListener);
        etTeamBName.setOnFocusChangeListener(tossUpdateListener);

        updateTossSpinner();

        teamACountText = new TextView(this);
        teamBCountText = new TextView(this);
        updatePlayerCount();

        btnAddPlayer = findViewById(R.id.addPlayerBtn);
        btnAddPlayer.setOnClickListener(v -> addPlayerToBothTeams());

        Button btnStartMatch = findViewById(R.id.startMatchBtn);
        btnStartMatch.setOnClickListener(v -> saveMatch());
    }

    private void updateTossSpinner() {
        String teamA = etTeamAName.getText().toString().trim();
        String teamB = etTeamBName.getText().toString().trim();

        if (teamA.isEmpty()) teamA = "Team A";
        if (teamB.isEmpty()) teamB = "Team B";

        ArrayList<String> tossWinners = new ArrayList<>();
        tossWinners.add(teamA);
        tossWinners.add(teamB);

        ArrayAdapter<String> tossWinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                tossWinners);
        tossWinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        int currentSelection = spinnerTossWinner.getSelectedItemPosition();
        spinnerTossWinner.setAdapter(tossWinnerAdapter);
        if (currentSelection >= 0 && currentSelection < tossWinners.size()) {
            spinnerTossWinner.setSelection(currentSelection);
        }
    }


    private void saveMatch() {
        // Assign all data to class fields first (CRITICAL FOR GUEST FLOW)
        this.matchName = etMatchName.getText().toString().trim();
        this.venue = etVenue.getText().toString().trim();
        this.matchDate = etMatchDate.getText().toString().trim();
        this.oversText = spinnerOvers.getSelectedItem().toString().trim();
        this.teamAName = etTeamAName.getText().toString().trim();
        this.teamBName = etTeamBName.getText().toString().trim();
        this.tossWinner = spinnerTossWinner.getSelectedItem().toString();
        this.tossDecision = spinnerTossDecision.getSelectedItem().toString();

        try {
            this.oversNumber = Integer.parseInt(oversText.split(" ")[0]);
        } catch (Exception e) {
            this.oversNumber = 20; // default
        }

        updateTossSpinner();

        if (matchName.isEmpty() || teamAName.isEmpty() || teamBName.isEmpty()) {
            Toast.makeText(this, "Please fill match name and both team names", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tossWinner.equals("Team A") || tossWinner.equals("Team B")) {
            if (etTeamAName.getText().toString().trim().isEmpty() || etTeamBName.getText().toString().trim().isEmpty()){
                Toast.makeText(this, "Please enter actual team names before starting", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        ArrayList<String> teamAPlayers = new ArrayList<>();
        for (int i = 0; i < teamAContainer.getChildCount(); i++) {
            if (teamAContainer.getChildAt(i) instanceof EditText) {
                String name = ((EditText) teamAContainer.getChildAt(i)).getText().toString().trim();
                if (!name.isEmpty()) teamAPlayers.add(name);
            }
        }

        ArrayList<String> teamBPlayers = new ArrayList<>();
        for (int i = 0; i < teamBContainer.getChildCount(); i++) {
            if (teamBContainer.getChildAt(i) instanceof EditText) {
                String name = ((EditText) teamBContainer.getChildAt(i)).getText().toString().trim();
                if (!name.isEmpty()) teamBPlayers.add(name);
            }
        }

        if (teamAPlayers.size() < 7 || teamBPlayers.size() < 7) {
            Toast.makeText(this, "Each team must have at least 7 players", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Determine Batting/Bowling Teams for Intent ---
        String firstBattingTeamName;
        String firstBowlingTeamName;

        String decisionLower = tossDecision.toLowerCase();
        String tossWinnerTrimmed = tossWinner.trim();

        if (tossWinnerTrimmed.equalsIgnoreCase(teamAName)) {
            firstBattingTeamName = decisionLower.contains("bat") ? teamAName : teamBName;
        } else if (tossWinnerTrimmed.equalsIgnoreCase(teamBName)) {
            firstBattingTeamName = decisionLower.contains("bat") ? teamBName : teamAName;
        } else {
            Log.e(TAG, "Toss winner did not match Team A or B. Defaulting.");
            firstBattingTeamName = decisionLower.contains("bat") ? teamAName : teamBName;
        }


        firstBowlingTeamName = firstBattingTeamName.equals(teamAName) ? teamBName : teamAName;

        // --- Core Logic Split ---
        Intent intent = new Intent(NewMatchActivity.this, OpeningPlayersActivity.class);
        intent.putExtra("OVERS_SELECTED", oversNumber);

        if (isGuest) {
            // GUEST FLOW
            intent.putExtra("IS_GUEST", true);
            intent.putExtra("MATCH_ID", -1L);

            // CRITICAL: Pass all Class-level Match Details
            intent.putExtra("MATCH_NAME", this.matchName);
            intent.putExtra("VENUE", this.venue);
            intent.putExtra("DATE", this.matchDate);
            intent.putExtra("OVERS_TEXT", this.oversText);

            intent.putExtra("TOSS_WINNER", this.tossWinner);
            intent.putExtra("TOSS_DECISION", this.tossDecision);

            intent.putExtra("TEAM_A_NAME", this.teamAName);
            intent.putExtra("TEAM_B_NAME", this.teamBName);

            if (firstBattingTeamName.equals(teamAName)) {
                intent.putStringArrayListExtra("BATTING_TEAM_PLAYERS", teamAPlayers);
                intent.putStringArrayListExtra("BOWLING_TEAM_PLAYERS", teamBPlayers);
            } else {
                intent.putStringArrayListExtra("BATTING_TEAM_PLAYERS", teamBPlayers);
                intent.putStringArrayListExtra("BOWLING_TEAM_PLAYERS", teamAPlayers);
            }

            intent.putExtra("BATTING_TEAM_NAME", firstBattingTeamName);
            intent.putExtra("BOWLING_TEAM_NAME", firstBowlingTeamName);

            startActivity(intent);
            finish();

        } else {
            // REGISTERED USER FLOW (Database logic remains unchanged)
            try {
                DatabaseHelper.Match match = new DatabaseHelper.Match(
                        -1, matchName, teamAName, teamBName, venue, matchDate, "",
                        oversText, tossWinner, tossDecision, "Pending"
                );

                long matchId = dbHelper.saveFullMatch(match, teamAPlayers, teamBPlayers);
                if (matchId != -1) {
                    Toast.makeText(this, "Match saved successfully!", Toast.LENGTH_SHORT).show();
                    intent.putExtra("MATCH_ID", matchId);
                    intent.putExtra("IS_GUEST", false);

                    intent.putExtra("TOSS_WINNER", tossWinner);
                    intent.putExtra("TOSS_DECISION", tossDecision);

                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Error saving match!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void addPlayerToBothTeams() {
        if (currentPlayers >= MAX_PLAYERS) {
            Toast.makeText(this, "Maximum 11 players allowed per team", Toast.LENGTH_SHORT).show();
            return;
        }

        currentPlayers++;

        teamAContainer.addView(createExtraPlayerEdit(currentPlayers, teamAContainer, true));
        teamBContainer.addView(createExtraPlayerEdit(currentPlayers, teamBContainer, false));

        updatePlayerCount();

        if (currentPlayers >= MAX_PLAYERS) {
            btnAddPlayer.setEnabled(false);
            btnAddPlayer.setAlpha(0.5f);
        }
    }

    private EditText createExtraPlayerEdit(int playerNumber, LinearLayout container, boolean isTeamA) {
        EditText player = new EditText(this);
        player.setHint("Player " + playerNumber + " *");
        player.setBackgroundResource(R.drawable.input_field_background);
        player.setTextSize(16f);
        player.setPadding(16, 16, 16, 16);
        player.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int gapDp = 8;
        float scale = getResources().getDisplayMetrics().density;
        int gapPx = (int) (gapDp * scale + 0.5f);
        params.setMargins(0, gapPx, 0, 0);
        player.setLayoutParams(params);

        Drawable clear = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_close_clear_cancel);
        player.setCompoundDrawablesWithIntrinsicBounds(null, null, clear, null);
        player.setCompoundDrawablePadding(8);

        player.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (player.getRight() - player.getCompoundDrawables()[2].getBounds().width())) {
                    int index = container.indexOfChild(player);
                    container.removeView(player);

                    // Find the corresponding dynamic player in the other team
                    int mandatoryFieldsCount = 7; // Number of static player EditTexts
                    int dynamicIndex = index - mandatoryFieldsCount;

                    if (dynamicIndex >= 0) {
                        LinearLayout otherContainer = isTeamA ? teamBContainer : teamAContainer;
                        if (otherContainer.getChildCount() > mandatoryFieldsCount + dynamicIndex) {
                            View viewToRemove = otherContainer.getChildAt(mandatoryFieldsCount + dynamicIndex);
                            if (viewToRemove instanceof EditText) {
                                otherContainer.removeViewAt(mandatoryFieldsCount + dynamicIndex);
                            }
                        }
                    }

                    currentPlayers--;
                    updatePlayerCount();
                    btnAddPlayer.setEnabled(true);
                    btnAddPlayer.setAlpha(0.5f);
                    return true;
                }
            }
            return false;
        });
        return player;
    }

    private void updatePlayerCount() {
        if (teamACountText.getParent() != null) ((LinearLayout) teamACountText.getParent()).removeView(teamACountText);
        if (teamBCountText.getParent() != null) ((LinearLayout) teamBCountText.getParent()).removeView(teamBCountText);

        teamACountText.setText(currentPlayers + "/" + MAX_PLAYERS + " players");
        teamACountText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        teamACountText.setTextSize(12f);
        teamACountText.setPadding(0, 6, 0, 0);

        int lastEditTextA = -1;
        for (int i = teamAContainer.getChildCount() - 1; i >= 0; i--) {
            if (teamAContainer.getChildAt(i) instanceof EditText) {
                lastEditTextA = i;
                break;
            }
        }
        teamAContainer.addView(teamACountText, lastEditTextA + 1);

        teamBCountText.setText(currentPlayers + "/" + MAX_PLAYERS + " players");
        teamBCountText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        teamBCountText.setTextSize(12f);
        teamBCountText.setPadding(0, 6, 0, 0);

        int lastEditTextB = -1;
        for (int i = teamBContainer.getChildCount() - 1; i >= 0; i--) {
            if (teamBContainer.getChildAt(i) instanceof EditText) {
                lastEditTextB = i;
                break;
            }
        }
        teamBContainer.addView(teamBCountText, lastEditTextB + 1);
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    etMatchDate.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }
}