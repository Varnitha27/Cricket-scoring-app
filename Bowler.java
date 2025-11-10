package com.example.livescoreapp;
import java.io.Serializable;

public class Bowler implements Serializable {
    private String name;
    private int overs, runs, wickets;

    public Bowler(String name, int overs, int runs, int wickets) {
        this.name = name;
        this.overs = overs;
        this.runs = runs;
        this.wickets = wickets;
    }

    public String getName() { return name; }
    public int getOvers() { return overs; }
    public int getRuns() { return runs; }
    public int getWickets() { return wickets; }
}

