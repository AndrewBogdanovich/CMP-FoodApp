---
name: speckit-brainstorm
description: >-
  Brainstorm and shape a feature idea into clear intent before writing a Spec Kit
  specification. Use when the user wants to explore a feature, clarify goals,
  edge cases, or prepare intake for /speckit-specify. Triggers on brainstorm,
  idea dump, feature exploration, or task intake.
---

# Spec Kit — Brainstorm

Turn a rough idea into structured intake ready for `/speckit-specify`.
Do **not** write code or create `spec.md` here unless the user explicitly asks.

## GitHub

This command runs only after the feature has a GitHub issue. Follow **GitHub** in `.specify/memory/constitution.md`: resolve or create the issue on the FoodApp project, store `github_issue` in `.specify/feature.json`, and comment this step on that issue. `tasks.md` does not replace the issue. Brainstorm writes no spec file and does not create a branch.

## Inputs

Use `$ARGUMENTS`, conversation context, and optionally fill from
`specs/prompts/feature-intake.md` / `specs/prompts/brainstorm.md`.

## Steps

1. Restate the problem in one sentence (user value, not tech).
2. Ask only the missing high-impact questions (max 5–7). Prefer:
   - Who is the user / persona?
   - Happy path (step by step)
   - Out of scope for v1
   - Data that must persist vs ephemeral
   - Offline / error / empty states
   - Platforms affected (Android / iOS / both)
3. Propose a short feature name (`kebab-case`, 2–4 words).
4. Produce an **Intake Brief** (template below).
5. End with next action: run `/speckit-specify` with the brief (or refine further).

## Intake Brief template

```markdown
## Intake Brief: <short-name>

### Problem
<1–2 sentences>

### Goals
- ...

### Non-goals (v1)
- ...

### User stories
- As a <user>, I want <capability>, so that <outcome>

### Happy path
1. ...

### Edge cases / errors
- ...

### Data & persistence
- ...

### Open questions
- ...

### Suggested /speckit-specify prompt
<paste-ready paragraph the agent can feed to specify>
```

## Guardrails

- Stay product-focused; defer stack choices to `/speckit-plan`
- Respect `.specify/memory/constitution.md`
- Prefer YAGNI: shrink v1 aggressively
- If the idea is already clear, skip questions and emit the brief immediately
