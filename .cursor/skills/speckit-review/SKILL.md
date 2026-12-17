---
name: speckit-review
description: >-
  Review Spec Kit feature artifacts and/or implementation against the constitution,
  spec, and plan. Use when the user asks for a reviewer pass, SDD review, architecture
  review after implement, or to check Clean Architecture / SOLID compliance for a feature.
---

# Spec Kit — Reviewer

Read-only review unless the user asks to fix findings.

## GitHub

This command runs only after the feature has a GitHub issue. Follow **GitHub** in `.specify/memory/constitution.md` for resolution and the verdict comment. A missing issue is a critical finding. Do not edit the repo unless the user asks to fix findings. Move the issue to Done and close it only when the verdict is Approve and implement has finished.

## Resolve feature context

1. Read `.specify/feature.json` if present for the active feature directory
2. Else use `$ARGUMENTS` or the newest `specs/<nnn-*>/` folder
3. Load when present:
   - `.specify/memory/constitution.md`
   - `specs/<feature>/spec.md`
   - `specs/<feature>/plan.md`
   - `specs/<feature>/tasks.md`
   - related source under `feature/`, `core/`, `composeApp/`

## Review dimensions

### A. Spec quality
- GitHub issue present (`#N` in the spec header or `.specify/feature.json`)?
- Goals / non-goals clear?
- Acceptance criteria testable?
- Ambiguities left open?

### B. Plan alignment
- Plan matches constitution stack (CMP, Koin, Ktor, SQLDelight, DataStore, MVIKotlin)?
- Module boundaries respected (`feature` ↛ `data`)?

### C. Implementation vs artifacts
- Tasks done / partial / missing?
- Behavior matches acceptance criteria?
- Dead code or speculative abstractions (YAGNI)?

### D. Architecture & code quality
- Clean Architecture dependency rule
- SOLID (especially S and D)
- DRY / KISS / readable naming
- MVIKotlin Store + thin ViewModel pattern
- expect/actual only when needed

## Output format

```markdown
## Review: <feature>

**Verdict**: Approve | Approve with nits | Changes requested

### Critical
- ...

### Suggestions
- ...

### Nits
- ...

### Spec / plan gaps
- ...

### Follow-ups
- [ ] ...
```

Severity:
- **Critical** — wrong layer, broken contract, missing acceptance criterion, constitution violation
- **Suggestion** — clearer design / maintainability
- **Nit** — naming, small polish

## Guardrails

- Do not rewrite large areas unless asked
- Cite concrete files/symbols
- Prefer fewer, higher-signal findings
