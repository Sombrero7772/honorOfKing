package com.hok;

import com.hok.model.Admin;
import com.hok.model.Equipment;
import com.hok.model.EquipmentType;
import com.hok.model.Hero;
import com.hok.model.HeroType;
import com.hok.model.Player;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.service.AccessControlService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;
import com.hok.util.PasswordHasher;

import java.util.Collections;

public final class AccessControlServiceTest {
    private AccessControlServiceTest() {
    }

    public static void main(String[] args) {
        testAdministratorDataManagement();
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

        Team team = new Team("T900", "Test Team", Collections.emptyList(),
                0, 0, 0, 0.0);
        access.createTeam(admin, team);
        access.updateTeam(admin, "T900", new Team(
                "T900", "Updated Team", Collections.emptyList(),
                0, 0, 0, 0.0));
        check("Updated Team".equals(data.getTeamById("T900").getName()),
                "administrator should update teams");
        access.deleteTeam(admin, "T900");
        check(!data.hasTeam("T900"),
                "administrator should delete unreferenced teams");

        Player player = new Player("P900", "player900",
                PasswordHasher.hash("secret900"), "Test Player",
                "P900", "", 1, 0, 0, 0, 0.0,
                Collections.emptyList(), Collections.emptyList());
        access.createPlayer(admin, player);
        access.updatePlayer(admin, "P900", new Player(
                "P900", "player900", player.getPasswordHash(), "Updated Player",
                "P900", "", 2, 0, 0, 0, 0.0,
                Collections.emptyList(), Collections.emptyList()));
        check("Updated Player".equals(data.getPlayerById("P900").getDisplayName()),
                "administrator should update players");
        access.deletePlayer(admin, "P900");
        check(!data.hasPlayer("P900"),
                "administrator should delete unreferenced players");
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

        player.setRole(Role.ADMIN);
        expectSecurity(() -> access.createEquipment(player, new Equipment(
                "E901", "Forged Admin", EquipmentType.ATTACK,
                1, 0, 0, 0, 0, 0)));

        expectIllegal(() -> access.createTeam(admin, new Team(
                "T001", "Duplicate", Collections.emptyList(),
                0, 0, 0, 0.0)));

        expectIllegal(() -> access.createHero(admin, new Hero(
                "H900", "Invalid Hero", HeroType.MAGE,
                1000, 100, 50, 3, Collections.singletonList("E999"))));

        expectIllegal(() -> access.createTeam(admin, new Team(
                "T900", "Invalid Rate", Collections.emptyList(),
                0, 0, 0, Double.NaN)));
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
