# Window Resize Fix (Iris & Distant Horizons) — Fabric port

Fabric port of the NeoForge-only "irisscalefix" mod (aimZG,
github.com/Zolo101/RenderScale/issues/59, MIT). No public source existed for
that mod; this was rebuilt by decompiling `irisscalefix-1.3.1.jar` with CFR
and reimplementing the same mixins against the Fabric build of Iris, whose
render-target API had moved from raw GL texture ints to `GpuTexture` objects
by the time this was written (Iris 1.11.2+mc26.2, Minecraft 26.2).

## What it fixes

Iris only re-attaches Minecraft's depth texture to its render targets when a
version counter bumps, and that counter only reports "this target replaced
its buffers" — it can't report "this is a *different* target now" (e.g. after
a window resize swaps Minecraft's main render target for a new one). Iris and
Distant Horizons both hit this, producing streaky/garbled rendering after a
resize until the shader is reloaded. Four small mixins:

- `MixinRenderTargets` — forces the version-counter mismatch when the depth
  texture reference actually changed, so Iris's existing recreate path runs.
- `MixinGlFramebuffer` — detaches the old depth attachment before attaching
  the new one (guards against GL driver texture-id reuse leaving a stale
  framebuffer-completeness cache).
- `MixinDHCompatInternal` (×2 injects) — same reattach-on-change fix and a
  cached-size check for Distant Horizons' own depth texture.

Each fix can be disabled independently via `config/irisscalefix.properties`
(created on first launch, hot-reloaded).

## Rebuilding

Targets Minecraft 26.2 / Fabric Loader 0.19.3. `build.gradle` points
`compileOnly` at a specific installed Iris jar path — update that path (and
the mixin target signatures, if Iris's `RenderTargets`/`GlFramebuffer`
classes change shape again) before rebuilding against a newer Iris version.

```
./gradlew build
```

Output: `build/libs/irisscalefix-fabric-<version>.jar`

## License

MIT, matching the original mod. See `LICENSE`.
