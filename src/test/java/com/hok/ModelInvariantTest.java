package com.hok;

import com.hok.model.Admin;
import com.hok.model.MatchRecord;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.Team;
import com.hok.service.AccessControlService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;
import com.hok.util.PasswordHasher;

import java.lang.reflect.Method;
import java.util.Collections;

public final class ModelInvariantTest {
    private ModelInvariantTest() {
    }

    public static void main(String[] args) {
        testIdentityFieldsAreNotPubliclyMutable();
        testInconsistentWinRateIsRejected();
        System.out.println("ModelInvariantTest passed");
    }

    private static void testIdentityFieldsAreNotPubliclyMutable() {
        assertNoPublicMethod(Person.class, "setId");
        assertNoPublicMethod(Person.class, "setUsername");
        assertNoPublicMethod(Person.class, "setRole");
        assertNoPublicMethod(Player.class, "setPlayerId");
        assertNoPublicMethod(Team.class, "setTeamId");
        assertNoPublicMethod(MatchRecord.class, "setMatchId");
        assertNoPublicMethod(MatchRecord.class, "setPlayerHeroPickIds");
    }

    private static void testInconsistentWinRateIsRejected() {
        GameDataManager data = DataInitializer.createDefaultData();
        AccessControlService access = new AccessControlService(data);
        Admin admin = data.getAdminById("A001");
        Player invalid = new Player(
                "P900", "player900", PasswordHasher.hash("secret900"),
                "Invalid Rate", "P900", "", 1, 10, 5, 5, 40.0,
                Collections.emptyList());
        try {
            access.createPlayer(admin, invalid);
            throw new AssertionError(
                    "inconsistent player win rate should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void assertNoPublicMethod(
            Class<?> type, String methodName) {
        for (Method method : type.getMethods()) {
            if (methodName.equals(method.getName())) {
                throw new AssertionError(
                        type.getSimpleName() + " exposes " + methodName);
            }
        }
    }
}
