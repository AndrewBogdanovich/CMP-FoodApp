# Data Model: Issue Branch Timing

No application entity. Nothing is added to SQLDelight, DataStore, or a repository. The record is the GitHub issue, its project status, and its comments. Fields below are the ones the procedure reads and writes. The comment shape is [contracts/branch-and-timing.md](./contracts/branch-and-timing.md).

## Board task

One issue on `AndrewBogdanovich/CMP-FoodApp`, on FoodApp project 3.

| Field | Rule |
| --- | --- |
| Number | The issue number. It is the `<number>` in the branch name |
| Status | Backlog, Todo, In Progress, Done, or Cancelled. Names do not change |
| Open or closed | Done closes it as completed. Cancelled closes it as not planned. The other statuses leave it open |
| Spec directory | `specs/<nnn-short-name>/`, stored in `.specify/feature.json` with `github_issue` and `github_issue_url` |
| Branch | At most one `issue/<number>-*` branch |
| Pull request | At most one open pull request from that branch into `dev`. The Done comment stores its URL |

`.specify/feature.json` is not replaced with a file that has only `feature_directory`.

## Timing comment

One issue comment for one saved status change. Step comments that have no `Status:` line are not timing comments and are not edited later to become one.

| Field | Rule |
| --- | --- |
| Step | The Spec Kit step that saved the change (`/speckit-implement`, `/speckit-review`, or the create that first set Backlog) |
| From status | The status before the save, or `none` when the issue had no status |
| To status | The status that was saved |
| At | Local time to the minute, with a numeric offset and a colon (`2026-12-17T14:13+03:00`) |
| Since previous | Whole minutes from the previous timing comment’s `At`, or `0m` |
| Since start | Whole minutes from the start `At`, or `0m` when work has not started |
| Branch | The task branch name, or `none` |
| Pull request | On the Done comment only, the URL of the merged pull request |
| Status table | On the Done comment after a successful merge only. Rows are derived Status stays. Absent on every other comment |

The start of work is the earliest `At` on a timing comment whose status line ends with `→ In Progress`. A later entry into In Progress adds a comment and does not replace that `At`.

Duration text is `0m`, `<minutes>m` when under 60, or `<hours>h <minutes>m`.

## Status stay

Derived when the Done comment is written. Not stored on its own, and not written back into older comments.

| Field | Rule |
| --- | --- |
| Status | A board status that a timing comment entered (`to`). English board name. A status never entered is absent |
| Minutes | Whole minutes from that comment’s `At` until the next timing comment’s `At`, summed when the same status is entered again. The status the comment being written is entering has no closed stay and is absent. A status that appears only as `from` on the first timing comment has no entry `At` and is absent |
| Order | The earliest entry `At` for that status. Rows follow this order. The last row is the total, label `Итого`, and it equals the sum of `Minutes` |

## Task branch

| Field | Rule |
| --- | --- |
| Name | `issue/<number>-<short-slug>` when created. An existing `issue/<number>-*` name is kept |
| Slug | The text after `NNN-` in the issue’s spec directory. If there is no directory yet, two to four kebab-case words from the issue title |
| Base | `dev` at the moment the branch is created |
| Contents | The specification, plan, task list, and product edits for that issue. They are on this branch before the pull request, including files that were only untracked on `main` |

## dev

The integration line. Task branches are taken from it and merged into it. It is created once, at the then-current `main` tip, when it is missing locally and on `origin`. Creating it does not rewrite `main` and does not change the default branch. Later commits on `main` are not copied automatically.

## Status transitions

| From | To | When | Also |
| --- | --- | --- | --- |
| none | Backlog | A new issue is added to the board after the rules are in force | Timing comment. No branch required |
| Backlog | Backlog | Specify, plan, or tasks | Step comment only. No timing comment |
| Backlog | In Progress | Implement begins, before product edits | Timing comment. This `At` is the start |
| In Progress | In Progress | A step saves no change | No timing comment |
| any open status | In Progress | Work resumes | New timing comment. Since start still uses the first In Progress `At` |
| In Progress | Done | Approve review, after the pull request has merged | Close as completed. Timing comment with the pull request URL and the status table |
| Done | Backlog | The same issue is taken up again | Reopen the issue. Timing comment. Since start still uses the first In Progress `At` |
| any | Cancelled | The feature is cancelled | Close as not planned. Timing comment. No merge |
| In Progress | In Progress | Review verdict is not Approve, or the merge is not clean | No Done, no merge, no force |

A status save that does not succeed has no timing comment. A comment that fails after a successful save is retried. The status is not moved back.
