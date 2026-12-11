# ATLAS key handling

- Create the key in the Play console, restricted to `ai.calistir` plus the
  release SHA-1 and the debug SHA-1 for local builds.
- Put the value in `feature/map/src/main/res/values/keys.xml` (untracked) or a
  build-config injection; `strings.xml` keeps the placeholder.
- Billing budget alert at 70% of the monthly Maps cap; the app never calls
  Google during WIRE navigation.
- If the key stops working the theme is still selectable: ATLAS shows the ink
  ground and the overlay keeps drawing, then the notice says "online only".
