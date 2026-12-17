# Feature Specification: Issue Branch Timing

**Feature Branch**: `014-issue-branch-timing`

**Created**: 2026-12-17

**Status**: Draft

**GitHub**: #9

**Input**: User description: "Add issue-branch-timing to the Spec Kit pipeline for the FoodApp GitHub project. Each GitHub issue is implemented on one branch cut from dev, named issue/<number>-<short-slug>, created at the first Spec Kit step that writes files for that issue. Create dev once from current main if it is missing; daily integration targets dev, and existing main history stays where it is. Specify, plan, and tasks leave the issue in Backlog. Implement moves it to In Progress and is the moment work starts. Record every real Status change as an issue comment with the step name, the from-status and to-status, an ISO-8601 timestamp with offset, elapsed time since the previous mark, and elapsed time since the first transition to In Progress. Re-entering In Progress must not erase the original start. After an Approve review, open a pull request into dev, merge it, move the issue to Done, and close it as completed, with a final timing comment. Cancelled records time, closes the issue as not planned, and does not merge. Tiny typo and build fixes that skip an issue may commit directly to dev. Out of scope: per-checkbox timers, estimates, a separate time service, rewriting main, and changing the status set. The durable log is the GitHub issue comment thread. When a task is merged, that same closing comment also shows a table of how long the task spent in each status, and a total at the end."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Each task has one branch and lands in dev (Priority: P1)

A person looks at a task on the FoodApp board and at the line of work called dev. Everything written for that task lives on one branch taken from dev. The branch is created the first time files are written for the task. Specification, planning, and the task breakdown leave the task in Backlog. Starting the implementation moves the task to In Progress, and the work stays on that same branch. After the review is approved, that branch is merged into dev through one pull request, and the task is Done and closed. Until that merge, dev does not contain the unfinished task. Two tasks at once use two branches. A one-off typo or build fix that has no board task may go straight onto dev.

**Why this priority**: Mixed work on one shared line is the problem. Time notes have nothing to attach to if the task itself is not a single branch.

**Independent Test**: Take one Backlog task from its first written files through an approved review. Confirm exactly one branch, one merged pull request into dev, and a Done task. Confirm a second task gets a second branch, and a typo with no task can still land on dev.

**Acceptance Scenarios**:

1. **Given** a board task is in Backlog and no files have been written for it yet, **When** the first step that writes files for that task runs, **Then** exactly one branch exists, named `issue/<number>-<short-slug>`, taken from dev, and dev does not yet contain that new work.
2. **Given** that branch already exists, **When** a later step writes more for the same task, **Then** the new work is on that same branch and a second branch is not created.
3. **Given** the specification, the plan, and the task breakdown finish, **When** those steps end, **Then** the task is still Backlog.
4. **Given** implementation is starting, **When** that step begins, **Then** the task is In Progress before any product change, and the work continues on the same branch.
5. **Given** the review is approved, **When** the task is finished, **Then** one pull request into dev is opened, merged, the task becomes Done, and the task is closed as completed. dev then contains that task’s work.
6. **Given** the review is not an approval, **When** the review finishes, **Then** the task stays In Progress, nothing is merged into dev, and the task is not Done.
7. **Given** two tasks are being done in the same period, **When** each one is worked, **Then** each has its own branch and neither task’s unfinished work is on dev.
8. **Given** a typo or a build fix has no board task, **When** it is completed, **Then** it may land directly on dev and does not need a task branch.
9. **Given** dev does not exist yet, **When** the first task branch is needed, **Then** dev is created once from the current main line, and the history already on main stays on main.
10. **Given** a task’s specification, plan, or task list was written before its branch existed, **When** implementation starts, **Then** those files and the new work are together on the task branch before the pull request into dev.
11. **Given** these rules are part of the instructions for a board task, **When** a later task is taken through the same steps, **Then** it follows the same branch and timing rules without a separate reminder, the status names stay Backlog, Todo, In Progress, Done, and Cancelled, and shopper-facing screens are unchanged.

---

### User Story 2 - The task shows when work started and how long each status lasted (Priority: P1)

A person opens the task and can see when work started and how long the task spent from one status to the next. Work starts at the first successful move to In Progress. Every later real status change adds a comment. The comment names the step, the status it left, the status it entered, the local date and time including the timezone offset to the minute, how long since the previous comment, and how long since that first In Progress. Entering In Progress again does not replace the original start.

**Why this priority**: The branch keeps the work separate. The comments are how the person sees the time without asking.

**Independent Test**: Move one task from Backlog to In Progress, then to Done, and read only the task. The start time and both durations are on the task. Move a second task into In Progress twice and confirm the original start is still the one later comments measure from.

**Acceptance Scenarios**:

1. **Given** a task moves from Backlog to In Progress and the move is saved, **When** implementation has just started, **Then** the task has a comment with the step name, Backlog, In Progress, and the local date and time including the timezone offset, to the minute. That comment is the start of work. Product changes come after it.
2. **Given** a later status change is saved, **When** the step records it, **Then** a new comment includes the step name, the status left, the status entered, the local date and time with timezone offset to the minute, the time since the previous timing comment, and the time since the first move to In Progress.
3. **Given** the task enters In Progress again, **When** that move is saved, **Then** the original start comment remains, and the new comment still measures “time since work started” from that first In Progress.
4. **Given** the task reaches Done, **When** the closing comment is written, **Then** a person reading only the task can add the recorded gaps and match the time from the first In Progress comment to the Done comment, to the minute.
5. **Given** a step leaves the status unchanged, **When** the step ends, **Then** it does not add a status-timing comment.
6. **Given** a status change is not saved, **When** the step ends, **Then** there is no timing comment for that change and the step has stopped.
7. **Given** the status was saved and the timing comment was not, **When** the step recovers, **Then** the comment is written and the status is not moved backward.

---

### User Story 3 - A cancelled or blocked task stays out of dev (Priority: P2)

A task that is dropped still gets an honest time comment, and its branch is not merged. A task whose branch cannot merge cleanly into dev is not forced in and is not marked Done.

**Why this priority**: The happy path is useless if a cancelled task or a conflict silently lands on dev.

**Independent Test**: Cancel one task and confirm it is closed, has a time comment, and has no merge into dev. On another task, make the branch disagree with dev and confirm the finish step stops without a forced merge and without Done.

**Acceptance Scenarios**:

1. **Given** a task is cancelled and the status change is saved, **When** the cancellation finishes, **Then** the task is Cancelled, closed as not planned, has a timing comment for that change, and its branch is not merged into dev.
2. **Given** the task branch and dev cannot be merged cleanly, **When** the finish step runs, **Then** the merge stops, dev is not force-updated, and the task is not Done.

---

### User Story 4 - A merged task shows time in each status (Priority: P1)

When a task is merged, the person opens that same closing comment and sees how long the task spent in each status, plus the total. The rows are already added up. A cancelled task does not get this table.

**Why this priority**: The separate comments already hold each jump. The person still has to add them by hand after a merge, which is the number they came to the task to see.

**Independent Test**: Merge one task that has passed through more than one status, including one status twice. Read only the closing comment. It has one row per status that was actually entered, repeat visits are already summed, the total equals those rows, and the status the comment itself just entered is not a row. Cancel a different task and confirm its closing comment has no such table.

**Acceptance Scenarios**:

1. **Given** the merge succeeded and the move to Done is saved, **When** the closing comment is written, **Then** that same comment contains a table of time spent in each status the task entered, and a total after the rows. No second comment is added for the table.
2. **Given** the task entered the same status more than once and those stays have ended, **When** the table is written, **Then** that status is one row and its time is the sum of those stays.
3. **Given** a status was never entered, or the comments never record when it was entered, **When** the table is written, **Then** that status has no row and no invented time.
4. **Given** this comment is the one that enters Done, **When** the table is written, **Then** the stay that starts with this comment has no row. A stay in Done that already ended is included.
5. **Given** the task is cancelled instead of merged, **When** the cancellation comment is written, **Then** it has the usual timing lines and no status table.
6. **Given** the rows are written, **When** the total is read, **Then** it equals the sum of the rows, in the same whole-minute form as the other durations, and the rows follow the order in which each status was first entered.

---

### Edge Cases

- A real change among Backlog, Todo, In Progress, Done, and Cancelled gets a timing comment. Todo is included even though the usual path does not stop there.
- The timing record is the comments on the task. A missing comment is not filled in later from memory.
- If the board cannot be reached, the step stops. It does not invent a time or a task number.
- A gap under one minute is recorded as 0 minutes. Longer gaps are whole hours and minutes.
- The issue number in the branch name keeps two tasks with similar titles on different branches. An existing branch for that task is continued even if its name does not match the pattern; it is not renamed and a second branch is not created.
- If a pull request into dev is already open for that branch, the finish step uses it instead of opening another.
- Creating dev copies the current tip of main once. Later commits on main are not copied automatically, and commits already on main are not rewritten.
- This feature does not time each checklist line inside a task, does not store estimates or budgets, does not send reminders, and does not add a separate time product.
- The status table appears only on the closing comment of a merged task. It does not rewrite an older comment. A status with no recorded entry is left out. The status this comment is entering is left out, because that stay has not ended. Repeat visits to one status are added into that status’s single row. The total is the sum of the rows.
- Shopper-facing screens do not change.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The first step that writes files for a board task MUST create exactly one branch from dev, named `issue/<number>-<short-slug>`, and MUST leave that new work off dev until the task is merged.
- **FR-002**: Later steps for the same task MUST use that same branch. A second branch MUST NOT be created. A branch that already exists for the task MUST be continued, not renamed.
- **FR-003**: If dev does not exist, it MUST be created once from the current main line before the task branch. History already on main MUST stay on main and MUST NOT be rewritten.
- **FR-004**: The specification, the plan, and the task breakdown MUST leave the task in Backlog.
- **FR-005**: The step that starts implementation MUST move the task to In Progress and MUST record that start before any product change. The work MUST stay on the task branch.
- **FR-006**: When the specification, the plan, or the task list was written before the branch existed, the implementation step MUST have those files on the task branch together with the new work before the pull request into dev.
- **FR-007**: After an approved review, the finish step MUST open one pull request into dev (or reuse one already open into dev), merge it, move the task to Done, close it as completed, and record the Done timing comment, including the per-status time table and the total from FR-022. The pull request target MUST be dev.
- **FR-008**: A review that is not an approval MUST leave the task In Progress, MUST NOT merge into dev, and MUST NOT mark the task Done.
- **FR-009**: Two tasks worked at the same time MUST have two branches. Unfinished work from either task MUST stay off dev.
- **FR-010**: A typo or build fix that has no board task MAY land directly on dev and does not need a task branch.
- **FR-011**: The first successful move to In Progress MUST add a comment that is the start of work: step name, the status left, In Progress, and the local date and time including the timezone offset, to the minute.
- **FR-012**: Every later saved status change among Backlog, Todo, In Progress, Done, and Cancelled MUST add a comment with the step name, the status left, the status entered, the local date and time with timezone offset to the minute, the time since the previous timing comment, and the time since the first move to In Progress.
- **FR-013**: A step that does not change the status MUST NOT add a status-timing comment.
- **FR-014**: Entering In Progress again MUST keep the original start comment. Later “time since work started” values MUST measure from that first In Progress.
- **FR-015**: A status change that is not saved MUST NOT get a timing comment, and the step MUST stop.
- **FR-016**: If the status was saved and the timing comment was not, the comment MUST be written again and the status MUST NOT be moved backward.
- **FR-017**: Cancelling a task MUST record the timing comment, move it to Cancelled, close it as not planned, and MUST NOT merge its branch into dev.
- **FR-018**: If the task branch cannot merge cleanly into dev, the finish step MUST stop, MUST NOT force the merge, and MUST NOT mark the task Done.
- **FR-019**: If the board cannot be reached, the step MUST stop and MUST NOT invent a time or a task number.
- **FR-020**: The durable time record MUST be the comments on the task. A gap MUST be whole minutes, and a gap under one minute MUST be recorded as 0 minutes.
- **FR-021**: These rules MUST be followed for every later board task without a separate reminder, and MUST keep today’s status names. v1 MUST NOT add a timer per checklist line, an estimate, a budget, a reminder, a separate time product, or a change to shopper-facing screens.
- **FR-022**: The Done timing comment written after a successful merge MUST include, in that same comment, a table of time spent in each status the task entered. Repeat stays in one status MUST be summed into one row. Rows MUST follow the order in which each status was first entered. The table headings MUST be the Russian words «Статус» and «Время», and the total row MUST be labeled «Итого», because that is the language of the person reading the board. The status names in the rows MUST stay the board’s English names. The status this comment is entering MUST NOT have a row. A status that was never entered, and a status with no recorded entry time, MUST be omitted and MUST NOT be given an invented duration. The total MUST equal the sum of the rows and MUST use the same whole-minute form as the other durations. A comment that is not the merged Done comment, including a cancellation, MUST NOT include this table. An older comment MUST NOT be edited to add it.

### Key Entities

- **Board task**: One FoodApp board item. It has a status (Backlog, Todo, In Progress, Done, or Cancelled), a single work branch, at most one open pull request into dev, and the timing comments. Done and Cancelled close it. The other statuses leave it open.
- **Timing comment**: One note on the task for one saved status change. It holds the step name, the status left, the status entered, the local date and time with timezone offset to the minute, the minutes since the previous timing comment, and the minutes since the first In Progress. The first In Progress comment is the start of work and is never replaced. The Done comment after a merge also holds the per-status time table and the total.
- **Task branch**: The one line of work for that task, taken from dev and named `issue/<number>-<short-slug>` when it is created. It stays off dev until an approved review merges it.
- **dev**: The integration line. Task branches are taken from it and merged back into it. If it is missing, it is created once from the current tip of main.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: In a trial of one new task from the first written files through an approved review, there is exactly 1 branch for that task, exactly 1 merged pull request into dev, and the task is Done and closed. That task’s work appears on dev before the merge in 0 cases.
- **SC-002**: In that same trial, 100% of saved status changes have a timing comment with the step, both statuses, a timezone-qualified time to the minute, and both durations. The recorded gaps from the first In Progress comment through the Done comment sum to the time between those two comments, to the minute.
- **SC-003**: In a trial that enters In Progress twice, 100% of later timing comments still measure “time since work started” from the first In Progress comment.
- **SC-004**: In a cancellation trial, the task is closed as not planned, has a timing comment, and contributes 0 merges into dev.
- **SC-005**: When the task branch and dev cannot merge cleanly, dev receives 0 forced updates and the task is not Done.
- **SC-006**: Two tasks worked in the same period produce 2 branches. A typo or build fix with no board task can be completed on dev with 0 task branches.
- **SC-007**: After dev is created from main, main still shows the same history it had before that creation. 0 commits that were already on main are rewritten.
- **SC-008**: On one merged task, the closing comment’s status table has one row for each status that was entered and whose stay has ended, 0 rows for statuses that were never entered, and a total that equals the sum of the rows to the minute. A cancelled task’s closing comment contains that table 0 times.

## Assumptions

- The person reading the board is Andrew. The assistant performs the steps. No new shopper role is involved.
- “The first step that writes files” is the first pipeline step that adds or edits files for that task, usually the specification. Planning and the task breakdown follow on the same branch while the task stays in Backlog.
- Work starts only at the first saved move to In Progress. Creating the branch earlier does not start the clock.
- The clock is the local time of the environment running the step, written with its timezone offset, to the minute.
- Durations are whole minutes. A gap under one minute is 0 minutes.
- The short slug is two to four lowercase hyphenated words taken from the task title. The task number makes the branch name unique.
- An approved review is the existing Approve outcome. Anything else is not an approval.
- Done closes the task as completed. Cancelled closes it as not planned. Backlog, Todo, and In Progress leave it open.
- A typo or build fix with no board task is the same class of tiny fix that already skips a board task today.
- This task’s own specification is written before these rules are in force. FR-006 still puts that specification, the plan, and the task list on this task’s branch when implementation starts.
- Shopper-facing screens, estimates, per-line timers, and a separate time product are out of scope. The status names do not change.
- The person reading the board reads Russian, so the table headings and the total label are Russian. The status names inside the rows stay the English names already on the board.
- A Done comment that was already posted is left as it was. The next merged Done comment is the first one that carries the table, and it counts every closed stay the comments already record.
