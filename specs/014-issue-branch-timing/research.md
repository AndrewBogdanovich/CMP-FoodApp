# Research: Issue Branch Timing

## 1. Where the rules live

**Decision**: Add a **Branch and time** subsection to the GitHub section of `.specify/memory/constitution.md`. Bump the constitution from 2.0.0 to 2.1.0 and set Last Amended to 2026-12-17. Point at that subsection from `.cursor/rules/sdd-workflow.mdc` and from each Spec Kit skill. Do not add a shell script.

**Rationale**: Every Spec Kit skill already says to follow the GitHub section, and that section already names the `gh` status commands. A second copy in each skill would drift. A script would be a second implementation of the same steps the assistant already runs. The always-on rule is what a later chat sees without opening a skill, so it gets one sentence and no algorithm.

**Alternatives considered**: Duplicate the full procedure in every skill. The skills already duplicate issue resolution; adding branch and timing there would make two sources. A `github-task.sh` helper. It would still need the assistant to choose the slug, notice a conflict, and stop, so the constitution text would remain.

## 2. Cutting `dev` and the task branch

**Decision**: If `dev` does not exist locally and does not exist on `origin`, create it at the current `main` tip and push it once (`git push -u origin dev`). Do not rewrite `main` and do not change the default branch. The task branch is `issue/<number>-<short-slug>`, created from `dev` before the first file write. If a branch named `issue/<number>-*` already exists, check that one out and do not rename it. The slug is the part after `NNN-` in this issue’s spec directory when that directory exists; otherwise it is two to four kebab-case words from the issue title.

For issue #9 the slug is `issue-branch-timing`, so the branch is `issue/9-issue-branch-timing`. `specs/014-issue-branch-timing/` is untracked on `main` at `144bd93`, which is two commits ahead of `origin/main` and does not contain this feature. Implementation creates `dev` at that tip, then the issue branch, and commits this feature only on the issue branch. Untracked files stay in the working tree across `git switch -c`. `dev` does not contain the feature until the Approve merge.

**Rationale**: `main` is not protected, merge commits are allowed, and the default branch stays `main`. Cutting `dev` from today’s `main` tip keeps the scroll-position commit and the GitHub-issue commit, which are already the integration history. Committing the untracked spec onto `main` first would put the feature on `dev` before the pull request, which the spec forbids.

**Alternatives considered**: Cut `dev` from `origin/main` and leave the two local commits only on `main`. Those commits are finished work that should be on the integration line. Wait until this feature is implemented before creating `dev`. The spec requires `dev` before the first task branch, and this task’s implementation is that moment.

## 3. Which steps create a branch, and which steps time a status

**Decision**: Create or switch to the task branch before the first write in specify, plan, tasks, implement, clarify, checklist, converge, and constitution. Brainstorm writes no spec file and does not create a branch. Analyze is read-only and does not create a branch. Review does not create a branch; on Approve it uses the branch that already exists.

Specify, plan, and tasks leave the status in Backlog. They write the ordinary step comment and no timing comment, because the status did not change. The same is true of any step that saves no status change.

A saved status change writes one timing comment and does not also write a second step comment. Creation of a new issue that is placed in Backlog is `none → Backlog` and gets a timing comment once the rules are in force. Issue #9 is already Backlog; do not backfill a comment for that earlier placement. Its first timing comment is `Backlog → In Progress` at the start of implement.

**Rationale**: The spec starts the clock at the first saved move to In Progress, and it forbids a timing comment when the status stays put. Folding the directory line into the timing comment keeps a single `At:` for that change.

**Alternatives considered**: Time brainstorm and specify even while the status stays Backlog. That would start the clock before work starts. Backfill #9’s Backlog placement. The rule was not in force, and a fake timestamp would be an invented time.

## 4. Comment grammar and which comment is the start

**Decision**: A timing comment is any issue comment with a `Status:` line and an `At:` line, as in [contracts/branch-and-timing.md](./contracts/branch-and-timing.md). `At` is local time to the minute, with a colon in the offset (`2026-12-17T14:13+03:00`). Durations are whole minutes between `At` values: `0m`, `45m`, or `2h 7m` (zero leftover minutes are still written, `2h 0m`). A gap under one minute is `0m`.

The start of work is the earliest `At` among comments whose status line ends in `→ In Progress`. Later “since start” values use that `At` and do not switch to a second entry into In Progress. “Since previous” uses the latest earlier timing comment, or `0m` when there is none. A cancel before any In Progress records `Since start: 0m`.

**Rationale**: Minute precision makes the recorded gaps add up to the time between the first In Progress comment and the Done comment without rounding seconds. Existing brainstorm and specify comments on #9 have no `Status:` line, so they are not timing comments.

**Alternatives considered**: Second-resolution timestamps. Two events in the same minute would not match a “to the minute” sum. A running total edited in one comment. A failed edit would erase the history the spec says lives on the issue.

## 5. Order of status, close, and merge

**Decision**: Save the project status first. Close the issue only after Done or Cancelled has been saved. Write the timing comment after the save that just succeeded. If the status save fails, stop, write no timing comment, and do not edit the product. If the status save succeeds and the comment fails, write the comment again and do not move the status back. If Done is saved and the close fails, retry the close, then write the comment.

Implement order: be on the task branch, with this feature’s spec, plan, and tasks in that working tree; set In Progress; write the timing comment; only then edit the product.

Approve order: push the issue branch, open or reuse one pull request into `dev`, merge with `gh pr merge --merge`. On success, set Done, close with reason `completed`, write the timing comment including the pull request URL. If the merge is not clean or `gh` rejects it, stop. Do not pass `--admin`, do not force-push, do not set Done. Any review verdict other than Approve does not merge and leaves the issue In Progress.

Cancel order: set Cancelled, close with reason `not planned`, write the timing comment, do not merge.

**Rationale**: `main` has no branch protection, so a normal merge commit works when the branches are clean. The spec’s failure rules are “stop” and “do not move the status backward,” not “roll back GitHub.”

**Alternatives considered**: Squash merge. Allowed by the repo, but a rejected merge commit already satisfies “do not force,” and a merge commit keeps the task branch visible on `dev`. Close the issue before setting the project status. The board status is the spec’s status; the close is the extra GitHub state for Done and Cancelled.

## 6. Status table on the merged Done comment

**Decision**: After a successful merge, the same Done timing comment appends a markdown table. Headings are `Статус` and `Время`. Each row is one board status that has at least one closed stay. A stay starts at the `At` of the timing comment that entered that status and ends at the `At` of the next timing comment. Stays in the same status are summed into one row. Rows follow the order of each status’s first entry. The last row is `Итого` and its time is the sum of the rows, using the same duration text (`0m`, `<n>m`, `<h>h <m>m`). The status this comment is entering has no row. A status that never appears as a `to` status is omitted. A status that appears only as `from` on the first timing comment has no entry `At` and is omitted. Do not invent that time. A cancellation comment, and any comment that is not this Done comment, has no table. Do not edit an older comment to add one. On issue #9 the comment at `2026-12-17T15:16+03:00` stays as it was. The next Done comment includes every closed stay those timing comments already record.

**Rationale**: Andrew asked for the table on the ticket when the task is merged, with a total at the end, on this same issue. One comment keeps a single `At` for the Done change. Summing re-entries matches “how long in each status” rather than a log of every visit. Omitting an open stay and an unknown entry keeps the total equal to time the comments actually cover.

**Alternatives considered**: A second comment that only holds the table. That would be a second note for the same status change, which the timing rules forbid. A row for the Done status just entered, always `0m`. That stay has not ended, so the row would be a guess. Editing the already-posted Done comment on #9. The rules forbid editing an older comment to change the record. A table on Cancelled as well. The request is the merge comment only.
