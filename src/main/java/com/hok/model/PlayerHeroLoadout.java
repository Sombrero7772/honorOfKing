package com.hok.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PlayerHeroLoadout {
    private final Hero hero;
    private final List<Equipment> equipment;

    public PlayerHeroLoadout(Hero hero, List<Equipment> equipment) {
        this.hero = Objects.requireNonNull(hero, "hero must not be null");
        this.equipment = copyEquipment(equipment);
    }

    public Hero getHero() {
        return hero;
    }

    public List<Equipment> getEquipment() {
        return Collections.unmodifiableList(equipment);
    }

    private static List<Equipment> copyEquipment(List<Equipment> source) {
        if (source == null) {
            return new ArrayList<>();
        }
        List<Equipment> copy = new ArrayList<>();
        for (Equipment item : source) {
            copy.add(Objects.requireNonNull(
                    item, "equipment item must not be null"));
        }
        return copy;
    }
}
