# Phase 0 checklist

| ID | Requirement | Evidence |
|---|---|---|
| U-01 | Every module compiles and has at least one passing test | `./scripts/acceptance/phase-0.sh` log, test reports |
| U-02 | CI fails on a planted token violation, a planted banned dependency and a planted secret | three negative runs in the acceptance log |
| U-03 | ADR-001…005 merged, branch protection on `main`, acceptance green | ADR files, `gh api` output, acceptance log |
