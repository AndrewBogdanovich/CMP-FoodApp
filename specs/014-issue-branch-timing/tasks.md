---
description: "Tasks for one branch per board task, timing comments, and a status-time table on merge"
---

# Tasks: Issue Branch Timing

**Input**: Design documents from `/specs/014-issue-branch-timing/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/branch-and-timing.md, quickstart.md

**Tests**: Spec and plan do not ask for a unit test. Do not add one. quickstart.md is the manual pass.

**Organization**: Foundational work cuts `dev` and the issue branch and records the start comment before any instruction file is edited. US1 writes the procedure and the branch/merge skills. US2 writes the implement order. US3 runs the cancel trial.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US3)
- Include exact file paths in descriptions

## Path Conventions

- Procedure: `.specify/memory/constitution.md`
- Always-on pointer: `.cursor/rules/sdd-workflow.mdc`
- Skills: `.cursor/skills/speckit-*/SKILL.md`
- Contract: `specs/014-issue-branch-timing/contracts/branch-and-timing.md`
- No path under `feature/`, `core/`, or `composeApp/`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Keep this feature out of the app and remember the `main` tip

- [X] T001 Record `git rev-parse main` for the quickstart comparison. Do not edit `feature/`, `core/`, or `composeApp/`. Do not replace `.specify/feature.json` with a file that drops `github_issue` or `github_issue_url` (data-model.md Board task.Spec directory). Do not commit `specs/014-issue-branch-timing/` on `main`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: The issue branch exists and work has a start comment before any instruction file changes

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 If `dev` is missing locally and on `origin`, create it at the `main` tip recorded in T001 and push it once with `git push -u origin dev`, as in `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. This is data-model.md dev. Do not rewrite `main` and do not change the default branch
- [X] T003 Create or switch to `issue/9-issue-branch-timing` from `dev` per `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. That name is data-model.md Task branch.Name, Task branch.Slug (`issue-branch-timing`), Task branch.Base, Board task.Number, and Board task.Branch. If an `issue/9-*` branch already exists, switch to it and do not rename it. Do not create a second one
- [X] T004 On that branch, before any product edit, set GitHub issue #9 to In Progress and write the one timing comment in `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. Status line `Backlog → In Progress`. Both durations `0m`. This comment’s `At` is the start of work. Cite data-model.md Board task.Status, Timing comment.Step, Timing comment.From status, Timing comment.To status, Timing comment.At, Timing comment.Since previous, Timing comment.Since start, and Timing comment.Branch. If this implement preamble already saved In Progress and no timing comment exists yet, write the comment and do not set the status again. If that timing comment already exists, do not write another

**Checkpoint**: `dev` matches the recorded `main` tip, the checkout is `issue/9-issue-branch-timing`, and #9 has one start comment. Instruction files are still unchanged

---

## Phase 3: User Story 1 - Each task has one branch and lands in dev (Priority: P1) 🎯 MVP

**Goal**: The constitution holds the procedure, and the skills that write files or finish a task follow it

**Independent Test**: `dev` equals the T001 `main` tip, `main` is still that commit, and the checkout is the one `issue/9-*` branch. `.specify/memory/constitution.md` is 2.1.0 and contains **Branch and time**. The review skill merges into `dev` only on Approve, with `gh pr merge --merge`, and has no `--admin` and no force-push

### Implementation for User Story 1

- [X] T005 [US1] Add **Branch and time** to the GitHub section of `.specify/memory/constitution.md` from `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. Set version 2.1.0 and Last Amended 2026-12-17. The subsection is the procedure for data-model.md Board task.Status, Board task.Open or closed, Board task.Spec directory, Board task.Branch, Board task.Pull request, Timing comment.Step, Timing comment.From status, Timing comment.To status, Timing comment.At, Timing comment.Since previous, Timing comment.Since start, Timing comment.Branch, Timing comment.Pull request, Task branch.Name, Task branch.Slug, Task branch.Base, Task branch.Contents, and dev. Do not copy that algorithm into the skills
- [X] T006 [P] [US1] In `.cursor/rules/sdd-workflow.mdc`, add one sentence that task work follows **Branch and time** in `.specify/memory/constitution.md`. Do not restate the algorithm
- [X] T007 [P] [US1] In `.cursor/skills/speckit-specify/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status in Backlog writes only the step comment
- [X] T008 [P] [US1] In `.cursor/skills/speckit-plan/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status in Backlog writes only the step comment
- [X] T009 [P] [US1] In `.cursor/skills/speckit-tasks/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status in Backlog writes only the step comment
- [X] T010 [P] [US1] In `.cursor/skills/speckit-clarify/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status unchanged writes only the step comment
- [X] T011 [P] [US1] In `.cursor/skills/speckit-checklist/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status unchanged writes only the step comment
- [X] T012 [P] [US1] In `.cursor/skills/speckit-converge/SKILL.md`, before the first file write follow **Branch and time** in `.specify/memory/constitution.md`. A step that leaves the status unchanged writes only the step comment
- [X] T013 [P] [US1] In `.cursor/skills/speckit-brainstorm/SKILL.md`, state that brainstorm writes no spec file and does not create a branch
- [X] T014 [P] [US1] In `.cursor/skills/speckit-analyze/SKILL.md`, state that analyze is read-only and does not create a branch
- [X] T015 [P] [US1] In `.cursor/skills/speckit-constitution/SKILL.md`, state that a rewrite of `.specify/memory/constitution.md` keeps the GitHub **Branch and time** subsection
- [X] T016 [P] [US1] In `.cursor/skills/speckit-review/SKILL.md`, on Approve follow the Approve sequence in `specs/014-issue-branch-timing/contracts/branch-and-timing.md`: push the issue branch, one pull request into `dev`, `gh pr merge --merge`, then Done, close `--reason completed`, and the timing comment with the pull request URL (data-model.md Board task.Open or closed, Board task.Pull request, Timing comment.Pull request). Any other verdict does not merge and leaves the issue In Progress. A failed merge stops with no `--admin`, no force-push, and no Done. Cancel sets Cancelled, closes `--reason "not planned"`, writes the timing comment, and does not merge

**Checkpoint**: The procedure is in the constitution and the writing skills point at it. The pull request is not opened in this phase

---

## Phase 4: User Story 2 - The task shows when work started and how long each status lasted (Priority: P1)

**Goal**: Implement records the start comment before product edits, and a later entry into In Progress does not replace that start

**Independent Test**: Issue #9 has exactly one timing comment, `Backlog → In Progress`, both durations `0m`, `Branch: issue/9-issue-branch-timing`, and an `At` value to the minute with a colon in the offset. `.cursor/skills/speckit-implement/SKILL.md` states that order

### Implementation for User Story 2

- [X] T017 [US2] In `.cursor/skills/speckit-implement/SKILL.md`, replace the In Progress sentence with the implement sequence in `specs/014-issue-branch-timing/contracts/branch-and-timing.md`: be on the task branch, including spec, plan, and tasks that were untracked on `main` (data-model.md Task branch.Contents); set In Progress; write the timing comment; only then edit the product. Do not commit this feature on `main`. Do not push during implement. A second move to In Progress must keep the earliest `→ In Progress` `At` as Timing comment.Since start

**Checkpoint**: The #9 start comment from T004 and the implement skill agree. Done is not set in this phase

---

## Phase 5: User Story 3 - A cancelled or blocked task stays out of dev (Priority: P2)

**Goal**: A trial issue records a repeated In Progress and a cancellation, and its branch is not merged

**Independent Test**: The trial issue is closed as not planned, its timing comments keep “since start” on the first In Progress `At`, and `dev` has no merge from `issue/<trial>-branch-timing-trial`. The review skill already stops a conflict without forcing the update

### Implementation for User Story 3

- [X] T018 [US3] Run the trial in `specs/014-issue-branch-timing/quickstart.md`. Create issue `Branch timing trial` with label `task` on `AndrewBogdanovich/CMP-FoodApp`, add it to project 3, and set Backlog so the first timing comment is `none → Backlog`. Create local branch `issue/<that number>-branch-timing-trial` from `dev` and do not push or merge it. Move the issue to In Progress, back to Backlog, to In Progress again, then to Cancelled, and close it `--reason "not planned"`. Each saved change gets one timing comment per `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. The second In Progress comment’s Timing comment.Since start uses the first In Progress `At`. Confirm `.cursor/skills/speckit-review/SKILL.md` still has no `--admin` and no force-push

**Checkpoint**: The trial issue is closed and not merged. Leave it closed

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Put the instruction edits on the issue branch and run the checks that can pass before Approve

- [X] T019 Commit the instruction edits and `specs/014-issue-branch-timing/` on `issue/9-issue-branch-timing` only (data-model.md Task branch.Contents). Do not commit them on `main`. Do not push
- [X] T020 Run the Written rules and Issue #9 after implement sections of `specs/014-issue-branch-timing/quickstart.md`. `git rev-parse main` is still the T001 commit. `git log main -- specs/014-issue-branch-timing` is empty
- [ ] T021 Do not mark this done during implement. After `/speckit-review` returns Approve, run the Issue #9 after Approve section of `specs/014-issue-branch-timing/quickstart.md`. That step pushes, merges into `dev`, sets Done, and writes the closing timing comment

---

## Phase 7: User Story 4 - A merged task shows time in each status (Priority: P1)

**Goal**: The Done comment after a merge includes one table of time spent in each status and a total, in that same comment

**Independent Test**: After the next Approve merge of issue #9, the new Done comment has a `Статус` / `Время` table, `Итого` equals the sum of the rows and the minutes from `2026-12-17T14:53+03:00` to that comment’s `At`, and the comment at `15:16` is unchanged

### Implementation for User Story 4

- [X] T022 [US4] Add the status-table rules to **Branch and time** in `.specify/memory/constitution.md`, from `specs/014-issue-branch-timing/contracts/branch-and-timing.md`. Set version 2.2.0 and Last Amended 2026-12-17. Cite data-model.md Status stay.Status, Status stay.Minutes, Status stay.Order, and Timing comment.Status table. Do not copy the row algorithm into the other skills
- [X] T023 [P] [US4] In `.cursor/skills/speckit-review/SKILL.md`, say the Approve timing comment includes the status-time table as well as the pull request URL. Do not copy the row rules. Cite data-model.md Timing comment.Status table and Timing comment.Pull request
- [X] T024 Commit the User Story 4 edits and `specs/014-issue-branch-timing/` on `issue/9-issue-branch-timing` only (data-model.md Task branch.Contents). Do not commit them on `main`. Do not push
- [ ] T025 Do not mark this done during implement. After `/speckit-review` returns Approve, run the Issue #9 after the status-table merge section of `specs/014-issue-branch-timing/quickstart.md`. The new Done comment includes the table and the pull request URL

**Checkpoint**: Constitution is 2.2.0, the review skill names the table, and the table itself appears only on the next merged Done comment

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on T001. Blocks every story. T002, then T003, then T004
- **User Story 1 (Phase 3)**: Depends on Phase 2. T005 before T006–T016. T006–T016 are different files and can run together
- **User Story 2 (Phase 4)**: Depends on Phase 2. T017 is a different file from T006–T016 and can run after T005
- **User Story 3 (Phase 5)**: Depends on T016, so the review skill already contains the cancel and conflict rules
- **Polish (Phase 6)**: T019 after the instruction edits. T020 after T019. T021 after an Approve review
- **User Story 4 (Phase 7)**: Depends on the v1 procedure already in the constitution. T022 and T023 can run together. T024 after both. T025 after the next Approve review

### User Story Dependencies

- **User Story 1 (P1)**: Starts after Foundational. No dependency on US2 or US3
- **User Story 2 (P1)**: Starts after Foundational. The #9 start comment is T004, not T017
- **User Story 3 (P2)**: Starts after T016. The trial issue is not #9
- **User Story 4 (P1)**: Starts after the v1 Branch and time text exists. It does not reopen the trial issue

### Parallel Opportunities

- T006 through T016 touch different files and can run together after T005
- T017 can run with T006–T016 after T005, because it edits `.cursor/skills/speckit-implement/SKILL.md` only
- T018, T019, T020, and T021 are sequential
- T022 and T023 touch different files and can run together. T024 and T025 are sequential after them

---

## Parallel Example: User Story 1

```text
After T005:
T006 .cursor/rules/sdd-workflow.mdc
T007 .cursor/skills/speckit-specify/SKILL.md
T008 .cursor/skills/speckit-plan/SKILL.md
T009 .cursor/skills/speckit-tasks/SKILL.md
T010 .cursor/skills/speckit-clarify/SKILL.md
T011 .cursor/skills/speckit-checklist/SKILL.md
T012 .cursor/skills/speckit-converge/SKILL.md
T013 .cursor/skills/speckit-brainstorm/SKILL.md
T014 .cursor/skills/speckit-analyze/SKILL.md
T015 .cursor/skills/speckit-constitution/SKILL.md
T016 .cursor/skills/speckit-review/SKILL.md
```

---

## Implementation Strategy

### MVP First (User Story 1 and User Story 2)

1. Complete Phase 1 and Phase 2
2. Complete Phase 3 (branch and merge rules)
3. Complete Phase 4 (implement records the start)
4. Stop and check the US1 and US2 independent tests

### Incremental Delivery

1. US1 + US2 are both P1. Deliver them together before the trial
2. US3 adds the cancelled trial issue and the second local branch
3. T020 checks everything that can pass before Approve
4. T021 stays open until the Approve review merges into `dev`
5. US4 adds the status table. T025 stays open until that next Approve merge

### Parallel Team Strategy

After T005, one person can edit the skill files in T006–T017 together. T018 waits until T016 is done. Nobody edits `feature/`, `core/`, or `composeApp/`.

---

## Notes

- [P] tasks touch different files
- Do not add a unit test
- Do not push in T001–T020 or T022–T024. The push is T021 or T025, and only after Approve
- Do not mark T021 or T025 done during implement
- Do not force-push or pass `--admin` to `gh pr merge`
- Commit only in T019 and T024, and only on `issue/9-issue-branch-timing`
