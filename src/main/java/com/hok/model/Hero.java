package com.hok.model;

import java.util.List;

public class Hero implements Searchable {
    private String heroId;
    private String name;
    private HeroType type;
    private int health;
    private int attack;
    private int defense;
    private int difficulty;
    private List<String> compatibleEquipmentIds;
}
