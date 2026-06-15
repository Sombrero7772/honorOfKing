package com.hok.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MatchRecord {
    private String matchId;
    private LocalDate matchDate;
    private String teamAId;
    private String teamBId;
    private String winnerTeamId;
    private MatchResult result;
    private Map<String, String> playerHeroPickIds;
    private Map<String, String> playerTeamIds;

    public MatchRecord() {
        playerHeroPickIds = new LinkedHashMap<>();
        playerTeamIds = new LinkedHashMap<>();
    }

    public MatchRecord(String matchId, LocalDate matchDate, String teamAId,
                       String teamBId, String winnerTeamId, MatchResult result,
                       Map<String, String> playerHeroPickIds) {
        this(matchId, matchDate, teamAId, teamBId, winnerTeamId, result,
                playerHeroPickIds, Collections.emptyMap());
    }

    public MatchRecord(String matchId, LocalDate matchDate, String teamAId,
                       String teamBId, String winnerTeamId, MatchResult result,
                       Map<String, String> playerHeroPickIds,
                       Map<String, String> playerTeamIds) {
        this.matchId = matchId;
        this.matchDate = matchDate;
        this.teamAId = teamAId;
        this.teamBId = teamBId;
        this.winnerTeamId = winnerTeamId;
        this.result = result;
        setPlayerHeroPickIds(playerHeroPickIds);
        setPlayerTeamIds(playerTeamIds);
    }

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public LocalDate getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDate matchDate) {
        this.matchDate = matchDate;
    }

    public String getTeamAId() {
        return teamAId;
    }

    public void setTeamAId(String teamAId) {
        this.teamAId = teamAId;
    }

    public String getTeamBId() {
        return teamBId;
    }

    public void setTeamBId(String teamBId) {
        this.teamBId = teamBId;
    }

    public String getWinnerTeamId() {
        return winnerTeamId;
    }

    public void setWinnerTeamId(String winnerTeamId) {
        this.winnerTeamId = winnerTeamId;
    }

    public MatchResult getResult() {
        return result;
    }

    public void setResult(MatchResult result) {
        this.result = result;
    }

    public Map<String, String> getPlayerHeroPickIds() {
        return Collections.unmodifiableMap(playerHeroPickIds);
    }

    public void setPlayerHeroPickIds(Map<String, String> playerHeroPickIds) {
        if (playerHeroPickIds == null) {
            this.playerHeroPickIds = new LinkedHashMap<>();
        } else {
            this.playerHeroPickIds = new LinkedHashMap<>(playerHeroPickIds);
        }
    }

    public Map<String, String> getPlayerTeamIds() {
        return Collections.unmodifiableMap(playerTeamIds);
    }

    public void setPlayerTeamIds(Map<String, String> playerTeamIds) {
        if (playerTeamIds == null) {
            this.playerTeamIds = new LinkedHashMap<>();
        } else {
            this.playerTeamIds = new LinkedHashMap<>(playerTeamIds);
        }
    }
}
