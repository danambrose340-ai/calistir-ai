# Contributing

## Ground rules

- One worktree per agent, branch `phase-N/<agent-id>`, rebased nightly on
  `main`. Never two agents in one module.
- Contract-first: a shared interface lands as a stub and a test before feature
  code uses it.
- No agent edits outside its module. Cross-module needs are a contract PR.
- Scope is not reduced without an ADR. New colour, radius, font, shadow or SDK
  needs an ADR.
- There is no state with recoverable plaintext outside a live unlocked
  session. When in doubt, protect that.

## Local checks (same as CI)

```sh
./gradlew quality
python3 scripts/acceptance.py --phase N
```

`quality` = assembleDebug, unit tests, detekt, module graph, detoken lint,
contrast lint, secret scan, cargo test, cargo clippy `-D warnings`.
Screenshots: `./gradlew :test:screenshot:recordPaparazziDebug` after visual
changes, then `verifyPaparazziDebug` in CI.

## PRs

Use the PR template. A PR is mergeable only with: green CI, six theme
snapshots, the 320–480 dp matrix, updated phase log, ADR if scope or law
changed, and security sign-off when keys, storage or network were touched.

## Branches

`phase-N/<agent-id>` from `main`, one agent per worktree
(`scripts/worktree.sh N agent-id`), rebased on `main` nightly. Merge is
squash-only; the branch is deleted after merge.

## Commits

`area: imperative summary` — one concern per commit, `area` is the module
without the colon (`core-crypto`), body says what was verified and how and
which checklist IDs are ticked. No emoji, no "wip" on a PR branch. The
template lives in `.gitmessage`.
