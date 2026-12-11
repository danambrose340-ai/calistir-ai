# Phase 13 checklist

| ID | Requirement | Evidence |
|---|---|---|
| P-01 | Every channel behind MessageSource | adapter:* sources |
| P-02 | Capability flags are data | SourceCapabilities |
| P-03 | SMS via RoleManager | SmsRoleTest |
| P-04 | Bridges injectable, watchdogged | WatchdogAdapter |
| P-05 | Death alert within 60 s | AdapterSupportTest |
| P-06 | Adapter error never crashes core | guardedDeliver test |
| P-07 | SMS fallback automatic | SourceRegistryTest |
| P-08 | Watchdog backstop on send | send returns Failed |
| P-09 | Per-channel status surfaced | SourceStatus |
| P-10 | Channel security mark per thread | thread channel column |
