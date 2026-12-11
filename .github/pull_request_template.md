## What and why

<!-- one paragraph; link the phase file and issue -->

## Scope check

- [ ] Phase scope only (no bonus features)
- [ ] ADR added for any new colour/radius/font/shadow/SDK or reduced scope
- [ ] Contract stub + test landed before implementation
- [ ] No edits outside the owned module

## Plaintext surface

- [ ] No new plaintext at rest
- [ ] New files/paths covered by the surface inventory if relevant

## Evidence

- [ ] `./gradlew quality` green (paste tail)
- [ ] `:test:screenshot:verifyPaparazziDebug` green, six themes
- [ ] 320/360/411/480 dp matrix rendered
- [ ] Security sign-off if keys/storage/network touched

## Definition of Done

- [ ] Clean build
- [ ] Unit + integration green
- [ ] Contrast lint green
- [ ] Phase log updated
- [ ] Demoed to orchestrator
