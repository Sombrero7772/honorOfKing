# AI Agent Log

This log records the agent roles used during the project, their main
contributions, the human decisions that controlled the work, and the related
Git evidence. Dates use Asia/Shanghai time.

## Architect Agent

### 2026-06-04 - Requirement and Architecture Design

- **Role:** Requirements Analyst / Architect Agent
- **Main contribution:** Converted the coursework specification into a staged
  plan covering the domain model, services, menus, permissions, persistence,
  testing, and documentation. Proposed the core classes `Person`, `Player`,
  `Admin`, `Hero`, `Equipment`, `Team`, and `MatchRecord`, together with
  inheritance, associations, collections, interfaces, and enums.
- **Human decision:** Accepted the staged order and required that work proceed
  through planning, architecture, models, data, services, menus, permissions,
  file I/O, testing, fixes, and documentation instead of building everything
  before creating commits.
- **Related evidence:** `bb145a1 [Docs] The draft of the plan`; the architecture
  guided `9f71a0f`, `9ddb6f5`, and `09abda0`.
- **Limitation:** These early commits were not labelled `[AI-Architect]`.
  Therefore, they document architecture influence but do not satisfy the
  separate Git-prefix count by themselves.

### 2026-06-12 - Player-Hero-Equipment Relationship Design

- **Role:** Fix Planning / Architecture Agent
- **Main contribution:** Reviewed the ambiguous shared equipment list and
  proposed a per-hero loadout relationship.
- **Human decision:** Modified the initial proposal and explicitly selected the
  stronger object model: `Player` owns `List<PlayerHeroLoadout>`, and each
  loadout contains a `Hero` plus its `List<Equipment>`.
- **Related evidence:** Design record 16 in `ai/prompts.md`; implementation
  commit `3f5447a [Fix] add per-hero equipment loadouts for players`.

### 2026-06-16 - Final Architecture Documentation

- **Role:** AI Architect / Documentation Agent
- **Main contribution:** Added a Mermaid UML class diagram, documented service
  boundaries and domain relationships, and created a requirement-traceability
  section with architecture risks and controls.
- **Human decision:** Requested three separate architecture documentation
  stages so the Git history showed UML design, boundary explanation, and final
  traceability as distinct architecture work.
- **Related commits:** `5d4cf43`, `d9dfd21`, and `b619a31`.

## Implementation Agent

### 2026-06-04 to 2026-06-05 - Models and Default Data

- **Role:** AI Implementation Agent
- **Main contribution:** Implemented model fields, constructors, accessors,
  enums, data containers, and initial sample data.
- **Human decision:** Kept model work and data work in separate stages and
  commits so the development sequence remained visible.
- **Related commits:** `9f71a0f`, `9ddb6f5`, `09abda0`, and `d9c467f`.

### 2026-06-06 - Authentication, Search, Ranking, and Menus

- **Role:** AI Implementation Agent
- **Main contribution:** Added searchable models, password hashing,
  authentication, player/team/hero search, four player ranking modes, and the
  console menu flow.
- **Human decision:** Split search, authentication, ranking, and menu work into
  focused commits instead of combining them.
- **Related commits:** `4a9e329`, `d4d992b`, `1717f23`, `5228f42`, and
  `34a4287`.

### 2026-06-07 - Permissions and File Storage

- **Role:** AI Implementation Agent
- **Main contribution:** Added role-based data management, player self-service,
  CSV persistence, validation, backup, and recovery.
- **Human decision:** Required authorization in the service layer rather than
  relying only on hidden menu options, and kept persistence as a separate
  implementation stage.
- **Related commits:** `666346f` and `36679b9`.

### 2026-06-17 - Match History and Configurable Leaderboard

- **Role:** AI Implementation Agent
- **Main contribution:** Added recent-N match history, win/loss summary, hero
  pick-rate display, and configurable Top X leaderboard output while preserving
  tied-rank behavior.
- **Human decision:** Used manual debugging results to decide that match-history
  completeness and Top X leaderboard output were the final functional fixes.
- **Related commit:** `de94c67 [AI-Implementation] complete match history and
  configurable leaderboard`.

## Testing and Reviewer Agent

### 2026-06-08 - First Requirement Review

- **Role:** Testing / Reviewer Agent
- **Main contribution:** Compared implemented behavior with the plan, exposed
  missing equipment and match-history views, expanded detail output, and found
  non-finite percentage validation risk.
- **Human decision:** Accepted the focused requirement fixes, then requested
  small behavior-preserving refactors rather than a menu rewrite.
- **Related commits:** `04b9a86`, `f03fb5e`, and `415b55c`.

### 2026-06-12 - Java 17 Verification

- **Role:** Test / Verification Agent
- **Main contribution:** Detected the installed Eclipse Temurin JDK 17.0.19,
  compiled the full project, ran all available test classes, and reported
  compilation, runtime, and test results without modifying source code.
- **Human decision:** Accepted the run as verification evidence and moved to
  fixing the confirmed default-data defect.
- **Related evidence:** Prompt record 18; verification of commit `3f5447a`.

### 2026-06-16 - Final Automated Test Documentation

- **Role:** Testing / Documentation Agent
- **Main contribution:** Converted the test-class summary into 15 traceable
  cases containing function, input, expected result, actual result, status, and
  bug record. Recompiled 38 Java sources and ran all 11 test classes.
- **Human decision:** Required this work to remain separate from business-code
  changes and committed it as test evidence.
- **Related commit:** `c670fba [Test] document complete system test cases`.
- **Result:** 11 of 11 test classes passed with no compiler errors or warnings.

### 2026-06-16 - Manual Debugging and Defect Prioritization

- **Role:** Human-led Debugging with AI Documentation Support
- **Main contribution:** Planned manual scenarios, manually verified login,
  player/team/hero/equipment queries, leaderboard, match history, administrator
  equipment management, and persistence, then prioritized remaining defects.
- **Human decision:** Confirmed three missing features from manual testing:
  recent-N match history, match-history statistics, and configurable Top X
  leaderboard.
- **Related commits:** `b6e844d`, `aa63a9f`, and `7739837`.

## Fix and Refactor Agents

### 2026-06-12 - Relationship and Default-Data Fixes

- **Role:** Fix / Verification Agent
- **Main contribution:** Implemented per-hero equipment loadouts, added two
  players so every default team has five members, and added relationship and
  minimum-size validation.
- **Human decision:** Limited each fix to the confirmed issue and prohibited
  unrelated menu or architecture changes.
- **Related commits:** `3f5447a` and `bbdc322`.

### 2026-06-16 - High-Priority Review Fixes

- **Role:** Fix / Review / Test Agent
- **Main contribution:** Added match-record CRUD, historical team assignments,
  cross-entity validation, derived equipment usage, safer directory-level
  persistence, and strict password-hash validation.
- **Human decision:** Authorized the eight high-priority findings as one
  coordinated consistency fix.
- **Related commit:** `5648b9c [Fix] resolve high-priority review findings`.

### 2026-06-16 - Low-Priority Quality Improvements

- **Role:** Refactor / Test / Documentation Agent
- **Main contribution:** Reduced public mutability, centralized administrator
  input in `AdminDataInput`, added invariant tests, completed Java 17 build
  metadata, and improved delivery documentation.
- **Human decision:** Kept this work separate from the high-priority functional
  fixes.
- **Related commit:** `bc706bb [AI-Refactor] improve code quality and
  validation`.

## Documentation and Extra Credit Evidence

### 2026-06-17 - Final Documentation Update

- **Role:** Documentation Agent
- **Main contribution:** Marked CSV persistence as completed extra-credit work,
  synchronized AI evidence with the final implementation and architecture
  commits, completed the plan reflection, and created the root `plan.md`
  required by the submission checklist.
- **Human decision:** Requested documentation-only work for the final evidence
  pass and chose not to treat prompt-log formatting as a separate prompt record.
- **Related evidence:** Updated `README.md`, `ai/prompts.md`, `ai/agent-log.md`,
  `ai/reflection.md`, `docs/plan.md`, and root `plan.md` in the final
  documentation pass.
