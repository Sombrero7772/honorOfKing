package com.hok.model;

import com.hok.util.TextSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player extends Person implements Searchable {
    private String playerId;
    private String teamId;
    private int level;
    private int totalMatches;
    private int wins;
    private int losses;
    private double winRate;
    private List<String> ownedHeroIds;
    private List<String> equippedItemIds;

    public Player() {
        ownedHeroIds = new ArrayList<>();
        equippedItemIds = new ArrayList<>();
    }

    public Player(String id, String username, String passwordHash, String displayName,
                  String playerId, String teamId, int level, int totalMatches,
                  int wins, int losses, double winRate, List<String> ownedHeroIds,
                  List<String> equippedItemIds) {
        super(id, username, passwordHash, displayName, Role.PLAYER);
        this.playerId = playerId;
        this.teamId = teamId;
        this.level = level;
        this.totalMatches = totalMatches;
        this.wins = wins;
        this.losses = losses;
        this.winRate = winRate;
        setOwnedHeroIds(ownedHeroIds);
        setEquippedItemIds(equippedItemIds);
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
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

    public List<String> getOwnedHeroIds() {
        return Collections.unmodifiableList(ownedHeroIds);
    }

    public void setOwnedHeroIds(List<String> ownedHeroIds) {
        this.ownedHeroIds = copyList(ownedHeroIds);
    }

    public List<String> getEquippedItemIds() {
        return Collections.unmodifiableList(equippedItemIds);
    }

    public void setEquippedItemIds(List<String> equippedItemIds) {
        this.equippedItemIds = copyList(equippedItemIds);
    }

    @Override
    public boolean matches(String keyword) {
        return TextSupport.matchesAny(keyword, playerId, getDisplayName(), getUsername());
    }

    private static List<String> copyList(List<String> source) {
        if (source == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(source);
    }
}
