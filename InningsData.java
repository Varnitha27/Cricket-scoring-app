package com.example.livescoreapp;
import java.io.Serializable;
import java.util.List;

public class InningsData implements Serializable {
    private String teamName;
    private int totalRuns;
    private int wickets;
    private float overs;
    private List<Batsman> batsmenList;
    private List<Bowler> bowlersList;

    public InningsData(String teamName, int totalRuns, int wickets, float overs,
                       List<Batsman> batsmenList, List<Bowler> bowlersList) {
        this.teamName = teamName;
        this.totalRuns = totalRuns;
        this.wickets = wickets;
        this.overs = overs;
        this.batsmenList = batsmenList;
        this.bowlersList = bowlersList;
    }

    public String getTeamName() { return teamName; }
    public int getTotalRuns() { return totalRuns; }
    public int getWickets() { return wickets; }
    public float getOvers() { return overs; }
    public List<Batsman> getBatsmenList() { return batsmenList; }
    public List<Bowler> getBowlersList() { return bowlersList; }
}