# ADR-008 — Repository is public

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

Phase 0 requires branch protection with required status checks. The GitHub
account is on the free plan, where branch protection and rulesets are disabled
for private repositories. The alternative was a private repo with an
unenforced `main`.

## Decision

The repository `danambrose340-ai/calistir-ai` is public. Branch protection on
`main` requires the `required` check, a pull request, linear history and
resolved conversations.

## Consequences

- Source is readable by anyone. Secrets still live outside the tree (local
  keystore, `local.properties`, licence keys), so this leaks design, not keys.
- gitleaks and status checks work on the free tier.
- If the repo must close later, protection must be replaced by a paid plan or
  a self-hosted gate first.

## Rejected

- Private repo without protection: `main` merges unverified.
- Paid plan: not blocking phase 0.
