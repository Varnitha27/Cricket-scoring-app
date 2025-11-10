package com.example.livescoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OpeningPlayersActivity extends AppCompatActivity {

    private Spinner spinnerStriker, spinnerNonStriker, spinnerBowler;
    private Button btnStartLive;
    private DatabaseHelper db;

    private long matchId = -1;
    private boolean isGuest = false;

    private String matchName, venue, matchDate;
    private String teamAName, teamBName;
    private String oversText;
    private String tossWinner;
    private String tossDecision;
    private int oversNumber;

    private ArrayList<String> battingPlayers = new ArrayList<>();
    private ArrayList<String> bowlingPlayers = new ArrayList<>();
    private String battingTeamName, bowlingTeamName;

    private TextView tvBattingTeamInfo, tvBowlingTeamInfo, tvOversInfo;
    private TextView tvOpeningBatsmen, tvOpeningBowler;

    private static final String TAG = "OpeningPlayersActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.opening_player);

        db = new DatabaseHelper(this);

        spinnerStriker = findViewById(R.id.spinnerStriker);
        spinnerNonStriker = findViewById(R.id.spinnerNonStriker);
        spinnerBowler = findViewById(R.id.spinnerBowler);
        btnStartLive = findViewById(R.id.btnStartLive);

        tvBattingTeamInfo = findViewById(R.id.tvBattingTeamInfo);
        tvBowlingTeamInfo = findViewById(R.id.tvBowlingTeamInfo);
        tvOversInfo = findViewById(R.id.tvOversInfo);
        tvOpeningBatsmen = findViewById(R.id.tvOpeningBatsmen);
        tvOpeningBowler = findViewById(R.id.tvOpeningBowler);

        isGuest = getIntent().getBooleanExtra("IS_GUEST", false);

        Log.d(TAG, "Loading Intent Data...");
        if (!isGuest) {
            // Registered user mode
            matchId = getIntent().getLongExtra("MATCH_ID", -1);
            DatabaseHelper.Match match = db.getMatchByIdObject(matchId);
            oversNumber = getIntent().getIntExtra("OVERS_SELECTED", 20);

            if (match == null) {
                Toast.makeText(this, "Error fetching match details.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            matchName = match.matchName;
            venue = match.venue;
            matchDate = match.matchDate;
            teamAName = match.teamA;
            teamBName = match.teamB;
            oversText = match.overs;
            tossWinner = match.tossWinner;
            tossDecision = match.tossDecision;

            // Determine batting and bowling teams
            if (tossWinner != null && tossWinner.equals(teamAName)) {
                if (tossDecision != null && tossDecision.equalsIgnoreCase("Bat First")) {
                    battingTeamName = teamAName;
                    bowlingTeamName = teamBName;
                } else {
                    battingTeamName = teamBName;
                    bowlingTeamName = teamAName;
                }
            } else if (tossWinner != null && tossWinner.equals(teamBName)) {
                if (tossDecision != null && tossDecision.equalsIgnoreCase("Bat First")) {
                    battingTeamName = teamBName;
                    bowlingTeamName = teamAName;
                } else {
                    battingTeamName = teamAName;
                    bowlingTeamName = teamBName;
                }
            } else {
                Log.w(TAG, "Registered Mode: Could not determine teams from toss, defaulting A bats, B bowls");
                battingTeamName = teamAName;
                bowlingTeamName = teamBName;
            }

            // Fetch players and remove team names if present
            ArrayList<String> tempBatting = (ArrayList<String>) db.getPlayersByTeam(battingTeamName);
            ArrayList<String> tempBowling = (ArrayList<String>) db.getPlayersByTeam(bowlingTeamName);

            for (String p : tempBatting) {
                if (!p.equalsIgnoreCase(battingTeamName) && !p.equalsIgnoreCase(bowlingTeamName)) {
                    battingPlayers.add(p);
                }
            }
            for (String p : tempBowling) {
                if (!p.equalsIgnoreCase(battingTeamName) && !p.equalsIgnoreCase(bowlingTeamName)) {
                    bowlingPlayers.add(p);
                }
            }

        } else {
            // Guest mode
            matchId = -1;
            matchName = getIntent().getStringExtra("MATCH_NAME");
            venue = getIntent().getStringExtra("VENUE");
            matchDate = getIntent().getStringExtra("DATE");
            teamAName = getIntent().getStringExtra("TEAM_A_NAME");
            teamBName = getIntent().getStringExtra("TEAM_B_NAME");
            oversText = getIntent().getStringExtra("OVERS_TEXT");
            tossWinner = getIntent().getStringExtra("TOSS_WINNER");
            tossDecision = getIntent().getStringExtra("TOSS_DECISION");
            oversNumber = getIntent().getIntExtra("OVERS_SELECTED", 20);

            battingPlayers = getIntent().getStringArrayListExtra("BATTING_TEAM_PLAYERS");
            bowlingPlayers = getIntent().getStringArrayListExtra("BOWLING_TEAM_PLAYERS");
            battingTeamName = getIntent().getStringExtra("BATTING_TEAM_NAME");
            bowlingTeamName = getIntent().getStringExtra("BOWLING_TEAM_NAME");

            Log.d(TAG, "Guest Mode Data Received:");
            Log.d(TAG, "  Batting Team NOW: '" + battingTeamName + "'");
            Log.d(TAG, "  Bowling Team NOW: '" + bowlingTeamName + "'");

            if (battingPlayers == null) battingPlayers = new ArrayList<>();
            if (bowlingPlayers == null) bowlingPlayers = new ArrayList<>();

            // Filter out team names just in case
            battingPlayers.removeIf(p -> p.equalsIgnoreCase(battingTeamName) || p.equalsIgnoreCase(bowlingTeamName));
            bowlingPlayers.removeIf(p -> p.equalsIgnoreCase(battingTeamName) || p.equalsIgnoreCase(bowlingTeamName));
        }

        // --- UI Setup ---
        tvBattingTeamInfo.setText(battingTeamName + " to bat first");
        tvBowlingTeamInfo.setText(bowlingTeamName + " to bowl first");
        tvOversInfo.setText(oversText + " match");
        tvOpeningBatsmen.setText("Opening Batsmen (" + battingTeamName + ")");
        tvOpeningBowler.setText("Opening Bowler (" + bowlingTeamName + ")");

        // Spinner Adapters
        ArrayAdapter<String> strikerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, battingPlayers);
        spinnerStriker.setAdapter(strikerAdapter);

        ArrayAdapter<String> bowlerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, bowlingPlayers);
        spinnerBowler.setAdapter(bowlerAdapter);

        // Handle non-striker spinner based on striker selection
        spinnerStriker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedStriker = spinnerStriker.getSelectedItem().toString();
                ArrayList<String> nonStrikerList = new ArrayList<>(battingPlayers);
                nonStrikerList.remove(selectedStriker);
                ArrayAdapter<String> nonStrikerAdapter = new ArrayAdapter<>(OpeningPlayersActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, nonStrikerList);
                spinnerNonStriker.setAdapter(nonStrikerAdapter);
                if (!nonStrikerList.isEmpty()) spinnerNonStriker.setSelection(0);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        // --- Start Live Button ---
        btnStartLive.setOnClickListener(v -> {
            String striker = (String) spinnerStriker.getSelectedItem();
            String nonStriker = (String) spinnerNonStriker.getSelectedItem();
            String bowler = (String) spinnerBowler.getSelectedItem();

            if (striker == null || nonStriker == null || bowler == null ||
                    striker.equalsIgnoreCase(battingTeamName) ||
                    nonStriker.equalsIgnoreCase(battingTeamName) ||
                    bowler.equalsIgnoreCase(bowlingTeamName)) {

                Toast.makeText(this, "Select valid players (not team names)", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(OpeningPlayersActivity.this, ScoringActivity.class);
            intent.putExtra("MATCH_ID", matchId);
            intent.putExtra("IS_GUEST", isGuest);
            intent.putExtra("MATCH_NAME", matchName);
            intent.putExtra("VENUE", venue);
            intent.putExtra("DATE", matchDate);
            intent.putExtra("TEAM_A_NAME", teamAName);
            intent.putExtra("TEAM_B_NAME", teamBName);
            intent.putExtra("TOSS_WINNER", tossWinner);
            intent.putExtra("TOSS_DECISION", tossDecision);
            intent.putExtra("BATTING_TEAM_NAME", battingTeamName);
            intent.putExtra("BOWLING_TEAM_NAME", bowlingTeamName);
            intent.putExtra("STRIKER", striker);
            intent.putExtra("NON_STRIKER", nonStriker);
            intent.putExtra("BOWLER", bowler);
            intent.putStringArrayListExtra("BATTING_TEAM_PLAYERS", battingPlayers);
            intent.putStringArrayListExtra("BOWLING_TEAM_PLAYERS", bowlingPlayers);
            intent.putExtra("OVERS_SELECTED", oversNumber);

            startActivity(intent);
            finish();
        });
    }
}
