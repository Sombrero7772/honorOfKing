package com.hok.model;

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
}
