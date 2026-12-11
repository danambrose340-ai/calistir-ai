# Phase 8 checklist

| ID | Requirement | Evidence |
|---|---|---|
| H-01 | Intent covers eight classes + unknown | IntentClassifier, tests |
| H-02 | Unknown routes to deck | ReplyEngineTest |
| H-03 | Voice model from sent history | VoiceProfile, BlindAbTest |
| H-04 | Per-customer codebook from own words | Codebook |
| H-05 | CLEAR/STREET/PARANOID | CrypticLevel, applied in engine |
| H-06 | PARANOID emits no quantity or time | ReplyEngineTest paranoid |
| H-07 | A auto-send, B draft, unknown hold | ReplyEngineTest |
| H-08 | Envelope clamping per mode | ReplyEngineTest dark |
| H-09 | Below-floor haggling escalates | haggleDecision |
| H-10 | Generation is clamped, never raw | gate applied before routing |
