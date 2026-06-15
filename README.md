# Honor of Kings Information Management System

A Java 17 console application for managing Honor of Kings players, teams,
heroes, equipment, and match records.

## Features

- Administrator and player authentication with PBKDF2 password hashes.
- Player, team, hero, equipment, and match-history queries.
- Player rankings by win rate, level, match count, and custom score.
- Equipment usage rankings derived from player hero loadouts.
- Administrator CRUD operations for all game-data categories.
- Player self-service display-name and password changes.
- CSV persistence with validation, backup, and directory-level replacement.

## Requirements

- JDK 17 or later.
- Maven 3.8 or later is optional.

## Build

Using Maven:

```bash
mvn clean package
```

Using the JDK directly in PowerShell:

```powershell
$files = Get-ChildItem src/main/java -Recurse -Filter *.java
javac -encoding UTF-8 -d build/classes $files.FullName
```

## Run

After Maven compilation:

```bash
java -cp target/classes com.hok.Main
```

After direct JDK compilation:

```powershell
java -cp build/classes com.hok.Main
```

The application creates a `data` directory on first startup. Override its
location with:

```bash
java -Dhok.data.dir=custom-data -cp target/classes com.hok.Main
```

## Default Accounts

| Role | Username | Password |
| --- | --- | --- |
| Administrator | `admin` | `admin123` |
| Administrator | `operator` | `operator123` |
| Player example | `player01` | `player123` |

## Tests

Tests are self-contained Java classes with `main` methods. Compile main and test
sources, then run every `*Test` class:

```powershell
$files = Get-ChildItem src/main/java,src/test/java -Recurse -Filter *.java
javac -Xlint:all -encoding UTF-8 -d build/test-classes $files.FullName
Get-ChildItem src/test/java/com/hok -Filter *Test.java |
    Sort-Object Name |
    ForEach-Object {
        java -cp build/test-classes ("com.hok." + $_.BaseName)
        if ($LASTEXITCODE -ne 0) { throw "$($_.BaseName) failed" }
    }
```

## Project Structure

- `src/main/java/com/hok/model`: domain models and enums.
- `src/main/java/com/hok/service`: search, ranking, permissions, and storage.
- `src/main/java/com/hok/util`: input, hashing, and default data.
- `src/test/java/com/hok`: automated regression tests.
- `docs`: plan, design notes, and test cases.
- `ai`: prompts, agent log, and reflection.
