# Quickstart: Issue Branch Timing

Proves [spec.md](./spec.md) against [contracts/branch-and-timing.md](./contracts/branch-and-timing.md). No app screen is involved. Run the text checks after implementation. Run the #9 checks at the end of implement and again after an Approve review. Run the trial issue after the constitution text is in place, and cancel it before finishing.

## Prerequisites

- Repo root, `gh` authenticated as a user who can edit project 3
- Issue #9 still the feature in `.specify/feature.json`
- `main` unchecked: `git rev-parse main` is recorded before `dev` is created and compared after
- `specs/014-issue-branch-timing/` not committed on `main`

There is no automated test.

## Written rules

1. `.specify/memory/constitution.md` is version 2.2.0 and its GitHub section has **Branch and time**, including the status table on the merged Done comment.
2. `.cursor/rules/sdd-workflow.mdc` points at that subsection and does not restate the algorithm.
3. `speckit-implement` sets In Progress and writes the timing comment before product edits, on `issue/9-issue-branch-timing`.
4. `speckit-review` merges into `dev` only on Approve, with `gh pr merge --merge`, and has no `--admin` and no force-push. Its Approve sentence names the status-time table and does not copy the row rules.
5. Shopper screens, `feature/`, `core/`, and `composeApp/` have no diff from this feature.

Pass when all five are true.

## Issue #9 after implement

1. `dev` exists and `git rev-parse dev` equals the `main` tip recorded before it was created. `git rev-parse main` is still that same commit.
2. The current branch is `issue/9-issue-branch-timing`. No second `issue/9-*` branch exists.
3. The spec, plan, and tasks are on that branch. `git log main -- specs/014-issue-branch-timing` is empty.
4. Project status is In Progress. The issue is open.
5. Exactly one timing comment. `Status: Backlog → In Progress`. Both durations are `0m`. `Branch: issue/9-issue-branch-timing`. `At` has a minute and a colon in the offset.

Pass when a person reading only the issue can point at that start time.

## Issue #9 after Approve

1. One merged pull request into `dev`. `dev` contains the feature. `main` is still the commit recorded above.
2. Project status is Done. The issue is closed as completed.
3. A second timing comment has `In Progress → Done`, both durations, and `Pull request:`.
4. The Done “since start” minutes equal the gap between the two `At` values, to the minute.
5. The merge was not a force-push. If the merge had failed, the issue would still be In Progress and `dev` would not contain the feature.

## Trial issue

Create one issue titled `Branch timing trial`, label `task`, add it to project 3, set Backlog.

1. It has one timing comment, `none → Backlog`, durations `0m`.
2. Move it to In Progress. The new comment is the start.
3. Move it to Backlog, then to In Progress again. The new “since start” still uses the first In Progress `At`, not the second.
4. Move it to Cancelled and close it as not planned. It has a timing comment. It has no branch merged into `dev`.

Pass when the issue is closed, not planned, and `dev` has no merge from it. Leave the issue closed. Do not delete it.

A live conflict is not created on `dev`. The conflict check is the review skill: a failed `gh pr merge --merge` stops, and the skill does not force the update.

## Issue #9 after the status-table merge

The comment at `2026-12-17T15:16+03:00` stays without a table. The new Done comment is a later timing comment and is the first that includes the table.

1. One new merged pull request into `dev`. `main` is still `144bd9394b4f1fee10a5899fa09b2b1764163559`.
2. Project status is Done. The issue is closed as completed.
3. The new Done comment has `Pull request:` and a table whose headings are `Статус` and `Время`, with a last row `Итого`.
4. `Итого` equals the sum of the status rows, to the minute, and equals the minutes from `2026-12-17T14:53+03:00` to that comment’s `At`.
5. The table includes the closed `In Progress`, `Done`, and `Backlog` stays and has no row for the Done stay that this comment just started. It does not invent a Backlog stay from before `14:53`.
6. `feature/`, `core/`, and `composeApp/` have no diff from this change.
