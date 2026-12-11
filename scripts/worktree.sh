#!/usr/bin/env bash
# One worktree per agent. Usage: scripts/worktree.sh <phase> <agent-id>
set -euo pipefail
phase="${1:?phase number}"
agent="${2:?agent id}"
branch="phase-${phase}/${agent}"
dir="../.worktrees/${branch//\//-}"
git worktree add -b "$branch" "$dir" main
echo "worktree: $dir"
echo "branch:   $branch"
echo "nightly:  git rebase main"
