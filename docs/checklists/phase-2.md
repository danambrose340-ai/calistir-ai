# Phase 2 checklist

| ID | Requirement | Evidence |
|---|---|---|
| C-01 | States: LOCKED, BIOMETRIC_PROMPT, PIN_PAD, BACKOFF, REAL, DECOY, STEP_UP, BURN | UnlockState, LockMachineTest |
| C-02 | Screen-off always locks from every state | LockMachineTest |
| C-03 | Background > 15 s locks, grace keeps redacted session | LockMachineTest |
| C-04 | Manual lock control | LockMachine.ManualLock |
| C-05 | BIOMETRIC_STRONG only, weak falls to PIN | BiometricGateTest |
| C-06 | Optional biometric+pin step-up | LockMachineTest step-up |
| C-07 | 5 wrong -> 30 s doubling backoff | LockMachineTest |
| C-08 | 10 wrong -> burn offer | LockMachineTest |
| C-09 | Dismissing locks | LockMachineTest |
| C-10 | Three credentials: real, decoy, duress | PinCredentialStoreTest |
| C-11 | Biometric opens last volume | LockMachineTest |
| C-12 | Dismissing locks | LockMachineTest |
| C-13 | Attestation + Play Integrity reported, never blocking | AttestationReporterTest, ADR-012 |
| C-14 | TalkBack labels and failure announcement | PinPadSemanticsTest |
| C-15 | Enrollment invalidation forces PIN | Keystore `setInvalidatedByBiometricEnrollment(true)`, ADR-011 |
| C-16 | Escalation verified on device | LockMachineInstrumentedTest |
