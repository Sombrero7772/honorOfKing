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
    private List<PlayerHeroLoadout> heroLoadouts;

    public Player() {
        heroLoadouts = new ArrayList<>();
    }

    public Player(String id, String username, String passwordHash, String displayName,
                  String playerId, String teamId, int level, int totalMatches,
                  int wins, int losses, double winRate,
                  List<PlayerHeroLoadout> heroLoadouts) {
        super(id, username, passwordHash, displayName, Role.PLAYER);
        this.playerId = playerId;
        this.teamId = teamId;
        this.level = level;
        this.totalMatches = totalMatches;
        this.wins = wins;
        this.losses = losses;
        this.winRate = winRate;
        setHeroLoadouts(heroLoadouts);
    }

    public String getPlayerId() {
        return playerId;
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

    public int getTotalMatches() {
        return totalMatches;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public double getWinRate() {
        return winRate;
    }

    public List<String> getOwnedHeroIds() {
        List<String> heroIds = new ArrayList<>();
        for (PlayerHeroLoadout loadout : heroLoadouts) {
            heroIds.add(loadout.getHero().getHeroId());
        }
        return Collections.unmodifiableList(heroIds);
    }

    public List<PlayerHeroLoadout> getHeroLoadouts() {
        return Collections.unmodifiableList(heroLoadouts);
    }

    public void setHeroLoadouts(List<PlayerHeroLoadout> heroLoadouts) {
        this.heroLoadouts = copyLoadouts(heroLoadouts);
    }

    @Override
    public boolean matches(String keyword) {
        return TextSupport.matchesAny(keyword, playerId, getDisplayName(), getUsername());
    }

    private static List<PlayerHeroLoadout> copyLoadouts(
            List<PlayerHeroLoadout> source) {
        if (source == null) {
            return new ArrayList<>();
        }
        List<PlayerHeroLoadout> copy = new ArrayList<>();
        for (PlayerHeroLoadout loadout : source) {
            if (loadout == null) {
                throw new IllegalArgumentException(
                        "hero loadout must not be null");
            }
            copy.add(loadout);
        }
        return copy;
    }
}
