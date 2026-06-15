package com.hok;

import com.hok.model.Person;
import com.hok.model.Role;
import com.hok.service.AuthenticationService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;
import com.hok.util.PasswordHasher;

import java.util.Optional;

public final class CoreServicesTest {
    private CoreServicesTest() {
    }

    public static void main(String[] args) {
        testPasswordHasher();
        testAuthentication();
        testSearchableModels();
        System.out.println("CoreServicesTest passed");
    }

    private static void testPasswordHasher() {
        String firstHash = PasswordHasher.hash("secret");
        String secondHash = PasswordHasher.hash("secret");

        check(!firstHash.equals(secondHash), "hashes should use different salts");
        check(PasswordHasher.verify("secret", firstHash), "correct password should verify");
        check(!PasswordHasher.verify("wrong", firstHash), "wrong password should fail");
        check(!PasswordHasher.verify("secret", "invalid"), "invalid hash should fail");
    }

    private static void testAuthentication() {
        GameDataManager dataManager = DataInitializer.createDefaultData();
        AuthenticationService authenticationService =
                new AuthenticationService(dataManager);

        Optional<Person> admin =
                authenticationService.authenticate("admin", "admin123");
        check(admin.isPresent(), "admin login should succeed");
        check(admin.get().getRole() == Role.ADMIN, "admin role should be returned");

        Optional<Person> player =
                authenticationService.authenticate("PLAYER01", "player123");
        check(player.isPresent(), "player login should be case insensitive");
        check(player.get().getRole() == Role.PLAYER, "player role should be returned");

        check(!authenticationService.authenticate("admin", "wrong").isPresent(),
                "wrong password should fail");
        check(!authenticationService.authenticate("unknown", "player123").isPresent(),
                "unknown username should fail");
    }

    private static void testSearchableModels() {
        GameDataManager dataManager = DataInitializer.createDefaultData();

        check(dataManager.getPlayerById("P001").matches("sky"),
                "player should match display name");
        check(dataManager.getPlayerById("P001").matches("p001"),
                "player should match player ID");
        check(dataManager.getTeamById("T001").matches("dragon"),
                "team should match name");
        check(dataManager.getHeroById("H002").matches("ANGELA"),
                "hero search should be case insensitive");
        check(dataManager.getEquipmentById("E001").matches("shadow"),
                "equipment should match name");
        check(!dataManager.getHeroById("H002").matches(""),
                "blank search should not match");
        check(dataManager.getPlayerById("P001").getHeroLoadouts().size() == 3,
                "default players should keep one loadout per owned hero");
        check(dataManager.getPlayerById("P001").getHeroLoadouts().get(0)
                        .getEquipment().size() == 2,
                "each default hero loadout should keep its equipment");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
