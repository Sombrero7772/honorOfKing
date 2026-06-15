package com.hok;

import com.hok.service.FileStorageService;
import com.hok.service.FileStorageService.Reason;
import com.hok.service.FileStorageService.StorageException;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileStorageServiceTest {
    private FileStorageServiceTest() {
    }

    public static void main(String[] args) throws Exception {
        testRoundTrip();
        testMissingData();
        testCorruptData();
        testInvalidRelationships();
        testWriteFailure();
        testBackup();
        System.out.println("FileStorageServiceTest passed");
    }

    private static void testRoundTrip() throws IOException {
        Path directory = Files.createTempDirectory("hok-storage-roundtrip")
                .resolve("data");
        FileStorageService storage = new FileStorageService(directory);
        GameDataManager original = DataInitializer.createDefaultData();
        String specialName = "Name, \"quoted\"\nsecond line";
        original.getPlayerById("P001").setDisplayName(specialName);

        storage.save(original);
        GameDataManager loaded = storage.load();

        check(loaded.getAdminCount() == original.getAdminCount(),
                "administrator count should survive a round trip");
        check(loaded.getPlayerCount() == original.getPlayerCount(),
                "player count should survive a round trip");
        check(loaded.getTeamCount() == original.getTeamCount(),
                "team count should survive a round trip");
        check(loaded.getHeroCount() == original.getHeroCount(),
                "hero count should survive a round trip");
        check(loaded.getEquipmentCount() == original.getEquipmentCount(),
                "equipment count should survive a round trip");
        check(loaded.getMatchRecordCount() == original.getMatchRecordCount(),
                "match count should survive a round trip");
        check(specialName.equals(loaded.getPlayerById("P001").getDisplayName()),
                "CSV escaping should preserve special characters");
        check(original.getAdminById("A001").getPasswordHash().equals(
                        loaded.getAdminById("A001").getPasswordHash()),
                "password hashes should be preserved");
        check(loaded.getAllMatchRecords().get(0).getPlayerHeroPickIds()
                        .equals(original.getAllMatchRecords().get(0)
                                .getPlayerHeroPickIds()),
                "match picks should be preserved");
        check(loaded.getAllMatchRecords().get(0).getPlayerTeamIds()
                        .equals(original.getAllMatchRecords().get(0)
                                .getPlayerTeamIds()),
                "historical match teams should be preserved");
        check(loaded.getPlayerById("P001").getHeroLoadouts().get(0).getHero()
                        == loaded.getHeroById("H001"),
                "loaded player loadouts should reference loaded hero objects");
        check(loaded.getPlayerById("P001").getHeroLoadouts().get(0)
                        .getEquipment().get(0)
                        == loaded.getEquipmentById("E008"),
                "loaded hero equipment should reference loaded equipment objects");
    }

    private static void testMissingData() throws IOException {
        Path directory = Files.createTempDirectory("hok-storage-missing")
                .resolve("data");
        expectReason(new FileStorageService(directory), Reason.MISSING_DATA);

        Files.createDirectories(directory);
        Files.write(directory.resolve("admins.csv"),
                "id\n".getBytes(StandardCharsets.UTF_8));
        FileStorageService partialStorage = new FileStorageService(directory);
        check(partialStorage.hasAnyStoredData(),
                "partial storage should be detected");
        expectReason(partialStorage, Reason.MISSING_DATA);
    }

    private static void testCorruptData() throws IOException {
        Path directory = Files.createTempDirectory("hok-storage-corrupt")
                .resolve("data");
        FileStorageService storage = new FileStorageService(directory);
        storage.save(DataInitializer.createDefaultData());
        Files.write(directory.resolve("players.csv"),
                "bad,header\n".getBytes(StandardCharsets.UTF_8));

        expectReason(storage, Reason.INVALID_DATA);
    }

    private static void testWriteFailure() throws IOException {
        Path file = Files.createTempFile("hok-storage-file", ".tmp");
        FileStorageService storage = new FileStorageService(file.resolve("data"));
        try {
            storage.save(DataInitializer.createDefaultData());
            throw new AssertionError("expected an I/O storage error");
        } catch (StorageException exception) {
            check(exception.getReason() == Reason.IO_ERROR,
                    "write failure should be classified as an I/O error");
        }
    }

    private static void testInvalidRelationships() throws IOException {
        Path directory = Files.createTempDirectory("hok-storage-invalid")
                .resolve("data");
        FileStorageService storage = new FileStorageService(directory);

        GameDataManager invalidHash = DataInitializer.createDefaultData();
        invalidHash.getAdminById("A001").setPasswordHash("broken");
        expectSaveReason(storage, invalidHash, Reason.INVALID_DATA);

        GameDataManager smallTeam = DataInitializer.createDefaultData();
        smallTeam.getTeamById("T001").setMemberPlayerIds(
                java.util.Arrays.asList("P001", "P002", "P003", "P004"));
        expectSaveReason(storage, smallTeam, Reason.INVALID_DATA);

        GameDataManager inconsistentRate = DataInitializer.createDefaultData();
        inconsistentRate.getPlayerById("P001").setDisplayName("Bad Rate");
        com.hok.model.Player source =
                inconsistentRate.getPlayerById("P001");
        inconsistentRate.updatePlayer("P001", new com.hok.model.Player(
                source.getId(), source.getUsername(), source.getPasswordHash(),
                source.getDisplayName(), source.getPlayerId(),
                source.getTeamId(), source.getLevel(),
                source.getTotalMatches(), source.getWins(),
                source.getLosses(), 1.0, source.getHeroLoadouts()));
        expectSaveReason(storage, inconsistentRate, Reason.INVALID_DATA);
    }

    private static void testBackup() throws IOException {
        Path directory = Files.createTempDirectory("hok-storage-backup")
                .resolve("data");
        FileStorageService storage = new FileStorageService(directory);
        storage.save(DataInitializer.createDefaultData());

        Path backup = storage.backupExistingData();
        check(backup != null && Files.isDirectory(backup),
                "backup directory should be created");
        check(!Files.exists(directory),
                "original directory should be moved to the backup");
    }

    private static void expectReason(
            FileStorageService storage, Reason expectedReason) {
        try {
            storage.load();
            throw new AssertionError("expected storage error: " + expectedReason);
        } catch (StorageException exception) {
            check(exception.getReason() == expectedReason,
                    "unexpected storage error reason");
        }
    }

    private static void expectSaveReason(
            FileStorageService storage, GameDataManager data,
            Reason expectedReason) {
        try {
            storage.save(data);
            throw new AssertionError(
                    "expected storage error: " + expectedReason);
        } catch (StorageException exception) {
            check(exception.getReason() == expectedReason,
                    "unexpected save error reason");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
