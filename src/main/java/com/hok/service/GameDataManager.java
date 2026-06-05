package com.hok.service;

import com.hok.model.Admin;
import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.model.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GameDataManager {
    private final Map<String, Admin> admins;
    private final Map<String, Player> players;
    private final Map<String, Team> teams;
    private final Map<String, Hero> heroes;
    private final Map<String, Equipment> equipment;
    private final List<MatchRecord> matchRecords;

    public GameDataManager() {
        admins = new LinkedHashMap<>();
        players = new LinkedHashMap<>();
        teams = new LinkedHashMap<>();
        heroes = new LinkedHashMap<>();
        equipment = new LinkedHashMap<>();
        matchRecords = new ArrayList<>();
    }

    public void addAdmin(String adminId, Admin admin) {
        admins.put(requireId(adminId), requireItem(admin, "admin"));
    }

    public void addPlayer(String playerId, Player player) {
        players.put(requireId(playerId), requireItem(player, "player"));
    }

    public void addTeam(String teamId, Team team) {
        teams.put(requireId(teamId), requireItem(team, "team"));
    }

    public void addHero(String heroId, Hero hero) {
        heroes.put(requireId(heroId), requireItem(hero, "hero"));
    }

    public void addEquipment(String equipmentId, Equipment item) {
        equipment.put(requireId(equipmentId), requireItem(item, "equipment"));
    }

    public void addMatchRecord(MatchRecord matchRecord) {
        matchRecords.add(requireItem(matchRecord, "matchRecord"));
    }

    public Admin getAdminById(String adminId) {
        return admins.get(adminId);
    }

    public Player getPlayerById(String playerId) {
        return players.get(playerId);
    }

    public Team getTeamById(String teamId) {
        return teams.get(teamId);
    }

    public Hero getHeroById(String heroId) {
        return heroes.get(heroId);
    }

    public Equipment getEquipmentById(String equipmentId) {
        return equipment.get(equipmentId);
    }

    public Collection<Admin> getAllAdmins() {
        return Collections.unmodifiableCollection(admins.values());
    }

    public Collection<Player> getAllPlayers() {
        return Collections.unmodifiableCollection(players.values());
    }

    public Collection<Team> getAllTeams() {
        return Collections.unmodifiableCollection(teams.values());
    }

    public Collection<Hero> getAllHeroes() {
        return Collections.unmodifiableCollection(heroes.values());
    }

    public Collection<Equipment> getAllEquipment() {
        return Collections.unmodifiableCollection(equipment.values());
    }

    public List<MatchRecord> getAllMatchRecords() {
        return Collections.unmodifiableList(matchRecords);
    }

    public boolean hasAdmin(String adminId) {
        return admins.containsKey(adminId);
    }

    public boolean hasPlayer(String playerId) {
        return players.containsKey(playerId);
    }

    public boolean hasTeam(String teamId) {
        return teams.containsKey(teamId);
    }

    public boolean hasHero(String heroId) {
        return heroes.containsKey(heroId);
    }

    public boolean hasEquipment(String equipmentId) {
        return equipment.containsKey(equipmentId);
    }

    public int getAdminCount() {
        return admins.size();
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getTeamCount() {
        return teams.size();
    }

    public int getHeroCount() {
        return heroes.size();
    }

    public int getEquipmentCount() {
        return equipment.size();
    }

    public int getMatchRecordCount() {
        return matchRecords.size();
    }

    public void clear() {
        admins.clear();
        players.clear();
        teams.clear();
        heroes.clear();
        equipment.clear();
        matchRecords.clear();
    }

    private static String requireId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        return id.trim();
    }

    private static <T> T requireItem(T item, String name) {
        return Objects.requireNonNull(item, name + " must not be null");
    }
}
