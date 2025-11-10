package com.example.livescoreapp;
import java.io.Serializable;

public class Batsman implements Serializable {
    private String name;
    private int runs, balls, fours, sixes;

    public Batsman(String name, int runs, int balls, int fours, int sixes) {
        this.name = name;
        this.runs = runs;
        this.balls = balls;
        this.fours = fours;
        this.sixes = sixes;
    }

    public String getName() { return name; }
    public int getRuns() { return runs; }
    public int getBalls() { return balls; }
    public int getFours() { return fours; }
    public int getSixes() { return sixes; }
}
