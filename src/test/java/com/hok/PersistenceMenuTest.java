package com.hok;

import com.hok.service.FileStorageService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PersistenceMenuTest {
    private PersistenceMenuTest() {
    }

    public static void main(String[] args) throws Exception {
        Path dataDirectory = Files.createTempDirectory("hok-menu-persistence")
                .resolve("data");

        run("0\n", dataDirectory);
        GameDataManager initial = new FileStorageService(dataDirectory).load();
        check(initial.getPlayerCount() == 13,
                "first startup should save the default data");

        String commands = String.join("\n",
                "1",
                "player01",
                "player123",
                "6",
                "Persistent Name",
                "",
                "0",
                "0") + "\n";
        run(commands, dataDirectory);

        GameDataManager saved = new FileStorageService(dataDirectory).load();
        check("Persistent Name".equals(
                        saved.getPlayerById("P001").getDisplayName()),
                "successful profile changes should be saved immediately");

        testCorruptDataRecovery();
        System.out.println("PersistenceMenuTest passed");
    }

    private static void testCorruptDataRecovery() throws Exception {
        Path parent = Files.createTempDirectory("hok-menu-recovery");
        Path dataDirectory = parent.resolve("data");
        FileStorageService storage = new FileStorageService(dataDirectory);
        storage.save(DataInitializer.createDefaultData());
        Files.write(dataDirectory.resolve("players.csv"),
                "invalid\n".getBytes(StandardCharsets.UTF_8));

        String output = run("0\n", dataDirectory);
        check(output.contains("Saved data is invalid:"),
                "startup should report corrupt saved data");
        check(output.contains("Existing stored data was backed up to"),
                "corrupt data should be backed up before recovery");

        GameDataManager recovered = storage.load();
        check(recovered.getPlayerCount() == 13,
                "startup should restore valid default data after corruption");
    }

    private static String run(String commands, Path dataDirectory) {
        ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
        Main.run(
                new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(outputBytes),
                dataDirectory);
        return new String(outputBytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
