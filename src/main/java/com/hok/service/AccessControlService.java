package com.hok.service;

import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.util.PasswordHasher;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class AccessControlService {
    private final GameDataManager dataManager;

    public AccessControlService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public void createPlayer(Person actor, Player player) {
        requireAdmin(actor);
        validatePlayer(player, null);
        dataManager.addPlayer(player.getPlayerId(), player);
        synchronizePlayerTeam(null, player);
    }

    public void updatePlayer(Person actor, String playerId, Player player) {
        requireAdmin(actor);
        Player existing = requireExistingPlayer(playerId);
        requireSameId(playerId, player == null ? null : player.getPlayerId(), "player");
        validatePlayer(player, playerId);
        synchronizePlayerTeam(existing, player);
        dataManager.updatePlayer(playerId, player);
    }

    public void deletePlayer(Person actor, String playerId) {
        requireAdmin(actor);
        Player player = requireExistingPlayer(playerId);
        for (MatchRecord match : dataManager.getAllMatchRecords()) {
            if (match.getPlayerHeroPickIds().containsKey(playerId)) {
                throw new IllegalArgumentException(
                        "player is referenced by match: " + match.getMatchId());
            }
        }
        removePlayerFromTeam(player);
        dataManager.removePlayer(playerId);
    }

    public void createTeam(Person actor, Team team) {
        requireAdmin(actor);
        validateTeam(team);
        dataManager.addTeam(team.getTeamId(), team);
        synchronizeTeamMembers(null, team);
    }

    public void updateTeam(Person actor, String teamId, Team team) {
        requireAdmin(actor);
        Team existing = requireExistingTeam(teamId);
        requireSameId(teamId, team == null ? null : team.getTeamId(), "team");
        validateTeam(team);
        synchronizeTeamMembers(existing, team);
        dataManager.updateTeam(teamId, team);
    }

    public void deleteTeam(Person actor, String teamId) {
        requireAdmin(actor);
        Team team = requireExistingTeam(teamId);
        for (MatchRecord match : dataManager.getAllMatchRecords()) {
            if (teamId.equals(match.getTeamAId()) || teamId.equals(match.getTeamBId())) {
                throw new IllegalArgumentException(
                        "team is referenced by match: " + match.getMatchId());
            }
        }
        for (Player player : dataManager.getAllPlayers()) {
            if (teamId.equals(player.getTeamId())) {
                player.setTeamId("");
            }
        }
        dataManager.removeTeam(teamId);
    }

    public void createHero(Person actor, Hero hero) {
        requireAdmin(actor);
        validateHero(hero);
        dataManager.addHero(hero.getHeroId(), hero);
    }

    public void updateHero(Person actor, String heroId, Hero hero) {
        requireAdmin(actor);
        requireExistingHero(heroId);
        requireSameId(heroId, hero == null ? null : hero.getHeroId(), "hero");
        validateHero(hero);
        dataManager.updateHero(heroId, hero);
    }

    public void deleteHero(Person actor, String heroId) {
        requireAdmin(actor);
        requireExistingHero(heroId);
        for (Player player : dataManager.getAllPlayers()) {
            if (player.getOwnedHeroIds().contains(heroId)) {
                throw new IllegalArgumentException(
                        "hero is owned by player: " + player.getPlayerId());
            }
        }
        for (MatchRecord match : dataManager.getAllMatchRecords()) {
            if (match.getPlayerHeroPickIds().containsValue(heroId)) {
                throw new IllegalArgumentException(
                        "hero is referenced by match: " + match.getMatchId());
            }
        }
        dataManager.removeHero(heroId);
    }

    public void createEquipment(Person actor, Equipment equipment) {
        requireAdmin(actor);
        validateEquipment(equipment);
        dataManager.addEquipment(equipment.getEquipmentId(), equipment);
    }

    public void updateEquipment(
            Person actor, String equipmentId, Equipment equipment) {
        requireAdmin(actor);
        requireExistingEquipment(equipmentId);
        requireSameId(equipmentId,
                equipment == null ? null : equipment.getEquipmentId(), "equipment");
        validateEquipment(equipment);
        dataManager.updateEquipment(equipmentId, equipment);
    }

    public void deleteEquipment(Person actor, String equipmentId) {
        requireAdmin(actor);
        requireExistingEquipment(equipmentId);
        for (Player player : dataManager.getAllPlayers()) {
            if (player.getEquippedItemIds().contains(equipmentId)) {
                throw new IllegalArgumentException(
                        "equipment is used by player: " + player.getPlayerId());
            }
        }
        for (Hero hero : dataManager.getAllHeroes()) {
            if (hero.getCompatibleEquipmentIds().contains(equipmentId)) {
                throw new IllegalArgumentException(
                        "equipment is compatible with hero: " + hero.getHeroId());
            }
        }
        dataManager.removeEquipment(equipmentId);
    }

    public void updatePlayerDisplayName(
            Person actor, String targetPlayerId, String displayName) {
        Player target = requireExistingPlayer(targetPlayerId);
        requireAdminOrSelf(actor, targetPlayerId);
        target.setDisplayName(requireText(displayName, "display name"));
    }

    public void changeOwnPassword(
            Person actor, String currentPassword, String newPassword) {
        if (!(actor instanceof Player)
                || actor.getRole() != Role.PLAYER
                || dataManager.getPlayerById(((Player) actor).getPlayerId()) != actor) {
            throw new SecurityException("only players can change their own password");
        }
        if (!PasswordHasher.verify(currentPassword, actor.getPasswordHash())) {
            throw new IllegalArgumentException("current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException(
                    "new password must contain at least 6 characters");
        }
        actor.setPasswordHash(PasswordHasher.hash(newPassword));
    }

    private void validatePlayer(Player player, String currentPlayerId) {
        Objects.requireNonNull(player, "player must not be null");
        requireText(player.getPlayerId(), "player ID");
        requireText(player.getUsername(), "username");
        requireText(player.getDisplayName(), "display name");
        requireText(player.getPasswordHash(), "password hash");
        requireNonNegative(player.getLevel(), "level");
        requireNonNegative(player.getTotalMatches(), "total matches");
        requireNonNegative(player.getWins(), "wins");
        requireNonNegative(player.getLosses(), "losses");
        if (player.getWins() + player.getLosses() > player.getTotalMatches()) {
            throw new IllegalArgumentException(
                    "wins and losses must not exceed total matches");
        }
        requirePercentage(player.getWinRate(), "win rate");
        ensureUniqueUsername(player.getUsername(), currentPlayerId);

        if (!isBlank(player.getTeamId()) && !dataManager.hasTeam(player.getTeamId())) {
            throw new IllegalArgumentException(
                    "team ID does not exist: " + player.getTeamId());
        }
        validateReferences(player.getOwnedHeroIds(), "hero",
                dataManager::hasHero);
        validateReferences(player.getEquippedItemIds(), "equipment",
                dataManager::hasEquipment);
    }

    private void validateTeam(Team team) {
        Objects.requireNonNull(team, "team must not be null");
        requireText(team.getTeamId(), "team ID");
        requireText(team.getName(), "team name");
        requireNonNegative(team.getTotalMatches(), "total matches");
        requireNonNegative(team.getWins(), "wins");
        requireNonNegative(team.getLosses(), "losses");
        if (team.getWins() + team.getLosses() > team.getTotalMatches()) {
            throw new IllegalArgumentException(
                    "wins and losses must not exceed total matches");
        }
        requirePercentage(team.getWinRate(), "win rate");
        validateReferences(team.getMemberPlayerIds(), "player",
                dataManager::hasPlayer);
    }

    private void validateHero(Hero hero) {
        Objects.requireNonNull(hero, "hero must not be null");
        requireText(hero.getHeroId(), "hero ID");
        requireText(hero.getName(), "hero name");
        Objects.requireNonNull(hero.getType(), "hero type must not be null");
        requireNonNegative(hero.getHealth(), "health");
        requireNonNegative(hero.getAttack(), "attack");
        requireNonNegative(hero.getDefense(), "defense");
        if (hero.getDifficulty() < 1 || hero.getDifficulty() > 5) {
            throw new IllegalArgumentException("difficulty must be from 1 to 5");
        }
        validateReferences(hero.getCompatibleEquipmentIds(), "equipment",
                dataManager::hasEquipment);
    }

    private static void validateEquipment(Equipment equipment) {
        Objects.requireNonNull(equipment, "equipment must not be null");
        requireText(equipment.getEquipmentId(), "equipment ID");
        requireText(equipment.getName(), "equipment name");
        Objects.requireNonNull(equipment.getType(), "equipment type must not be null");
        requireNonNegative(equipment.getAttackBonus(), "attack bonus");
        requireNonNegative(equipment.getMagicBonus(), "magic bonus");
        requireNonNegative(equipment.getDefenseBonus(), "defense bonus");
        requireNonNegative(equipment.getHealthBonus(), "health bonus");
        requireNonNegative(equipment.getMovementBonus(), "movement bonus");
        requireNonNegative(equipment.getUsageCount(), "usage count");
    }

    private void synchronizePlayerTeam(Player oldPlayer, Player newPlayer) {
        if (oldPlayer != null && !Objects.equals(oldPlayer.getTeamId(), newPlayer.getTeamId())) {
            removePlayerFromTeam(oldPlayer);
        }
        if (!isBlank(newPlayer.getTeamId())) {
            Team team = dataManager.getTeamById(newPlayer.getTeamId());
            List<String> members = new ArrayList<>(team.getMemberPlayerIds());
            if (!members.contains(newPlayer.getPlayerId())) {
                members.add(newPlayer.getPlayerId());
                team.setMemberPlayerIds(members);
            }
        }
    }

    private void synchronizeTeamMembers(Team oldTeam, Team newTeam) {
        Set<String> newMembers = new HashSet<>(newTeam.getMemberPlayerIds());
        if (oldTeam != null) {
            for (Player player : dataManager.getAllPlayers()) {
                if (oldTeam.getTeamId().equals(player.getTeamId())
                        && !newMembers.contains(player.getPlayerId())) {
                    player.setTeamId("");
                }
            }
        }
        for (String playerId : newMembers) {
            Player player = dataManager.getPlayerById(playerId);
            if (!isBlank(player.getTeamId())
                    && !newTeam.getTeamId().equals(player.getTeamId())) {
                Team previousTeam = dataManager.getTeamById(player.getTeamId());
                if (previousTeam != null) {
                    List<String> members =
                            new ArrayList<>(previousTeam.getMemberPlayerIds());
                    members.remove(playerId);
                    previousTeam.setMemberPlayerIds(members);
                }
            }
            player.setTeamId(newTeam.getTeamId());
        }
    }

    private void removePlayerFromTeam(Player player) {
        for (Team team : dataManager.getAllTeams()) {
            List<String> members = new ArrayList<>(team.getMemberPlayerIds());
            if (members.remove(player.getPlayerId())) {
                team.setMemberPlayerIds(members);
            }
        }
    }

    private void ensureUniqueUsername(String username, String currentPlayerId) {
        for (Person admin : dataManager.getAllAdmins()) {
            if (username.equalsIgnoreCase(admin.getUsername())) {
                throw new IllegalArgumentException("username already exists: " + username);
            }
        }
        for (Player player : dataManager.getAllPlayers()) {
            if (!player.getPlayerId().equals(currentPlayerId)
                    && username.equalsIgnoreCase(player.getUsername())) {
                throw new IllegalArgumentException("username already exists: " + username);
            }
        }
    }

    private Player requireExistingPlayer(String playerId) {
        Player player = dataManager.getPlayerById(playerId);
        if (player == null) {
            throw new IllegalArgumentException("player ID does not exist: " + playerId);
        }
        return player;
    }

    private Team requireExistingTeam(String teamId) {
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            throw new IllegalArgumentException("team ID does not exist: " + teamId);
        }
        return team;
    }

    private Hero requireExistingHero(String heroId) {
        Hero hero = dataManager.getHeroById(heroId);
        if (hero == null) {
            throw new IllegalArgumentException("hero ID does not exist: " + heroId);
        }
        return hero;
    }

    private Equipment requireExistingEquipment(String equipmentId) {
        Equipment equipment = dataManager.getEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException(
                    "equipment ID does not exist: " + equipmentId);
        }
        return equipment;
    }

    private void requireAdmin(Person actor) {
        if (!isRegisteredAdmin(actor)) {
            throw new SecurityException("administrator permission required");
        }
    }

    private void requireAdminOrSelf(Person actor, String playerId) {
        if (actor == null) {
            throw new SecurityException("authenticated user required");
        }
        if (isRegisteredAdmin(actor)) {
            return;
        }
        Player registeredPlayer = dataManager.getPlayerById(playerId);
        if (!(actor instanceof Player)
                || actor.getRole() != Role.PLAYER
                || registeredPlayer != actor) {
            throw new SecurityException("players can only edit their own profile");
        }
    }

    private boolean isRegisteredAdmin(Person actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            return false;
        }
        for (Person admin : dataManager.getAllAdmins()) {
            if (admin == actor) {
                return true;
            }
        }
        return false;
    }

    private static void requireSameId(
            String expectedId, String actualId, String type) {
        if (!Objects.equals(expectedId, actualId)) {
            throw new IllegalArgumentException(type + " ID cannot be changed");
        }
    }

    private static String requireText(String value, String name) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.trim();
    }

    private static void requireNonNegative(int value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
    }

    private static void requirePercentage(double value, String name) {
        if (Double.isNaN(value) || Double.isInfinite(value)
                || value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException(name + " must be from 0 to 100");
        }
    }

    private static void validateReferences(
            List<String> ids, String type, IdChecker checker) {
        Set<String> uniqueIds = new HashSet<>();
        for (String id : ids) {
            if (isBlank(id)) {
                throw new IllegalArgumentException(type + " ID must not be blank");
            }
            if (!uniqueIds.add(id)) {
                throw new IllegalArgumentException("duplicate " + type + " ID: " + id);
            }
            if (!checker.exists(id)) {
                throw new IllegalArgumentException(type + " ID does not exist: " + id);
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @FunctionalInterface
    private interface IdChecker {
        boolean exists(String id);
    }
}
