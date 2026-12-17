# Food App Constitution

## Core Principles

### I. Spec-Driven Development
Every feature starts with a written specification. No implementation without an approved
`spec.md` and `plan.md` for that feature. Prefer the minimal SDD path:
brainstorm → specify → plan → tasks → implement → review.

### II. Clean Architecture
Honor layer boundaries strictly:
- `:feature:*` presentation depends on `:core:domain` and `:core:ui` only — never on `:core:data`
- `:core:domain` is pure Kotlin (entities, repository contracts, use cases) — no Compose, Ktor, SQLDelight, DataStore
- `:core:data` implements domain contracts (Ktor, SQLDelight, DataStore, mappers)
- `:composeApp` wires navigation, DI bootstrap, and platform entry points

Dependency rule: **UI → Domain ← Data**. Domain knows nothing about UI or Data.

### III. SOLID
- **S**: one reason to change per class (Store, UseCase, Repository, Screen)
- **O**: extend via new types/modules; avoid editing stable contracts for one-off cases
- **L**: implementations must honor repository/use-case contracts without surprise side effects
- **I**: prefer small focused interfaces over fat ones
- **D**: depend on abstractions (domain interfaces); inject via Koin

### IV. Simplicity — DRY, KISS, YAGNI
- Do not abstract until the second real use (YAGNI)
- Prefer the simplest readable solution that meets the spec (KISS)
- Deduplicate only shared, stable logic — not speculative helpers (DRY with judgment)
- Delete dead code; do not leave "just in case" scaffolding

### V. Human-Readable Code
- Names describe intent; avoid abbreviations except established ones (DTO, DAO, API)
- Prefer explicit code over cleverness; keep functions short and focused
- Comments explain *why*, never restate *what*
- Match existing project style (`com.pp.food.app`, MVIKotlin Store + thin ViewModel)
- `Executor.executeIntent` / `executeAction` MUST only route to named handlers
  (`onQueryChanged`, `onSave`, `initializePin`, …). Do not leave multi-step logic
  inline in `when` branches — that becomes an unreadable dump as intents grow.

## Stack Constraints

| Concern | Choice |
|---|---|
| UI | Compose Multiplatform + Material 3 |
| State | MVIKotlin Store + thin ViewModel |
| DI | Koin |
| Networking | Ktor Client |
| Database | SQLDelight |
| Preferences | DataStore |
| Navigation | AndroidX Navigation Compose (multiplatform) |
| Images | Coil 3 |
| Logging | Kermit |
| Package / applicationId | `com.pp.food.app` |
| Platforms | Android + iOS |

Do not introduce alternate libraries for the same concern without an explicit constitution amendment.

### Presentation (MVIKotlin)

- Store owns presentation logic and mutable state; ViewModel is a thin lifecycle adapter
- Expose `store.stateFlow` / `store.labels` directly — no ViewModel `_state` / `MutableStateFlow` backing copy
- Screen collects state and sends intents only; no repository calls from Composables
- Name intent handlers after the intent (`onPinChanged`, `onSuggestionSelected`, …)

## Development Workflow

1. Capture intent with `/speckit-brainstorm` or prompts in `specs/prompts/`
2. Write/update `spec.md` via `/speckit-specify` (what/why, not stack)
3. Design via `/speckit-plan` (how — modules, APIs, schema)
4. Break down via `/speckit-tasks`
5. Implement via `/speckit-implement`
6. Verify via `/speckit-review` against constitution, spec, and plan

Optional quality gates (`/speckit-clarify`, `/speckit-checklist`, `/speckit-analyze`, `/speckit-converge`)
are available but not required for small features.

Automated Spec Kit workflow harness is disabled — run skills manually in Cursor chat.

### GitHub

Every Spec Kit feature has a GitHub issue on `AndrewBogdanovich/CMP-FoodApp` before
brainstorm, specify, plan, tasks, implement, review, or an optional gate starts.
`tasks.md` does not replace that issue.
Tiny typo and build fixes that skip SDD also skip the issue. They may commit directly on `dev`.

The board is the GitHub Project **FoodApp**, user project 3,
https://github.com/users/AndrewBogdanovich/projects/3, linked to that repository.
Status is the project Status field: Backlog, Todo, In Progress, Done, Cancelled.
Done and Cancelled also close the issue. The other statuses leave it open.

Resolve the issue in this order:

1. The `#N` or issue URL the user named.
2. `github_issue` in `.specify/feature.json`, after confirming the issue still exists.
3. An existing open issue that is clearly this same feature.
4. Otherwise create one: title from the feature, label `task` (or `bug` when the user
   says so), project status Backlog, body with the feature directory and a one-line intent.

If `gh` cannot reach GitHub, stop and say so. Do not continue the Spec Kit command and
do not invent an issue number. Use `gh` for these writes. When the GitHub MCP server
`github` is connected, its issue and project tools are the same board. Do not use Plane.

After resolving the issue:

- Write `github_issue` and `github_issue_url` into `.specify/feature.json`
  without dropping `feature_directory`. Remove `plane_identifier` and
  `plane_work_item_id` when they are present.
- Once `spec.md` exists, put `GitHub: #N` in its header.
- Comment on the issue when a Spec Kit step finishes: the step name and the spec directory. When the status changes, that comment is the timing comment in **Branch and time** and is not written twice.

State moves:

- specify, plan, and tasks leave the item in Backlog unless the user already moved it.
- implement moves it to In Progress before coding and keeps the issue open.
- implement plus an Approve review moves it to Done and closes the issue
  (`gh issue close N --reason completed`).
- a cancelled feature moves it to Cancelled and closes the issue
  (`gh issue close N --reason "not planned"`).

Set a status with `gh project item-edit 3 --owner AndrewBogdanovich --url <issue-url> --field Status --value "<status>"`.
Add a new issue to the board with `gh project item-add 3 --owner AndrewBogdanovich --url <issue-url>` before setting the status.

### Branch and time

One branch per issue, named `issue/<number>-<short-slug>`, taken from `dev`. The slug is the text after `NNN-` in that issue’s spec directory. With no directory yet, take the issue title in lowercase, drop punctuation and the words a, an, the, and, or, to, into, for, and keep the first four remaining words. If fewer than two words remain, keep the first two words of the title. If a branch named `issue/<number>-*` already exists, switch to it. Do not rename it and do not create a second one.

If `dev` is missing locally and on `origin`, create it once from the current `main` tip and push it once (`git branch dev main`, then `git push -u origin dev`). Do not rewrite `main`, do not force-push, and do not change the default branch.

Create or switch to the task branch before the first file write of specify, plan, tasks, implement, clarify, checklist, converge, or constitution. Brainstorm writes no spec file and does not create a branch. Analyze is read-only and does not create a branch. Review does not create a branch.

Commit a feature’s files only on its task branch. Specification, plan, and tasks that were written before the branch existed are on that branch before the pull request, including files that were only untracked on `main`. A typo or build fix with no issue is committed on `dev`, not on a task branch.

A timing comment is written only after a status save succeeds. A step that does not change the status keeps the ordinary step comment and has no `Status:` line. Do not edit an older comment to change the start.

```text
/<step>

Каталог: specs/<directory>

Status: <from> → <to>
At: <YYYY-MM-DDTHH:mm±HH:MM>
Since previous: <duration>
Since start: <duration>
Branch: <issue/<number>-<slug> or none>
```

The Done comment after a successful merge adds `Pull request: <url>` and, in that same comment, a status table. A stay in a status starts at the `At` of the timing comment that entered it and ends at the `At` of the next timing comment. Sum stays that share a status into one row. Order rows by the earliest entry. Headings are `Статус` and `Время`. The last row is `Итого` and equals the sum of the rows, in the same duration text. Omit a status that was never entered, a status with no entry `At`, and the status this comment is entering. Do not add the table to any other comment, including a cancellation. Do not edit an older comment to add it.

`At` is local time to the minute, with a colon in the offset. On macOS, `date +%Y-%m-%dT%H:%M%z` prints `+0300`; insert the colon. Durations are whole minutes: `0m`, `<n>m` under 60, or `<h>h <m>m`. A gap under one minute is `0m`. Since previous uses the latest earlier `At`, or `0m`. Since start uses the earliest `At` whose status line ends with `→ In Progress`, or `0m` when work has not started. A later entry into In Progress does not replace that start.

If the status command fails, stop. No timing comment, no product edit, and no close. If the status succeeds and the comment fails, retry the comment and do not move the status back. If Done or Cancelled is saved and the close fails, retry the close, then write the comment.

Implement is on the task branch: set In Progress, write the timing comment, then edit the product. Do not push during implement.

An Approve review pushes the issue branch, opens or reuses one pull request into `dev`, and merges with `gh pr merge --merge`. On success, set Done, close with `--reason completed`, and write the timing comment with the pull request URL and the status table. If the merge does not succeed, stop. Do not pass `--admin`, do not force-push, and do not set Done. Any other review verdict does not merge and leaves the issue In Progress.

Cancel sets Cancelled, closes with `--reason "not planned"`, writes the timing comment, and does not merge.

Placing a new issue in Backlog after these rules are in force is `none → Backlog` and gets one timing comment. Do not backfill a comment for a status saved before the rules were in force.

`.specify/feature.json` keeps `feature_directory`, `github_issue`, and `github_issue_url`.

## Governance

- This constitution supersedes ad-hoc coding preferences
- Specs and plans for a feature live under `specs/<nnn-short-name>/`
- PRs and reviews must check layer boundaries, SOLID, YAGNI, and Executor routing
- Amendments require updating this file with version bump and date
- Runtime coding guidance: `.cursor/rules/` and `.cursor/skills/cmp-clean-architecture/`

**Version**: 2.2.0 | **Ratified**: 2026-11-30 | **Last Amended**: 2026-12-17
