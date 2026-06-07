package com.hok.model;

import com.hok.util.TextSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team implements Searchable {
    private String teamId;
    private String name;
    private List<String> memberPlayerIds;
    private int totalMatches;
    private int wins;
    private int losses;
    private double winRate;

    public Team() {
        memberPlayerIds = new ArrayList<>();
    }

    public Team(String teamId, String name, List<String> memberPlayerIds,
                int totalMatches, int wins, int losses, double winRate) {
        this.teamId = teamId;
        this.name = name;
        setMemberPlayerIds(memberPlayerIds);
        this.totalMatches = totalMatches;
        this.wins = wins;
        this.losses = losses;
        this.winRate = winRate;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getMemberPlayerIds() {
        return Collections.unmodifiableList(memberPlayerIds);
    }

    public void setMemberPlayerIds(List<String> memberPlayerIds) {
        if (memberPlayerIds == null) {
            this.memberPlayerIds = new ArrayList<>();
        } else {
            this.memberPlayerIds = new ArrayList<>(memberPlayerIds);
        }
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public double getWinRate() {
        return winRate;
    }

    public void setWinRate(double winRate) {
        this.winRate = winRate;
    }

    @Override
    public boolean matches(String keyword) {
        return TextSupport.matchesAny(keyword, teamId, name);
    }
}
