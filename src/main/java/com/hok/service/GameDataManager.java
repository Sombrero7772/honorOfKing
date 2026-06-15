package com.hok.service;

import com.hok.model.Admin;
import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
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
        putNew(admins, adminId, admin, "admin");
    }

    public void addPlayer(String playerId, Player player) {
        putNew(players, playerId, player, "player");
    }

    public void addTeam(String teamId, Team team) {
        putNew(teams, teamId, team, "team");
    }

    public void addHero(String heroId, Hero hero) {
        putNew(heroes, heroId, hero, "hero");
    }

    public void addEquipment(String equipmentId, Equipment item) {
        putNew(equipment, equipmentId, item, "equipment");
    }

    public void addMatchRecord(MatchRecord matchRecord) {
        MatchRecord item = requireItem(matchRecord, "matchRecord");
        if (getMatchRecordById(item.getMatchId()) != null) {
            throw new IllegalArgumentException(
                    "match ID already exists: " + item.getMatchId());
        }
        matchRecords.add(item);
    }

    public void updatePlayer(String playerId, Player player) {
        replaceExisting(players, playerId, player, "player");
    }

    public void updateTeam(String teamId, Team team) {
        replaceExisting(teams, teamId, team, "team");
    }

    public void updateHero(String heroId, Hero hero) {
        replaceExisting(heroes, heroId, hero, "hero");
    }

    public void updateEquipment(String equipmentId, Equipment item) {
        replaceExisting(equipment, equipmentId, item, "equipment");
    }

    public void updateMatchRecord(String matchId, MatchRecord matchRecord) {
        String normalizedId = requireId(matchId);
        MatchRecord item = requireItem(matchRecord, "matchRecord");
        for (int index = 0; index < matchRecords.size(); index++) {
            if (normalizedId.equals(matchRecords.get(index).getMatchId())) {
                matchRecords.set(index, item);
                return;
            }
        }
        throw new IllegalArgumentException(
                "match ID does not exist: " + normalizedId);
    }

    public Player removePlayer(String playerId) {
        return players.remove(requireId(playerId));
    }

    public Team removeTeam(String teamId) {
        return teams.remove(requireId(teamId));
    }

    public Hero removeHero(String heroId) {
        return heroes.remove(requireId(heroId));
    }

    public Equipment removeEquipment(String equipmentId) {
        return equipment.remove(requireId(equipmentId));
    }

    public MatchRecord removeMatchRecord(String matchId) {
        String normalizedId = requireId(matchId);
        for (int index = 0; index < matchRecords.size(); index++) {
            if (normalizedId.equals(matchRecords.get(index).getMatchId())) {
                return matchRecords.remove(index);
            }
        }
        return null;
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

    public MatchRecord getMatchRecordById(String matchId) {
        if (matchId == null) {
            return null;
        }
        for (MatchRecord matchRecord : matchRecords) {
            if (matchId.equals(matchRecord.getMatchId())) {
                return matchRecord;
            }
        }
        return null;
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

    public void refreshEquipmentUsageCounts() {
        for (Equipment item : equipment.values()) {
            item.setUsageCount(0);
        }
        for (Player player : players.values()) {
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                for (Equipment item : loadout.getEquipment()) {
                    Equipment stored = equipment.get(item.getEquipmentId());
                    if (stored != null) {
                        stored.setUsageCount(stored.getUsageCount() + 1);
                    }
                }
            }
        }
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

    private static <T> void putNew(
            Map<String, T> items, String id, T item, String name) {
        String normalizedId = requireId(id);
        requireItem(item, name);
        if (items.containsKey(normalizedId)) {
            throw new IllegalArgumentException(
                    name + " ID already exists: " + normalizedId);
        }
        items.put(normalizedId, item);
    }

    private static <T> void replaceExisting(
            Map<String, T> items, String id, T item, String name) {
        String normalizedId = requireId(id);
        requireItem(item, name);
        if (!items.containsKey(normalizedId)) {
            throw new IllegalArgumentException(
                    name + " ID does not exist: " + normalizedId);
        }
        items.put(normalizedId, item);
    }
}
