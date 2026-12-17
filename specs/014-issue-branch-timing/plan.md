# Implementation Plan: Issue Branch Timing

**Branch**: `014-issue-branch-timing` | **Date**: 2026-12-17 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/014-issue-branch-timing/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Each FoodApp board task is done on one git branch, `issue/<number>-<short-slug>`, taken from `dev` and merged back into `dev` only after an Approve review. Every saved status change leaves one timing comment on the issue. The comment records the step, both statuses, the local time to the minute with its offset, the minutes since the previous timing comment, and the minutes since the first move to In Progress. The Done comment after a successful merge also contains a table of time spent in each status and a total. That table is part of the same comment.

The procedure is added to the GitHub section of `.specify/memory/constitution.md` (version 2.1.0, amended to 2.2.0 for the status table) and pointed at from the Spec Kit skills and `.cursor/rules/sdd-workflow.mdc`. No app module, screen, or library changes. No new script: the assistant runs the `git` and `gh` steps in [contracts/branch-and-timing.md](./contracts/branch-and-timing.md). The already-posted Done comment on issue #9 is not edited. The next Done comment is the first one that carries the table.

This plan does not create `dev` or `issue/9-issue-branch-timing`. The checkout is `main`. `specs/014-issue-branch-timing/` is still untracked. Implementation commits it only on the issue branch. `dev` is cut from the `main` tip that does not contain those files, which today is `144bd93`.

## Technical Context

**Language/Version**: Markdown instructions for the assistant. Git and `gh` are already the project’s GitHub path. No Kotlin change.

**Primary Dependencies**: Existing `gh` against `AndrewBogdanovich/CMP-FoodApp`, user project 3. Repository allows merge commits. `main` is the default branch and is not protected. No new library.

**Storage**: Timing comments on the GitHub issue. Branch and pull-request identity live in those comments. `.specify/feature.json` keeps `feature_directory`, `github_issue`, and `github_issue_url`. No database and no new file log.

**Testing**: No unit test. [quickstart.md](./quickstart.md) checks the written rules, issue #9 through Approve, one cancelled trial issue, and that `main` is not rewritten.

**Target Platform**: The Spec Kit workflow in this repo. Android and iOS screens are unchanged.

**Project Type**: Process documentation. The mobile app is out of scope.

**Performance Goals**: The timing comment is written in the same step as the status change. Durations match the comment timestamps to the minute.

**Constraints**: Do not rename Backlog, Todo, In Progress, Done, or Cancelled. Do not time checklist lines. Do not add estimates, budgets, reminders, or a separate time product. Do not force-push or force-merge. Do not change the default branch away from `main`. Do not commit this feature onto `main`. Do not drop `github_issue` from `.specify/feature.json`. Tiny typo and build fixes still skip an issue and may commit on `dev`.

**Scale/Scope**: Every later FoodApp board task, plus this task when implementation starts. One integration branch `dev`. One work branch per issue.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists and the checklist passed 16/16. This plan does not start implementation. PASS
- **Clean Architecture**: No feature, domain, data, or `:composeApp` change. PASS
- **SOLID / KISS / YAGNI**: One procedure, in the constitution. Skills and the always-on rule point at it. No timing script, no per-line timer, no second log. PASS
- **MVIKotlin**: No store, executor, or screen change. PASS
- **Stack**: No new library. PASS
- **Design system**: No component and no screen rule. PASS
- **Constitution**: The GitHub section is the procedure the skills already follow. This feature extends that section and bumps the constitution to 2.1.0, then to 2.2.0 for the status table, with today’s date. That is the amendment rule, not a bypass. PASS

Post-design re-check: the contract is git plus issue comments. No new module, route, or library. The status table is rows inside the Done comment, not a stored table. The constitution amendment stays inside the GitHub section. PASS

## Project Structure

### Documentation (this feature)

```text
specs/014-issue-branch-timing/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── branch-and-timing.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
.specify/memory/constitution.md
.cursor/rules/sdd-workflow.mdc
.cursor/skills/speckit-brainstorm/SKILL.md
.cursor/skills/speckit-specify/SKILL.md
.cursor/skills/speckit-plan/SKILL.md
.cursor/skills/speckit-tasks/SKILL.md
.cursor/skills/speckit-implement/SKILL.md
.cursor/skills/speckit-review/SKILL.md
.cursor/skills/speckit-clarify/SKILL.md
.cursor/skills/speckit-checklist/SKILL.md
.cursor/skills/speckit-analyze/SKILL.md
.cursor/skills/speckit-converge/SKILL.md
.cursor/skills/speckit-constitution/SKILL.md
```

No path under `feature/`, `core/`, or `composeApp/`.

**Structure Decision**: The constitution holds the branch, status, timing, and status-table rules. `.cursor/rules/sdd-workflow.mdc` gets one pointer sentence so a later chat follows them without being reminded. Each Spec Kit skill keeps issue resolution as it is and adds one sentence that points at **Branch and time** instead of copying the algorithm. `speckit-implement` and `speckit-review` name the order they already own: In Progress before product edits, and the pull request into `dev` only on Approve. The review sentence also says the Done comment includes the status-time table, so that comment is not written without it. The row rules stay in the constitution. `speckit-constitution` is told to preserve the new subsection when it rewrites the file.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
