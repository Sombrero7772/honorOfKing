# Design Notes

## Menu Coverage

The console has common options for player search, team search, hero search,
player leaderboard, equipment lookup and usage ranking, and match history.
Administrators also get management menus for players, teams, heroes, and
equipment. Players get profile viewing, display-name editing, and password
changes.

## Service Responsibilities

- `SearchService` finds players, teams, heroes, equipment, usage rankings, and
  match-history lists.
- `RankingService` calculates player rankings and custom scores.
- `DetailService` calculates detail-view support values, including team average
  level, top player, opponent team, and match result labels.
- `DisplayService` resolves stored IDs into readable labels and builds display
  descriptions for lists, hero owners, and match picks.
- `AccessControlService` enforces edit permissions and validates administrator
  data changes.

## Detail Output

- Player details include team, level, total matches, win rate, owned heroes, and
  equipped items.
- Team details include total matches, win rate, average member level, top
  player, and member list.
- Hero details include type, health, attack, defense, difficulty, compatible
  equipment, and owning players.
- Match history includes date, opponent, result, and hero picks.

## Ranking Formulas

- Player custom score = `winRate * 0.60 + level * 0.25 + totalMatches * 0.15`.
- Equipment usage ranking sorts equipment by `usageCount` from highest to
  lowest. Equal usage counts share the same rank, and the next item continues
  after the tied positions.

## Persistence

The storage layer saves admins, players, teams, heroes, equipment, and matches
as CSV files. Data is validated before loading and before saving. Corrupt or
incomplete saved data is backed up before default data is restored.
