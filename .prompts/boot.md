Worktree /home/calistiryoufuck/wt-aaa. Own ONLY: app MainActivity, new app BootSplash.kt, feature/lock WindowSurface.kt, app res icons/values. No git.
1) BootSplash: 400 ms hard-cut wordmark + stepped hairline, tokens only; MainActivity skips under reduce-motion. MUST use design components, no material3 imports in app.
2) MainActivity uses WindowSurface.secure(window) + neutralRecents(this); adapt WindowSurface signature, keep SurfaceTest compiling.
3) Adaptive launcher icon (foreground brackets/slash, monochrome), manifest icon.
4) Verify: :app:assembleDebug, :feature:lock:testDebugUnitTest, detektAll, material/detoken/overflow lints. Report. No git.
