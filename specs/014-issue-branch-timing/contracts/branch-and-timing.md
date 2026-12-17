# Contract: Branch and time

The assistant follows this contract when a FoodApp board task changes branch or status. The fields are defined in [data-model.md](../data-model.md). Repository: `AndrewBogdanovich/CMP-FoodApp`. Project: `3`, owner `AndrewBogdanovich`.

## Branch

1. Resolve the issue. If `gh` cannot reach GitHub, stop. Do not invent an issue number or a time.
2. If `dev` is missing locally and missing on `origin`, create it from the current `main` tip and push it once:

```bash
git branch dev main
git push -u origin dev
```

Do not reset, rebase, or force-push `main` or `dev`. Do not change the default branch.

3. Before the first file write of specify, plan, tasks, implement, clarify, checklist, converge, or constitution, be on the task branch. Create it only when no `issue/<number>-*` branch exists:

```bash
git switch -c issue/<number>-<short-slug> dev
```

If that branch exists, `git switch` to it. Do not rename it and do not create a second one.

4. The short slug is the part after `NNN-` in the issue’s spec directory. Issue #9’s branch is `issue/9-issue-branch-timing`. With no directory yet, take the issue title in lowercase, drop punctuation and the words a, an, the, and, or, to, into, for, and keep the first four remaining words. If fewer than two words remain, keep the first two words of the title.
5. Brainstorm and analyze do not create a branch. Review does not create one.
6. Commit this feature’s files only on the issue branch. Do not commit `specs/014-issue-branch-timing/` on `main`.
7. A typo or build fix with no issue is committed on `dev`, not on a task branch.

## Timing comment

Write this comment only after the status save succeeds. Do not write a second step comment for the same change. A step that does not change the status keeps today’s step comment and has no `Status:` line.

```text
/<step>

Каталог: specs/<directory>

Status: <from> → <to>
At: <YYYY-MM-DDTHH:mm±HH:MM>
Since previous: <duration>
Since start: <duration>
Branch: <issue/<number>-<slug> or none>
```

The Done comment after a successful merge adds `Pull request: <url>` and then the status table. No second comment is written for the table. A cancellation comment does not add the table. Do not edit an older comment to add one.

A stay in a status starts at the `At` of the timing comment that entered it and ends at the `At` of the next timing comment. Sum stays that share a status. Skip a status that was never entered. Skip a status that has no entry `At` (it appears only as `from` on the first timing comment). Skip the status this comment is entering. Order rows by the earliest entry. The last row is the total. Duration text is the same as the other lines. Headings and the total label stay Russian. Status names stay the English board names.

```text
Pull request: <url>

| Статус | Время |
| --- | --- |
| <status> | <duration> |
| Итого | <duration> |
```

On a continuous chain the `Итого` minutes equal the minutes from the first timing comment’s `At` to this comment’s `At`. Issue #9’s Done comment at `2026-12-17T15:16+03:00` has no table and is left unchanged. The next Done comment on that issue is the first that includes the table, and it counts every closed stay already recorded.

`At` is the local time of the machine running the step, truncated to the minute, offset with a colon. On macOS, `date +%Y-%m-%dT%H:%M%z` prints `+0300`; insert the colon so it reads `+03:00`.

Durations use whole minutes between `At` values. Under one minute is `0m`. Under 60 minutes is `<n>m`. Otherwise `<h>h <m>m`, including `0` leftover minutes.

- Since previous: from the latest earlier comment that has an `At:` line, else `0m`.
- Since start: from the earliest `At:` whose `Status:` line ends with `→ In Progress`, else `0m`.
- Do not edit an older comment to change the start.

Issue #9 already has brainstorm and specify comments without a `Status:` line. Leave them. Do not add a backfilled Backlog comment. The first timing comment on #9 is `Backlog → In Progress`.

## Status commands

Set a status only with:

```bash
gh project item-edit 3 --owner AndrewBogdanovich --url <issue-url> --field Status --value "<status>"
```

Add a new issue to the board before the first status save:

```bash
gh project item-add 3 --owner AndrewBogdanovich --url <issue-url>
```

Close only after Done or Cancelled is saved:

```bash
gh issue close <number> --repo AndrewBogdanovich/CMP-FoodApp --reason completed
gh issue close <number> --repo AndrewBogdanovich/CMP-FoodApp --reason "not planned"
```

If the status command fails, stop. No timing comment, no product edit, no close. If the status command succeeds and the comment fails, retry the comment and do not change the status again. If Done or Cancelled is saved and the close fails, retry the close, then write the comment.

## Sequences

**Implement.** On the task branch. Spec, plan, and tasks for the issue are in that working tree, including files that were untracked on `main`. Set In Progress. Write the timing comment. Then edit the product.

**Approve.** Push the issue branch. Open one pull request into `dev`, or reuse the open one from that head into `dev`:

```bash
git push -u origin HEAD
gh pr create --repo AndrewBogdanovich/CMP-FoodApp --base dev --head <branch> --title "<issue title>" --body "GitHub: #<number>"
gh pr merge <pr-number> --repo AndrewBogdanovich/CMP-FoodApp --merge
```

If `gh pr merge` does not succeed, stop. Do not pass `--admin`. Do not force-push. Do not set Done. On success, set Done, close as completed, and write the timing comment with the pull request URL and the status table.

**Any other review verdict.** Do not merge. Leave the issue In Progress. No timing comment unless the status actually changed.

**Cancel.** Set Cancelled, close as not planned, write the timing comment, do not merge.
