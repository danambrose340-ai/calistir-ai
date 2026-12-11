# Phase 12 checklist

| ID | Requirement | Evidence |
|---|---|---|
| F-01 | Two-factor burn, 10 s window | BurnTest |
| F-02 | Keys first, puzzle order | BurnTest |
| F-03 | Fresh empty DB last | BurnSequence |
| F-04 | Purge list incl. clipboard + notifications | BurnSequence |
| F-05 | Partial failure continues | BurnTest |
| F-06 | Duress PIN burns | phase 2 LockMachineTest |
| F-07 | 72 h dead-man | DeadmanTest |
| F-08 | Remote kill MAC + replay window | RemoteKillTest |
| F-09 | Root/frida/emulator/debugger signals | TamperTest |
| F-10 | Signature pin refuses repack | TamperTest |
| F-11 | Daily drift hash, six keys, per-key alert | DriftTest |
| F-12 | Leak report card + grade | LeakReportTest |
| F-13 | Attestation export source | IntegrityReporter (phase 2) |
| F-14 | Burn under 4 s harness | device run |
| F-15 | USB guard locks | phase 15 |
| F-16 | Decoy survives a read | phase 4 decoy tests |
