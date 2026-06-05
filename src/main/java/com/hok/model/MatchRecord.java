package com.hok.model;

import java.time.LocalDate;
import java.util.Map;

public class MatchRecord {
    private String matchId;
    private LocalDate matchDate;
    private String teamAId;
    private String teamBId;
    private String winnerTeamId;
    private MatchResult result;
    private Map<String, String> playerHeroPickIds;
}
