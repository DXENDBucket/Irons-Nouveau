# Third-party notices

The code of Iron & Nouveau is licensed under the MIT License in `LICENSE`, copyright 2026 EndXiom. That license does not relicense its dependencies or referenced upstream assets.

## Gradle wrapper

`gradlew`, `gradlew.bat` and `gradle/wrapper/gradle-wrapper.jar` are Gradle wrapper components. Their original copyright and Apache-2.0 notices are retained. The wrapper JAR also contains `META-INF/LICENSE`; a copy is provided at `gradle/wrapper/LICENSE`.

## Runtime dependencies

Wind's Spellbooks is an optional runtime integration. Its installed classes and resource identifiers are referenced directly; no Wind classes, assets, dependency JAR or decompiled source are redistributed. The upstream project page declares All Rights Reserved, while the inspected JAR metadata declares MIT; this project does not rely on the latter to redistribute upstream content.

Ars Nouveau, Iron's Spells 'n Spellbooks and their dependencies are installed separately and remain under their respective licenses. Optional integrations are also installed separately. No dependency mod JARs are included in this repository or shaded into the Iron's Nouveau release JAR.

Glyph models reference Iron's installed scroll models and textures by resource identifier. Those upstream resources are not copied into this repository and are not covered by this project's MIT license.

The project icon was generated specifically for Iron & Nouveau (then named Iron's Nouveau) using an image-generation tool. Its original generation prompt is documented in `docs/icon-generation.txt`.

## Apprentice Codex — native behavior adaptations

MistActors adapts player movement/particle handling from Apprentice Codex to non-player recipients. Ice-, Fire-, Lightning- and Holy-school adapters also adapt native payload initialization, placement, dash timing, gun magazine scheduling, native device initialization, holy target selection/placement, detached continuous callbacks, item-locked repair, physical mana restoration, native curved-ray channel semantics, shield defense activation/payment routing, virtual phalanx guarding for non-player recipients, celestial star fan/moon launch initialization, and Ender beam placement/charge scaling mana slash initialization/lifetime growth, and personal shelf placement/ownership setup, remote-eye state initialization, grimoire manifestation placement and magnet resource routing, single-use blink/anchor initialization, temporary tunnel geometry, flight-core setup and hovering-staff target selection/payment, Evocation bow lifecycle and anchored native blade/feather execution, native turret placement/restocking and bound-weapon grant/ammunition routing, anchored silent/assault firearm execution and native Fujin blade emission, while invoking the upstream implementations. Original source: https://github.com/hexqua/apprentice_codex (1.0.0; verified against 1.0.1 release). No original assets are copied.

MIT License

Copyright (c) 2026 Aquid

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

The additional Tiro Volley, Search Beacon and Tamer's Pocket integration invokes Apprentice Codex native spawning, rendering, search and pet serialization at runtime. No upstream classes, textures or models are bundled. Scoped hooks only redirect execution geometry and preserve the original owner.

Apprentice Codex evocation equipment batch: Edge Dancer, Linear Build and Call Broom are integrated through runtime references to the installed native mod. No native implementation, models or textures are redistributed. See docs/apprentice-evocation-final.md.

Apprentice Codex nature batch references native Healing Bloom, Graced Rain, Heavenly Fist and Terra Resonance at runtime. Native assets, entities, processing recipes and rendering remain supplied by the installed mod; no upstream assets or implementations are bundled. See docs/apprentice-nature.md.

Nature utility adapters reference Apprentice’s Codex Harvest Moon, Earth Forge and Treasure Divination at runtime, including native harvesting/placement jobs and treasure scan messages. No upstream implementation or assets are embedded.

Nature machine adapters reference Apprentice’s Codex Tiny Lumberjack, World Flatter and Grind Runner entities and native tool/processing callbacks at runtime. Their upstream models, animations, textures and implementation are not embedded.

Nature alchemy adapters reference Apprentice’s Codex Compound Phial, Extract Potion, Alchemist’s Flask helpers and vanilla potion payloads at runtime. Upstream potion models, textures, renderers and implementation are not embedded.

Apprentice Codex eldritch adapters reference the installed native Deep Sensor effect/listener, Spectral Wing player lifecycle, and Echo Arrow projectiles/core at runtime. No native implementation, models, textures, sounds or rendering code are bundled. See docs/apprentice-eldritch.md.

Apprentice Codex Moon Light and Mana Transcription integrations invoke native weapon/cut completion, counterspell, enchantment selection, experience and inventory operations at runtime. Their upstream implementation, renderers, models, textures and sounds are not bundled. See docs/apprentice-moon-transcription.md.

Apprentice Codex eldritch completion references native Palette Shift reception, Echo Cast equipment state, Otherworld Lens placement/session/client culling controller, and the optional native Malum Soul Conversion bridge at runtime. No upstream or Malum implementation or assets are bundled. See docs/apprentice-eldritch-final.md.
