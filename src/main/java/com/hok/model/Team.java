package com.hok.model;

import java.util.List;

public class Team implements Searchable {
    private String teamId;
    private String name;
    private List<String> memberPlayerIds;
    private int totalMatches;
    private int wins;
    private int losses;
    private double winRate;
}
