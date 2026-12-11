# Phase 7 checklist

| ID | Requirement | Evidence |
|---|---|---|
| A-06 | Six states, sealed | Mode |
| A-07 | Inference from speed/dwell/activity | ModeEngineTest |
| A-08 | Manual dial holds 15 min, then releases | ModeEngineTest |
| A-09 | Never auto-MOBILE while asleep below fast threshold | ModeEngineTest |
| A-10 | Transition log + thread reopen event | ModeEngineTest |
| — | Promise gate clamps every mode/promise | PromiseGateTest fuzz |
| — | Log capped at 200 | ModeEngineTest |
