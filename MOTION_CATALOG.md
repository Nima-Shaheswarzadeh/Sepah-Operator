# Motion Catalog (`DistinctMotionRegistry`)

Legacy `MotionEngine.contentTransform(...)` now delegates directly to `DistinctMotionRegistry`, and `Modifier.bayganDistinctEntrance(...)` executes genuinely distinct geometry in the Sandbox Motion Lab:

| Preset | Family | Real Mechanism |
|---|---|---|
| `SPRING` | Physics | Interruptible damped spring scale & fade |
| `BOUNCE` | Physics | Low-damping (`0.42f`) overshoot bounce |
| `ELASTIC` | Physics | High-energy (`0.30f`) stretch & vertical settle |
| `FLIP` | 3D | `rotationY` perspective flip (`cameraDistance = 14 * density`) |
| `ROTATION` | Geometry | Angular `rotationZ` sweep with spring settle |
| `PARALLAX` | Depth | Differential enter/exit horizontal translation velocities |
| `STAGGER` | Temporal | Indexed cascade reveal delay (`65ms * index`) |
| `WAVE` | Wave | Sinusoidal vertical & rotational phase displacement |
| `MORPH` | Shape | Animated corner radius (`44dp -> 18dp`) + aspect stretch |
| `REVEAL` | Clip | Radial `CircularRevealShape` clip path |
| `BLUR_TRANSITION` | Optical | API 31+ `Modifier.blur` fade-in settle (graceful fade on API < 31) |
| `MAGNETIC` | Interactive | Touch-tracking pointer offset (`bayganMagneticPointer`) |
| `TILT_3D` | 3D | Real device sensor tilt perspective rotation |
