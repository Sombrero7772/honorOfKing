# Manual Debugging Results

## Environment

- Date: June 16, 2026
- Java: Eclipse Temurin JDK 17.0.19
- Branch: `Fix`
- Data directory: `manual-data`
- Test method: Manual console operation

## Results

| ID | Function | Manual Input or Action | Actual Result | Status |
| --- | --- | --- | --- | --- |
| MD-01 | Invalid login | Login with `Arthur / 4231` | The system displayed `Invalid username or password.` and returned to the login menu without crashing. | Pass |
| MD-02 | Administrator login | Login with `admin / admin123` | The administrator account logged in and displayed the Administrator Menu. | Pass |
| MD-03 | Player login and menu permissions | Login with `player01 / player123` | The player account logged in and displayed the Player Menu without administrator management options. | Pass |
| MD-04 | Player leaderboard | Select win-rate ranking | All 15 players were displayed in descending win-rate order, with `P007` ranked first at `68.80`. | Pass |
| MD-05 | Player query | Search for `P001` | The result displayed team, level, match count, win rate, three owned heroes, and separate equipment for every hero. | Pass |
| MD-06 | Team query | Search for `T001` | The result displayed team members, average level, total matches, win rate, and top player. | Pass |
| MD-07 | Hero query | Search for `Arthur` | The result displayed hero type, base statistics, compatible equipment, and players who own the hero. | Pass |
| MD-08 | Equipment query and ranking | Display usage ranking, then search for `Guardian Armor` | The usage ranking was displayed in descending order and the equipment details were found. | Pass |
| MD-09 | Player match history | Search match history for `P001` | The result displayed match dates, opponents, results, selected hero, and hero picks. | Pass |
| MD-10 | Team match history | Search match history for `T001` | The result displayed match dates, opponents, results, and hero picks. | Pass |
| MD-11 | Administrator equipment CRUD | Create `E900`, rename it, delete it, then query it | Create, update, and delete operations succeeded; the deleted equipment was no longer found. | Pass |
| MD-12 | File persistence | Create `E901`, exit, restart with the same data directory, and query `E901` | The saved equipment was still available after restarting the application. | Pass |

## Confirmed Defects or Missing Requirements

### MD-D01 - Match History Cannot Limit Results

- **Observation:** Player and team match histories display all matching records.
- **Expected Requirement:** The user should be able to request the most recent
  `N` matches.
- **Status:** Not implemented.

### MD-D02 - Match Statistics Are Incomplete

- **Observation:** Individual match details are displayed.
- **Expected Requirement:** The history view should also provide a win/loss
  summary and hero pick rate.
- **Status:** Not implemented.

### MD-D03 - Leaderboard Cannot Limit Results

- **Observation:** The leaderboard displays all 15 players.
- **Expected Requirement:** The user should be able to request the top `X`
  players.
- **Status:** Not implemented.

## Conclusion

The manually tested login, role menus, player/team/hero/equipment queries,
rankings, match history, administrator equipment management, and file
persistence workflows operated without crashes. Three requirement gaps were
confirmed and should be handled in later focused fixes.
