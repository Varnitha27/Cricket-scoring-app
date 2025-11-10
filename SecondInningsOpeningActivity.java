package com.example.livescoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.livescoreapp.DatabaseHelper.BattingScore;
import com.example.livescoreapp.DatabaseHelper.BowlingScore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class SecondInningsOpeningActivity extends AppCompatActivity {

    private TextView tvBattingTeam, tvBowlingTeam, tvOvers;
    private TextView tvOpenersCardTitle, tvBowlerCardTitle;
    private Spinner spinnerStriker, spinnerNonStriker, spinnerBowler;
    private AppCompatButton btnStartSecondInnings;

    private DatabaseHelper dbHelper;
    private long matchId = -1;
    private DatabaseHelper.Match match;
    private boolean isGuest = false;

    private String secondInningsBattingTeamName;
    private String secondInningsBowlingTeamName;

    private ArrayList<String> battingPlayers = new ArrayList<>();
    private ArrayList<String> bowlingPlayers = new ArrayList<>();

    private String matchName, venue, matchDate, oversText;
    private int oversNumber;
    private HashMap<String, BattingScore> innings1BattingScoresGuest;
    private HashMap<String, BowlingScore> innings1BowlingScoresGuest;

    private String teamAName, teamBName, tossWinner, tossDecision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.opening_player);

        dbHelper = new DatabaseHelper(this);

        if (!getIntentData()) {
            Toast.makeText(this, "Error: Match data not found in Intent.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        fetchPlayerLists();
        populateUI();
        setupListeners();
    }

    private boolean getIntentData() {
        Intent intent = getIntent();
        if (intent == null) return false;

        matchId = intent.getLongExtra("MATCH_ID", -1);
        isGuest = intent.getBooleanExtra("IS_GUEST", false);
        secondInningsBattingTeamName = intent.getStringExtra("BATTING_TEAM_NAME");
        secondInningsBowlingTeamName = intent.getStringExtra("BOWLING_TEAM_NAME");

        if (isGuest) {
            matchName = intent.getStringExtra("MATCH_NAME");
            venue = intent.getStringExtra("VENUE");
            matchDate = intent.getStringExtra("DATE");
            oversText = intent.getStringExtra("OVERS_TEXT");

            teamAName = intent.getStringExtra("TEAM_A_NAME");
            teamBName = intent.getStringExtra("TEAM_B_NAME");
            tossWinner = intent.getStringExtra("TOSS_WINNER");
            tossDecision = intent.getStringExtra("TOSS_DECISION");

            innings1BattingScoresGuest = (HashMap<String, BattingScore>) intent.getSerializableExtra("I1_BATTING_SCORES_GUEST");
            innings1BowlingScoresGuest = (HashMap<String, BowlingScore>) intent.getSerializableExtra("I1_BOWLING_SCORES_GUEST");
        }

        return secondInningsBattingTeamName != null && secondInningsBowlingTeamName != null && (matchId != -1 || isGuest);
    }

    private void initViews() {
        tvBattingTeam = findViewById(R.id.tvBattingTeamInfo);
        tvBowlingTeam = findViewById(R.id.tvBowlingTeamInfo);
        tvOvers = findViewById(R.id.tvOversInfo);
        tvOpenersCardTitle = findViewById(R.id.tvOpeningBatsmen);
        tvBowlerCardTitle = findViewById(R.id.tvOpeningBowler);
        spinnerStriker = findViewById(R.id.spinnerStriker);
        spinnerNonStriker = findViewById(R.id.spinnerNonStriker);
        spinnerBowler = findViewById(R.id.spinnerBowler);
        btnStartSecondInnings = findViewById(R.id.btnStartLive);
        btnStartSecondInnings.setText("Start 2nd Innings");
    }

    private void fetchPlayerLists() {
        if (isGuest) {
            if (innings1BattingScoresGuest != null && innings1BowlingScoresGuest != null) {
                battingPlayers.addAll(innings1BowlingScoresGuest.keySet()); // I2 Batting = I1 Bowling
                bowlingPlayers.addAll(innings1BattingScoresGuest.keySet()); // I2 Bowling = I1 Batting
            } else {
                Toast.makeText(this, "Error: Missing I1 scores to get players", Toast.LENGTH_SHORT).show();
            }
        } else {
            battingPlayers = new ArrayList<>(dbHelper.getPlayersByTeam(secondInningsBattingTeamName));
            bowlingPlayers = new ArrayList<>(dbHelper.getPlayersByTeam(secondInningsBowlingTeamName));
        }

        // Filter out team names (in case they appear in player list)
        removeTeamNames(battingPlayers, secondInningsBattingTeamName);
        removeTeamNames(bowlingPlayers, secondInningsBowlingTeamName);
    }

    private void removeTeamNames(ArrayList<String> playerList, String teamName) {
        ArrayList<String> cleanList = new ArrayList<>();
        for (String player : playerList) {
            if (player != null && !player.trim().equalsIgnoreCase(teamName.trim())) {
                cleanList.add(player);
            }
        }
        playerList.clear();
        playerList.addAll(cleanList);
    }

    private void populateUI() {
        if (!isGuest) {
            match = dbHelper.getMatchById(matchId);
            if (match == null) {
                Toast.makeText(this, "Error: Match data not found.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            oversText = match.overs;
        }

        tvBattingTeam.setText(secondInningsBattingTeamName + " to bat");
        tvBowlingTeam.setText(secondInningsBowlingTeamName + " to bowl");
        tvOvers.setText(oversText + " match");
        tvOpenersCardTitle.setText("Opening Batsmen (" + secondInningsBattingTeamName + ")");
        tvBowlerCardTitle.setText("Opening Bowler (" + secondInningsBowlingTeamName + ")");

        spinnerStriker.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, battingPlayers));
        spinnerBowler.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bowlingPlayers));
    }

    private void setupListeners() {
        spinnerStriker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedStriker = spinnerStriker.getSelectedItem().toString();
                ArrayList<String> nonStrikerList = new ArrayList<>(battingPlayers);
                nonStrikerList.remove(selectedStriker);
                spinnerNonStriker.setAdapter(new ArrayAdapter<>(SecondInningsOpeningActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, nonStrikerList));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnStartSecondInnings.setOnClickListener(v -> {
            if (spinnerStriker.getSelectedItem() == null ||
                    spinnerNonStriker.getSelectedItem() == null ||
                    spinnerBowler.getSelectedItem() == null) {
                Toast.makeText(this, "Please select all opening players.", Toast.LENGTH_SHORT).show();
                return;
            }

            oversNumber = 20;
            try {
                oversNumber = Integer.parseInt(Objects.requireNonNull(oversText.split(" ")[0]));
            } catch (Exception ignored) {}

            Intent intent = new Intent(SecondInningsOpeningActivity.this, ScoringActivity.class);
            intent.putExtra("MATCH_ID", matchId);
            intent.putExtra("IS_GUEST", isGuest);
            intent.putExtra("MATCH_NAME", isGuest ? matchName : match.matchName);
            intent.putExtra("VENUE", isGuest ? venue : match.venue);
            intent.putExtra("DATE", isGuest ? matchDate : match.matchDate);
            intent.putExtra("BATTING_TEAM_NAME", secondInningsBattingTeamName);
            intent.putExtra("BOWLING_TEAM_NAME", secondInningsBowlingTeamName);
            intent.putExtra("STRIKER", spinnerStriker.getSelectedItem().toString());
            intent.putExtra("NON_STRIKER", spinnerNonStriker.getSelectedItem().toString());
            intent.putExtra("BOWLER", spinnerBowler.getSelectedItem().toString());
            intent.putStringArrayListExtra("BATTING_TEAM_PLAYERS", battingPlayers);
            intent.putStringArrayListExtra("BOWLING_TEAM_PLAYERS", bowlingPlayers);
            intent.putExtra("OVERS_SELECTED", oversNumber);
            intent.putExtra("IS_SECOND_INNINGS", true);

            if (isGuest) {
                intent.putExtra("I1_BATTING_SCORES_GUEST", innings1BattingScoresGuest);
                intent.putExtra("I1_BOWLING_SCORES_GUEST", innings1BowlingScoresGuest);
                intent.putExtra("TEAM_A_NAME", teamAName);
                intent.putExtra("TEAM_B_NAME", teamBName);
                intent.putExtra("TOSS_WINNER", tossWinner);
                intent.putExtra("TOSS_DECISION", tossDecision);
            } else {
                intent.putExtra("TOSS_WINNER", match.tossWinner);
                intent.putExtra("TOSS_DECISION", match.tossDecision);
            }

            startActivity(intent);
            finish();
        });
    }
}
