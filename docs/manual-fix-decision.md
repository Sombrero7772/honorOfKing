# Match History and Leaderboard Improvement Plan

## 1. Problems to Resolve

### Problem 1 - Recent N Matches

**Current behavior:** The system displays all match records.

**Problem:** The user cannot query the most recent N matches as required by the
course specification.

### Problem 2 - Win/Loss Summary and Hero Pick Rate

**Current behavior:** The system displays individual match records only.

**Problem:** The system does not calculate:

- Total matches
- Total wins
- Total losses
- Win rate
- Hero usage count
- Hero pick rate

### Problem 3 - Top X Leaderboard

**Current behavior:** The leaderboard displays every player.

**Problem:** The system cannot limit the leaderboard using a number entered by
the user.

## 2. Severity and Priority

### First Priority - Recent N Matches

**Severity:** High

**Reasons:**

- It is part of the required Match History function.
- The current function is incomplete.
- The later statistical functions depend on the selected recent matches.

### Second Priority - Win/Loss Summary and Hero Pick Rate

**Severity:** High

**Reasons:**

- It is part of the required Match History function.
- It requires statistical analysis based on match records.
- It is closely related to the recent-N match function.

### Third Priority - Top X Leaderboard

**Severity:** Medium

**Reasons:**

- The core leaderboard function is already implemented.
- Only the configurable result limit is missing.
- The expected implementation difficulty is low.

## 3. Development Order

### Step 1 - Implement Recent N Matches

After the user enters N, display only the most recent N match records.

Examples:

- Most recent 5 matches
- Most recent 10 matches

### Step 2 - Implement Win/Loss Summary

Display:

- Total matches
- Wins
- Losses
- Win rate

Example:

```text
Total matches: 10
Wins: 7
Losses: 3
Win rate: 70%
```

### Step 3 - Implement Hero Pick Rate

Calculate hero usage counts and pick rates.

Example:

```text
Arthur: 4 uses, 40%
Lu Bu: 3 uses, 30%
Diao Chan: 2 uses, 20%
```

### Step 4 - Implement Top X Leaderboard

Allow the user to enter X and display only the requested number of players.

Examples:

- Win-rate Top 5
- Level Top 5
- Match-count Top 5

## 4. Expected Modules to Change

### Recent N Matches

- `SearchService`
- `DetailService`
- `DisplayService`
- `Main`

### Win/Loss Summary and Hero Pick Rate

- `DetailService`
- `DisplayService`

### Top X Leaderboard

- `RankingService`
- `DisplayService`
- `Main`

## 5. Acceptance Criteria

### Recent N Matches

- The user can enter N.
- Results are ordered from newest to oldest.
- Only N records are displayed.
- If N is greater than the available record count, all records are displayed.
- The program does not crash.

### Win/Loss Summary

- The win count is correct.
- The loss count is correct.
- The win rate is correct.

### Hero Pick Rate

- Hero usage counts are correct.
- Pick rates are correct.
- All displayed pick rates total 100%.

### Top X Leaderboard

- The user can enter X.
- Only the top X players are displayed.
- Ranking order remains correct.
- Existing tied-rank behavior remains unchanged.

## 6. Planned Commits

### Commit 1

```text
[AI-Implementation] improve match history module
```

Scope:

- Recent N matches
- Win/loss summary
- Hero pick rate

### Commit 2

```text
[AI-Implementation] add configurable top X leaderboard
```

Scope:

- Configurable Top X player leaderboard
