# Manual Debugging Plan

## Test Scope

1. Admin login
2. Player login
3. Player information query
4. Team information query
5. Hero detail query
6. Equipment usage ranking
7. Player leaderboard
8. Match history query
9. Administrator create, update, and delete operations
10. Data saving and reloading

## Test Data

| Data Type | Test Value |
| --- | --- |
| Administrator account | `admin` / `admin123` |
| Player | `P001` |
| Team | `T001` |
| Hero | `Arthur` |
| Equipment | `Guardian Armor` |
| Match | `M001` |

## Expected Results

1. Correct accounts can log in and incorrect accounts cannot log in.
2. An administrator can enter the management menus.
3. A player can only view public information and their own information.
4. A player query shows the player's team, level, win rate, owned heroes, and
   the equipment assigned to each hero.
5. A team query shows members, average level, total matches, win rate, and the
   top player.
6. A hero query shows type, base statistics, compatible equipment, and players
   who own the hero.
7. Equipment statistics are sorted correctly by usage count or score.
8. Player rankings are sorted correctly by win rate, level, and match count.
9. An unknown ID or name does not crash the program and produces a not-found
   message.
10. Saved data remains available after the application is restarted.

## Main Risks

1. A query for a missing player, hero, or team may cause a null-pointer
   exception.
2. Deleting a hero or equipment item may leave stale references in player
   records.
3. A player may incorrectly gain access to administrator functions.
4. A leaderboard may use the wrong ascending or descending order.
5. Damaged CSV data may crash the application during loading.
6. Letters, spaces, or empty input may cause menu failures.
7. Recent-N match history, win/loss statistics, or hero pick rates may be
   inaccurate.
8. A default team may contain fewer than five players.

## Debugging Order

### Step 1 - Start the Application

Run `Main.java` and confirm that the application starts normally.

### Step 2 - Test Login

Test administrator login, player login, and an incorrect password.

### Step 3 - Test Queries

Test player, team, hero, and equipment queries in order.

### Step 4 - Test Leaderboards

Test rankings by win rate, level, and total match count.

### Step 5 - Test Match History

Test the match records of a player and a team.

### Step 6 - Test Administrator Data Management

Test creating, updating, and deleting players, heroes, equipment, and teams.

### Step 7 - Test Invalid Input

Enter unknown IDs, empty input, and invalid numbers, and observe whether the
application remains stable.

### Step 8 - Test File Saving and Loading

Exit and restart the application, then confirm that modified data was not lost.

### Step 9 - Run Final Regression

Repeat the core menu workflow and confirm that earlier operations did not break
other functions.
