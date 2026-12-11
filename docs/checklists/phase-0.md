# Phase 0 checklist

| ID | Requirement | Evidence |
|---|---|---|
| U-01 | Every module compiles and has at least one passing test | `quality` green: docs/evidence/quality.log; 31 modules, test reports under `**/build/test-results` |
| U-02 | CI fails on a planted token violation, a planted banned dependency and a planted secret | docs/evidence/planted-violations.log (all three exit 1) |
| U-03 | ADR-001…005 merged, branch protection on `main`, acceptance green | docs/adr/ADR-001…005, `gh api repos/:owner/:repo/branches/main/protection`, docs/evidence/acceptance.log |
