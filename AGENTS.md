# Working agreement

- Complete one bounded, reviewable step at a time. Stop for the user's review and approval before the next step.
- Do not commit, amend, or push unless the user explicitly requests that action.
- Work on a dedicated work-type branch and stop for the user's review before committing or pushing.
- When the user approves finishing a completed branch, commit and push that branch first, then merge it into `main` and push `main`. This approval authorizes the full sequence; no pull request is required.
- Only merge and push to `main` when the branch's work is complete and approved. Approval of an intermediate step does not authorize finishing the branch.
- Use work-type branch prefixes such as `feature/`, `bugfixes/`, or `chore/`; never `codex/`.
- Inspect Git status first and preserve pre-existing edits.
- Run relevant checks and disclose checks blocked by missing tools or devices.
- This is a native Kotlin Android app. The minimum supported Android API is 31.
- The product tests whether a screen protector's black frame covers active display pixels.
- Never present unvalidated screen geometry or physical-density estimates as exact measurements.
