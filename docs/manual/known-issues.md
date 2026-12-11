# Known issues

- ATLAS needs network and a restricted key; it is opt-in.
- WhatsApp bridge depends on Baileys upstream; watchdog falls back to SMS.
- Robolectric cannot load the SQLCipher Android binaries on the JVM; those
  suites are device-only.
