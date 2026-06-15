package com.hok.service;

import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.util.PasswordHasher;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class AccessControlService {
    private static final int MINIMUM_TEAM_COUNT = 3;
    private static final int MINIMUM_PLAYERS_PER_TEAM = 5;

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
        dataManager.refreshEquipmentUsageCounts();
    }

    public void updatePlayer(Person actor, String playerId, Player player) {
        requireAdmin(actor);
        Player existing = requireExistingPlayer(playerId);
        requireSameId(playerId, player == null ? null : player.getPlayerId(), "player");
        validatePlayer(player, playerId);
        validatePlayerTeamChange(existing, player);
        synchronizePlayerTeam(existing, player);
        dataManager.updatePlayer(playerId, player);
        dataManager.refreshEquipmentUsageCounts();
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
        ensurePlayerCanLeaveTeam(player);
        removePlayerFromTeam(player);
        dataManager.removePlayer(playerId);
        dataManager.refreshEquipmentUsageCounts();
    }

    public void createTeam(Person actor, Team team) {
        requireAdmin(actor);
        validateTeam(team);
        validatePlayersMovingToTeam(team);
        dataManager.addTeam(team.getTeamId(), team);
        synchronizeTeamMembers(null, team);
    }

    public void updateTeam(Person actor, String teamId, Team team) {
        requireAdmin(actor);
        Team existing = requireExistingTeam(teamId);
        requireSameId(teamId, team == null ? null : team.getTeamId(), "team");
        validateTeam(team);
        validatePlayersMovingToTeam(team);
        synchronizeTeamMembers(existing, team);
        dataManager.updateTeam(teamId, team);
    }

    public void deleteTeam(Person actor, String teamId) {
        requireAdmin(actor);
        Team team = requireExistingTeam(teamId);
        if (dataManager.getTeamCount() <= MINIMUM_TEAM_COUNT) {
            throw new IllegalArgumentException(
                    "at least " + MINIMUM_TEAM_COUNT + " teams are required");
        }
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
        validateExistingLoadoutsForHeroReplacement(heroId, hero);
        dataManager.updateHero(heroId, hero);
        replaceHeroReferences(heroId, hero);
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
        replaceEquipmentReferences(equipmentId, equipment);
    }

    public void deleteEquipment(Person actor, String equipmentId) {
        requireAdmin(actor);
        requireExistingEquipment(equipmentId);
        for (Player player : dataManager.getAllPlayers()) {
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                for (Equipment item : loadout.getEquipment()) {
                    if (equipmentId.equals(item.getEquipmentId())) {
                        throw new IllegalArgumentException(
                                "equipment is used by player: "
                                        + player.getPlayerId());
                    }
                }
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

    public void createMatchRecord(Person actor, MatchRecord matchRecord) {
        requireAdmin(actor);
        validateMatchRecord(matchRecord, null);
        dataManager.addMatchRecord(matchRecord);
    }

    public void updateMatchRecord(
            Person actor, String matchId, MatchRecord matchRecord) {
        requireAdmin(actor);
        requireExistingMatchRecord(matchId);
        requireSameId(matchId,
                matchRecord == null ? null : matchRecord.getMatchId(), "match");
        validateMatchRecord(matchRecord, matchId);
        dataManager.updateMatchRecord(matchId, matchRecord);
    }

    public void deleteMatchRecord(Person actor, String matchId) {
        requireAdmin(actor);
        requireExistingMatchRecord(matchId);
        dataManager.removeMatchRecord(matchId);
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
        if (!PasswordHasher.isValidHash(player.getPasswordHash())) {
            throw new IllegalArgumentException("password hash is invalid");
        }
        requireNonNegative(player.getLevel(), "level");
        requireNonNegative(player.getTotalMatches(), "total matches");
        requireNonNegative(player.getWins(), "wins");
        requireNonNegative(player.getLosses(), "losses");
        if (player.getWins() + player.getLosses() > player.getTotalMatches()) {
            throw new IllegalArgumentException(
                    "wins and losses must not exceed total matches");
        }
        requirePercentage(player.getWinRate(), "win rate");
        requireConsistentRate(player.getWins(), player.getTotalMatches(),
                player.getWinRate(), "player win rate");
        ensureUniqueUsername(player.getUsername(), currentPlayerId);

        if (!isBlank(player.getTeamId()) && !dataManager.hasTeam(player.getTeamId())) {
            throw new IllegalArgumentException(
                    "team ID does not exist: " + player.getTeamId());
        }
        validateHeroLoadouts(player.getHeroLoadouts());
        if (currentPlayerId != null) {
            for (MatchRecord match : dataManager.getAllMatchRecords()) {
                String historicalHeroId =
                        match.getPlayerHeroPickIds().get(currentPlayerId);
                if (historicalHeroId != null
                        && !player.getOwnedHeroIds().contains(historicalHeroId)) {
                    throw new IllegalArgumentException(
                            "player must retain hero used in match "
                                    + match.getMatchId() + ": "
                                    + historicalHeroId);
                }
            }
        }
    }

    private void validateTeam(Team team) {
        Objects.requireNonNull(team, "team must not be null");
        requireText(team.getTeamId(), "team ID");
        requireText(team.getName(), "team name");
        if (team.getMemberPlayerIds().size() < MINIMUM_PLAYERS_PER_TEAM) {
            throw new IllegalArgumentException(
                    "team must contain at least "
                            + MINIMUM_PLAYERS_PER_TEAM + " players");
        }
        requireNonNegative(team.getTotalMatches(), "total matches");
        requireNonNegative(team.getWins(), "wins");
        requireNonNegative(team.getLosses(), "losses");
        if (team.getWins() + team.getLosses() > team.getTotalMatches()) {
            throw new IllegalArgumentException(
                    "wins and losses must not exceed total matches");
        }
        requirePercentage(team.getWinRate(), "win rate");
        requireConsistentRate(team.getWins(), team.getTotalMatches(),
                team.getWinRate(), "team win rate");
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

    private void validateHeroLoadouts(List<PlayerHeroLoadout> loadouts) {
        Set<String> heroIds = new HashSet<>();
        for (PlayerHeroLoadout loadout : loadouts) {
            Objects.requireNonNull(loadout, "hero loadout must not be null");
            Hero hero = Objects.requireNonNull(
                    loadout.getHero(), "loadout hero must not be null");
            String heroId = requireText(hero.getHeroId(), "hero ID");
            Hero storedHero = dataManager.getHeroById(heroId);
            if (storedHero == null) {
                throw new IllegalArgumentException(
                        "hero ID does not exist: " + heroId);
            }
            if (storedHero != hero) {
                throw new IllegalArgumentException(
                        "hero loadout must reference the stored hero: " + heroId);
            }
            if (!heroIds.add(heroId)) {
                throw new IllegalArgumentException(
                        "duplicate hero ID: " + heroId);
            }

            Set<String> equipmentIds = new HashSet<>();
            for (Equipment item : loadout.getEquipment()) {
                Objects.requireNonNull(
                        item, "loadout equipment must not be null");
                String equipmentId = requireText(
                        item.getEquipmentId(), "equipment ID");
                Equipment storedItem =
                        dataManager.getEquipmentById(equipmentId);
                if (storedItem == null) {
                    throw new IllegalArgumentException(
                            "equipment ID does not exist: " + equipmentId);
                }
                if (storedItem != item) {
                    throw new IllegalArgumentException(
                            "hero loadout must reference stored equipment: "
                                    + equipmentId);
                }
                if (!equipmentIds.add(equipmentId)) {
                    throw new IllegalArgumentException(
                            "duplicate equipment ID: " + equipmentId);
                }
                if (!hero.getCompatibleEquipmentIds().contains(equipmentId)) {
                    throw new IllegalArgumentException(
                            "equipment " + equipmentId
                                    + " is not compatible with hero " + heroId);
                }
            }
        }
    }

    private void validateExistingLoadoutsForHeroReplacement(
            String heroId, Hero replacement) {
        for (Player player : dataManager.getAllPlayers()) {
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                if (!heroId.equals(loadout.getHero().getHeroId())) {
                    continue;
                }
                for (Equipment item : loadout.getEquipment()) {
                    if (!replacement.getCompatibleEquipmentIds()
                            .contains(item.getEquipmentId())) {
                        throw new IllegalArgumentException(
                                "replacement hero is not compatible with "
                                        + item.getEquipmentId()
                                        + " used by player "
                                        + player.getPlayerId());
                    }
                }
            }
        }
    }

    private void replaceHeroReferences(String heroId, Hero replacement) {
        for (Player player : dataManager.getAllPlayers()) {
            List<PlayerHeroLoadout> loadouts = new ArrayList<>();
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                Hero hero = heroId.equals(loadout.getHero().getHeroId())
                        ? replacement : loadout.getHero();
                loadouts.add(new PlayerHeroLoadout(
                        hero, loadout.getEquipment()));
            }
            player.setHeroLoadouts(loadouts);
        }
    }

    private void replaceEquipmentReferences(
            String equipmentId, Equipment replacement) {
        for (Player player : dataManager.getAllPlayers()) {
            List<PlayerHeroLoadout> loadouts = new ArrayList<>();
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                List<Equipment> items = new ArrayList<>();
                for (Equipment item : loadout.getEquipment()) {
                    items.add(equipmentId.equals(item.getEquipmentId())
                            ? replacement : item);
                }
                loadouts.add(new PlayerHeroLoadout(
                        loadout.getHero(), items));
            }
            player.setHeroLoadouts(loadouts);
        }
    }

    private void validateMatchRecord(
            MatchRecord match, String currentMatchId) {
        Objects.requireNonNull(match, "match record must not be null");
        requireText(match.getMatchId(), "match ID");
        if (currentMatchId == null
                && dataManager.getMatchRecordById(match.getMatchId()) != null) {
            throw new IllegalArgumentException(
                    "match ID already exists: " + match.getMatchId());
        }
        Objects.requireNonNull(match.getMatchDate(),
                "match date must not be null");
        String teamAId = requireText(match.getTeamAId(), "team A ID");
        String teamBId = requireText(match.getTeamBId(), "team B ID");
        if (teamAId.equals(teamBId)) {
            throw new IllegalArgumentException("match teams must be different");
        }
        requireExistingTeam(teamAId);
        requireExistingTeam(teamBId);
        MatchResult result = Objects.requireNonNull(
                match.getResult(), "match result must not be null");
        boolean hasWinner = !isBlank(match.getWinnerTeamId());
        if (result == MatchResult.WIN || result == MatchResult.LOSS) {
            if (!hasWinner) {
                throw new IllegalArgumentException(
                        "completed match must specify a winner");
            }
        } else if (hasWinner) {
            throw new IllegalArgumentException(
                    "drawn or cancelled match must not specify a winner");
        }
        if (hasWinner
                && !teamAId.equals(match.getWinnerTeamId())
                && !teamBId.equals(match.getWinnerTeamId())) {
            throw new IllegalArgumentException(
                    "match winner must be a participating team");
        }

        Map<String, String> picks = match.getPlayerHeroPickIds();
        Map<String, String> playerTeams = match.getPlayerTeamIds();
        if (picks.isEmpty() && result == MatchResult.CANCELLED
                && playerTeams.isEmpty()) {
            return;
        }
        if (picks.isEmpty() || !picks.keySet().equals(playerTeams.keySet())) {
            throw new IllegalArgumentException(
                    "every match player must have both a hero and a team");
        }
        int teamACount = 0;
        int teamBCount = 0;
        for (Map.Entry<String, String> pick : picks.entrySet()) {
            Player player = requireExistingPlayer(pick.getKey());
            Hero hero = requireExistingHero(pick.getValue());
            String historicalTeamId = playerTeams.get(pick.getKey());
            if (teamAId.equals(historicalTeamId)) {
                teamACount++;
            } else if (teamBId.equals(historicalTeamId)) {
                teamBCount++;
            } else {
                throw new IllegalArgumentException(
                        "match player must belong to a participating team: "
                                + player.getPlayerId());
            }
            MatchRecord existing = currentMatchId == null
                    ? null : dataManager.getMatchRecordById(currentMatchId);
            boolean preservedHistoricalTeam = existing != null
                    && historicalTeamId.equals(
                    existing.getPlayerTeamIds().get(player.getPlayerId()));
            if (!historicalTeamId.equals(player.getTeamId())
                    && !preservedHistoricalTeam) {
                throw new IllegalArgumentException(
                        "player is not currently assigned to match team: "
                                + player.getPlayerId());
            }
            if (!player.getOwnedHeroIds().contains(hero.getHeroId())) {
                throw new IllegalArgumentException(
                        "player does not own selected hero: "
                                + player.getPlayerId());
            }
        }
        if (teamACount == 0 || teamACount != teamBCount) {
            throw new IllegalArgumentException(
                    "both match teams must have the same non-zero player count");
        }
    }

    private void validatePlayerTeamChange(
            Player existing, Player replacement) {
        if (!Objects.equals(existing.getTeamId(), replacement.getTeamId())) {
            ensurePlayerCanLeaveTeam(existing);
        }
    }

    private void ensurePlayerCanLeaveTeam(Player player) {
        if (isBlank(player.getTeamId())) {
            return;
        }
        Team team = dataManager.getTeamById(player.getTeamId());
        if (team != null
                && team.getMemberPlayerIds().contains(player.getPlayerId())
                && team.getMemberPlayerIds().size()
                <= MINIMUM_PLAYERS_PER_TEAM) {
            throw new IllegalArgumentException(
                    "team " + team.getTeamId() + " must retain at least "
                            + MINIMUM_PLAYERS_PER_TEAM + " players");
        }
    }

    private void validatePlayersMovingToTeam(Team targetTeam) {
        Map<String, Integer> leavingByTeam = new java.util.HashMap<>();
        for (String playerId : targetTeam.getMemberPlayerIds()) {
            Player player = dataManager.getPlayerById(playerId);
            if (!isBlank(player.getTeamId())
                    && !targetTeam.getTeamId().equals(player.getTeamId())) {
                leavingByTeam.merge(player.getTeamId(), 1, Integer::sum);
            }
        }
        for (Map.Entry<String, Integer> entry : leavingByTeam.entrySet()) {
            Team source = dataManager.getTeamById(entry.getKey());
            if (source != null
                    && source.getMemberPlayerIds().size() - entry.getValue()
                    < MINIMUM_PLAYERS_PER_TEAM) {
                throw new IllegalArgumentException(
                        "team " + source.getTeamId() + " must retain at least "
                                + MINIMUM_PLAYERS_PER_TEAM + " players");
            }
        }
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

    private MatchRecord requireExistingMatchRecord(String matchId) {
        MatchRecord matchRecord = dataManager.getMatchRecordById(matchId);
        if (matchRecord == null) {
            throw new IllegalArgumentException(
                    "match ID does not exist: " + matchId);
        }
        return matchRecord;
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

    private static void requireConsistentRate(
            int wins, int totalMatches, double value, String name) {
        double expected = totalMatches == 0
                ? 0.0
                : Math.round((wins * 1000.0) / totalMatches) / 10.0;
        if (Double.compare(expected, value) != 0) {
            throw new IllegalArgumentException(
                    name + " must equal wins divided by total matches");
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
