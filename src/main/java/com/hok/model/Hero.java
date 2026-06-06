package com.hok.model;

import com.hok.util.TextSupport;

import java.util.ArrayList;
import java.util.Collections;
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

    public Hero() {
        compatibleEquipmentIds = new ArrayList<>();
    }

    public Hero(String heroId, String name, HeroType type, int health, int attack,
                int defense, int difficulty, List<String> compatibleEquipmentIds) {
        this.heroId = heroId;
        this.name = name;
        this.type = type;
        this.health = health;
        this.attack = attack;
        this.defense = defense;
        this.difficulty = difficulty;
        setCompatibleEquipmentIds(compatibleEquipmentIds);
    }

    public String getHeroId() {
        return heroId;
    }

    public void setHeroId(String heroId) {
        this.heroId = heroId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HeroType getType() {
        return type;
    }

    public void setType(HeroType type) {
        this.type = type;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public List<String> getCompatibleEquipmentIds() {
        return Collections.unmodifiableList(compatibleEquipmentIds);
    }

    public void setCompatibleEquipmentIds(List<String> compatibleEquipmentIds) {
        if (compatibleEquipmentIds == null) {
            this.compatibleEquipmentIds = new ArrayList<>();
        } else {
            this.compatibleEquipmentIds = new ArrayList<>(compatibleEquipmentIds);
        }
    }

    @Override
    public boolean matches(String keyword) {
        return TextSupport.matchesAny(keyword, heroId, name);
    }
}
