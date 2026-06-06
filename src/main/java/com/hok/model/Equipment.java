package com.hok.model;

import com.hok.util.TextSupport;

public class Equipment implements Searchable {
    private String equipmentId;
    private String name;
    private EquipmentType type;
    private int attackBonus;
    private int magicBonus;
    private int defenseBonus;
    private int healthBonus;
    private int movementBonus;
    private int usageCount;

    public Equipment() {
    }

    public Equipment(String equipmentId, String name, EquipmentType type,
                     int attackBonus, int magicBonus, int defenseBonus,
                     int healthBonus, int movementBonus, int usageCount) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.type = type;
        this.attackBonus = attackBonus;
        this.magicBonus = magicBonus;
        this.defenseBonus = defenseBonus;
        this.healthBonus = healthBonus;
        this.movementBonus = movementBonus;
        this.usageCount = usageCount;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public void setAttackBonus(int attackBonus) {
        this.attackBonus = attackBonus;
    }

    public int getMagicBonus() {
        return magicBonus;
    }

    public void setMagicBonus(int magicBonus) {
        this.magicBonus = magicBonus;
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public void setDefenseBonus(int defenseBonus) {
        this.defenseBonus = defenseBonus;
    }

    public int getHealthBonus() {
        return healthBonus;
    }

    public void setHealthBonus(int healthBonus) {
        this.healthBonus = healthBonus;
    }

    public int getMovementBonus() {
        return movementBonus;
    }

    public void setMovementBonus(int movementBonus) {
        this.movementBonus = movementBonus;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }

    @Override
    public boolean matches(String keyword) {
        return TextSupport.matchesAny(keyword, equipmentId, name);
    }
}
