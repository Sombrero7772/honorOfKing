package com.hok;

import com.hok.model.Admin;
import com.hok.model.Equipment;
import com.hok.model.EquipmentType;
import com.hok.model.Hero;
import com.hok.model.HeroType;
import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Team;
import com.hok.service.AccessControlService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;
import com.hok.util.PasswordHasher;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AccessControlServiceTest {
    private AccessControlServiceTest() {
    }

    public static void main(String[] args) {
        testAdministratorDataManagement();
        testMatchRecordManagement();
        testPlayerProfilePermissions();
        testValidationAndDeniedAccess();
        System.out.println("AccessControlServiceTest passed");
    }

    private static void testAdministratorDataManagement() {
        GameDataManager data = DataInitializer.createDefaultData();
        AccessControlService access = new AccessControlService(data);
        Admin admin = data.getAdminById("A001");

        Equipment equipment = new Equipment("E900", "Test Blade",
                EquipmentType.ATTACK, 10, 0, 0, 0, 0, 0);
        access.createEquipment(admin, equipment);
        access.updateEquipment(admin, "E900", new Equipment(
                "E900", "Updated Blade", EquipmentType.ATTACK,
                20, 0, 0, 0, 0, 1));
        check("Updated Blade".equals(data.getEquipmentById("E900").getName()),
                "administrator should update equipment");
        access.deleteEquipment(admin, "E900");
        check(!data.hasEquipment("E900"),
                "administrator should delete unreferenced equipment");

        Hero hero = new Hero("H900", "Test Hero", HeroType.WARRIOR,
                1000, 100, 100, 2, Collections.emptyList());
        access.createHero(admin, hero);
        access.updateHero(admin, "H900", new Hero(
                "H900", "Updated Hero", HeroType.TANK,
                1200, 90, 150, 3, Collections.emptyList()));
        check("Updated Hero".equals(data.getHeroById("H900").getName()),
                "administrator should update heroes");
        access.deleteHero(admin, "H900");
        check(!data.hasHero("H900"),
                "administrator should delete unreferenced heroes");

        for (int index = 1; index <= 5; index++) {
            String playerId = "P90" + index;
            access.createPlayer(admin, new Player(
                    playerId, "player90" + index,
                    PasswordHasher.hash("secret90" + index),
                    "Test Player " + index, playerId, "",
                    1, 0, 0, 0, 0.0, Collections.emptyList()));
        }
        Team team = new Team("T900", "Test Team",
                Arrays.asList("P901", "P902", "P903", "P904", "P905"),
                0, 0, 0, 0.0);
        access.createTeam(admin, team);
        access.updateTeam(admin, "T900", new Team(
                "T900", "Updated Team",
                Arrays.asList("P901", "P902", "P903", "P904", "P905"),
                0, 0, 0, 0.0));
        check("Updated Team".equals(data.getTeamById("T900").getName()),
                "administrator should update teams");
        access.deleteTeam(admin, "T900");
        check(!data.hasTeam("T900"),
                "administrator should delete unreferenced teams");
        for (int index = 1; index <= 5; index++) {
            access.deletePlayer(admin, "P90" + index);
        }

        Player player = new Player("P900", "player900",
                PasswordHasher.hash("secret900"), "Test Player",
                "P900", "", 1, 0, 0, 0, 0.0,
                Collections.emptyList());
        access.createPlayer(admin, player);
        access.updatePlayer(admin, "P900", new Player(
                "P900", "player900", player.getPasswordHash(), "Updated Player",
                "P900", "", 2, 0, 0, 0, 0.0,
                Collections.emptyList()));
        check("Updated Player".equals(data.getPlayerById("P900").getDisplayName()),
                "administrator should update players");
        access.deletePlayer(admin, "P900");
        check(!data.hasPlayer("P900"),
                "administrator should delete unreferenced players");
    }

    private static void testMatchRecordManagement() {
        GameDataManager data = DataInitializer.createDefaultData();
        AccessControlService access = new AccessControlService(data);
        Admin admin = data.getAdminById("A001");

        Map<String, String> picks = new LinkedHashMap<>();
        picks.put("P001", "H001");
        picks.put("P006", "H001");
        Map<String, String> playerTeams = new LinkedHashMap<>();
        playerTeams.put("P001", "T001");
        playerTeams.put("P006", "T002");
        MatchRecord match = new MatchRecord(
                "M900", LocalDate.of(2026, 6, 15),
                "T001", "T002", "T001", MatchResult.WIN,
                picks, playerTeams);

        access.createMatchRecord(admin, match);
        check(data.getMatchRecordById("M900") == match,
                "administrator should create match records");

        MatchRecord replacement = new MatchRecord(
                "M900", LocalDate.of(2026, 6, 16),
                "T001", "T002", "", MatchResult.DRAW,
                picks, playerTeams);
        access.updateMatchRecord(admin, "M900", replacement);
        check(data.getMatchRecordById("M900").getResult() == MatchResult.DRAW,
                "administrator should update match records");

        access.deleteMatchRecord(admin, "M900");
        check(data.getMatchRecordById("M900") == null,
                "administrator should delete match records");

        Map<String, String> invalidPicks = new LinkedHashMap<>();
        invalidPicks.put("P001", "H015");
        invalidPicks.put("P006", "H001");
        expectIllegal(() -> access.createMatchRecord(admin, new MatchRecord(
                "M901", LocalDate.of(2026, 6, 15),
                "T001", "T002", "T001", MatchResult.WIN,
                invalidPicks, playerTeams)));
    }

    private static void testPlayerProfilePermissions() {
        GameDataManager data = DataInitializer.createDefaultData();
        AccessControlService access = new AccessControlService(data);
        Player player = data.getPlayerById("P001");

        access.updatePlayerDisplayName(player, "P001", "New SkyBlade");
        check("New SkyBlade".equals(player.getDisplayName()),
                "player should update their own display name");

        access.changeOwnPassword(player, "player123", "newpass123");
        check(PasswordHasher.verify("newpass123", player.getPasswordHash()),
                "player should update their own password");

        expectSecurity(() -> access.updatePlayerDisplayName(
                player, "P002", "Not Allowed"));
    }

    private static void testValidationAndDeniedAccess() {
        GameDataManager data = DataInitializer.createDefaultData();
        AccessControlService access = new AccessControlService(data);
        Admin admin = data.getAdminById("A001");
        Player player = data.getPlayerById("P001");

        expectSecurity(() -> access.createEquipment(player, new Equipment(
                "E900", "Denied", EquipmentType.ATTACK,
                1, 0, 0, 0, 0, 0)));

        Admin unregisteredAdmin = new Admin(
                "A999", "fake-admin", PasswordHasher.hash("fakepass"),
                "Forged Admin", "SUPER");
        expectSecurity(() -> access.createEquipment(unregisteredAdmin, new Equipment(
                "E901", "Forged Admin", EquipmentType.ATTACK,
                1, 0, 0, 0, 0, 0)));

        expectIllegal(() -> access.createTeam(admin, new Team(
                "T001", "Duplicate", Collections.emptyList(),
                0, 0, 0, 0.0)));

        expectIllegal(() -> access.createHero(admin, new Hero(
                "H900", "Invalid Hero", HeroType.MAGE,
                1000, 100, 50, 3, Collections.singletonList("E999"))));

        expectIllegal(() -> access.createPlayer(admin, new Player(
                "P900", "player900", PasswordHasher.hash("secret900"),
                "Invalid Loadout", "P900", "", 1, 0, 0, 0, 0.0,
                Collections.singletonList(new PlayerHeroLoadout(
                        data.getHeroById("H001"),
                        Collections.singletonList(
                                data.getEquipmentById("E001")))))));

        expectIllegal(() -> access.createTeam(admin, new Team(
                "T900", "Invalid Rate", Collections.emptyList(),
                0, 0, 0, Double.NaN)));

        expectIllegal(() -> access.createTeam(admin, new Team(
                "T901", "Too Small", Collections.singletonList("P001"),
                0, 0, 0, 0.0)));

        expectIllegal(() -> access.createPlayer(admin, new Player(
                "P902", "player902", PasswordHasher.hash("secret902"),
                "Bad Rate", "P902", "", 1, 10, 5, 5, 40.0,
                Collections.emptyList())));

        Player existing = data.getPlayerById("P001");
        expectIllegal(() -> access.updatePlayer(admin, "P001", new Player(
                existing.getId(), existing.getUsername(),
                existing.getPasswordHash(), existing.getDisplayName(),
                existing.getPlayerId(), "", existing.getLevel(),
                existing.getTotalMatches(), existing.getWins(),
                existing.getLosses(), existing.getWinRate(),
                existing.getHeroLoadouts())));
    }

    private static void expectSecurity(Action action) {
        try {
            action.run();
            throw new AssertionError("expected SecurityException");
        } catch (SecurityException expected) {
            // Expected.
        }
    }

    private static void expectIllegal(Action action) {
        try {
            action.run();
            throw new AssertionError("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface Action {
        void run();
    }
}
