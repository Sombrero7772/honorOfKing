# AI-Assisted Development Reflection

## 1. Which AI tools or models did you use?

I used the Codex desktop coding agent for requirement analysis, architecture
discussion, implementation, review, refactoring, documentation, and local test
execution. The exact underlying model name was not recorded in the early
conversations, so I do not claim a model version that cannot be verified. The
agent later used the locally installed Eclipse Temurin JDK 17.0.19 to compile
and test the project.

## 2. Which prompt was the most useful? Why?

The most useful prompt was the focused Player-Hero-Equipment relationship
review. It required the agent to explain affected classes, recommend a data
structure, consider a `PlayerHeroLoadout` class, identify affected functions,
and provide steps before editing. This separated design approval from
implementation and led to a model that can show every player's heroes and each
hero's own equipment.

## 3. Which AI-generated suggestion was wrong, incomplete, or misleading?

The original implementation used a player-level equipment ID list. It was
incomplete because it could not identify which equipment belonged to which
hero. The review proposal also needed a human decision about whether to store
IDs or actual objects. I selected the object-based loadout design and required
`Player` to contain `List<PlayerHeroLoadout>`. Some early review notes later
became stale, such as the statements that Java was unavailable and match CRUD
was missing; those statements had to be replaced after the environment and code
changed.

## 4. How did you check whether AI-generated code was correct?

I checked changes against the requirement PDF, reviewed diffs and Git status,
compiled all main and test sources with `javac -Xlint:all`, and ran every test
class. Tests cover authentication, search, rankings, permissions, CRUD,
relationship integrity, recent-N match history, hero pick rates, Top X
leaderboards, persistence round trips, invalid files, recovery, menus, and
model invariants. The latest documented full run passed all 11 test classes
without compiler warnings.

## 5. What bugs did you fix yourself instead of asking AI to fix?

I did not personally write a major source-code bug fix without AI assistance,
so claiming one would be inaccurate. My independent contribution was detecting
or confirming requirement gaps, choosing which issue to address, restricting
scope, deciding the object relationship, controlling when changes could be
committed, and rejecting the practice of completing everything first and then
artificially splitting commits.

## 6. What Java concept did you understand better after using AI?

I understood object relationships and encapsulation better. The loadout defect
showed why a flat list of IDs is not enough to represent a relationship with
meaning. `PlayerHeroLoadout` makes the association explicit, while service-layer
validation protects references between players, teams, heroes, equipment, and
matches. Removing unnecessary setters also demonstrated that encapsulation is
about protecting invariants, not merely making fields private.

## 7. What Java concept are you still unsure about?

I am still less confident about implementing transactional multi-file storage
and recovery correctly in every operating-system failure case. The current
staging-directory and backup approach is safer than replacing CSV files one at
a time, but filesystem atomicity, interrupted moves, file locks, and recovery
after partial external failure require more study.

## 8. Did AI make the project easier, harder, or both? Explain.

Both. AI made code generation, cross-file review, repetitive validation, test
execution, and documentation faster. It also created extra verification work:
suggestions could be incomplete, documents became stale after later fixes, and
large changes still required human control over scope and commit order. The
project became easier to implement but required disciplined review to remain
understandable and academically honest.

## 9. Which parts of the final project were mainly written by you?

My main contributions were requirement interpretation, development sequencing,
prompt constraints, architecture choices, acceptance or modification of AI
proposals, Git staging and commits, and deciding which defects had priority.
The per-hero loadout design was explicitly selected by me after reviewing the
alternatives. I also manually tested the console workflow, recorded the
remaining match-history and leaderboard gaps, and prioritized those fixes before
implementation. I do not classify AI-produced implementation code as
human-written merely because I approved or committed it.

## 10. Which parts were mainly generated or heavily assisted by AI?

The Java implementation was heavily AI-assisted: model completion, data
initialization, authentication, search, ranking, menus, permissions, CRUD,
persistence, recovery, validation, refactoring, and automated tests. The AI
also heavily assisted `plan.md`, design notes, prompt records, test-case
documentation, the agent log, and this reflection. CSV persistence was also
implemented with heavy AI assistance and is documented as the completed
extra-credit feature. I remained responsible for checking these outputs,
choosing what to accept, and ensuring that the final claims match the
repository evidence.

## Extra Credit Note

The completed extra-credit feature is CSV data persistence. The system saves
and loads administrators, players, teams, heroes, equipment, and match records,
validates relationships during load, backs up corrupt or incomplete stored
data, and restores valid defaults when recovery is needed.
