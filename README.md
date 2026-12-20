<p align="center">
  <img src="assets/valhall_native_banner.png" alt="TANK5 Native Optimizer — Dimensity 9400e / Immortalis G720" width="100%">
</p>

# TANK5 Native Optimizer

**TANK5 Native Optimizer** is a device-focused Android build based on **Valhall Native** (GPL-3.0), targeting the 8849 TANK 5 with MediaTek Dimensity 9400e / Immortalis-G720. It retains the upstream ARM Mali / Immortalis Vulkan stack while adding exact device identification, safer driver defaults, Traditional Chinese UI vocabulary, a TANK5 launcher identity, and diagnostics for Vulkan / Android thermal / battery state.

The wider Valhall Native engine supports ARM Mali & Immortalis GPUs across MediaTek Dimensity/Helio, Google Tensor and Exynos Mali. TANK5-specific behavior is kept behind the `.tank5` application ID so other variants retain their upstream branding and behavior.

> **Disclaimer:** Valhall Native does **not** include games, cryptographic keys, BIOS, or firmware. Users must provide legally obtained backups and system files from their own hardware. Not affiliated with Arm Ltd.

---

## Key Features / Características principales (v2.2.0)

* **Peanuts Native `0.2.2.1` Core Base (282 Profiles):**
  * Rebased onto **Peanuts Native 0.2.2.1**, bringing upstream fixes for MediaTek touch crashes (`#2803` in Super Mario Odyssey), SSBU local wireless discovery, *Minecraft Dungeons II* GPU hangs, and cleaner profile/importer handling.
* **Built-in ZeroFG & LSFG Frame Generation:**
  * Integrated **ZeroFG** (`Apache-2.0`, `Fixed 2x` / `Adaptive`) alongside LSFG in Graphics settings with lightweight Mali synchronization barriers (`zfg_barrier`) and proper `env_switches.tsv` registration.
* **ARM Mali / Immortalis Vulkan Optimization Stack:**
  * AHardwareBuffer dmabuf guest memory aliasing (`VK_EXT_map_memory_placed` fallback) with tuned memory budgets and 6–8 GB **Anti-OOM Guard** (`DM_MEM_FILEBACK`).
  * GPU compute `BC1–BC3 → ASTC` transcoding (`vka_bc_copy_b2t_gpu`) + multi-threaded CPU BC decode (`vka_bc_decode_linear_mt`) in `copy_bt()`.
  * TBDR render-pass optimizations (`DM_VK_MALI_LOAD_DC=1`, scoped pass barriers, `vka_ub_defer`, 4-way set-associative texture view memo, off-prime background shader compilation) + **Thermal Guard** (`DM_VK_THERMAL_BG_C=72`).
  * Hardware errata guards for Mali-G615/G715 (`DM_VK_MALI_NO_AFBC`, `DM_VK_MALI_KEEP_RTVIEW`, Arm Erratum 3786926) and clear driver guidance when `MaliSX2` detects unsupported `Immortalis-G925` / `Mali-G725` GPUs (`System` / `PanVK`).
  * Title-specific Mali fixes integrated:
    * **Metroid Prime Remastered** (`010012101468C000`): `vs-to-cs` vertex-store emulation, 3D *Z-slabs* deswizzle, CPU `BC6H` decode, and automatic `MaliSX2` profile.
    * **Crash Team Racing Nitro-Fueled** (`0100F9F00C696000`): audio thread priority boost (`nice -16`) + audio clock fix (`PN_AUDIO_FOLLOW=0`) eliminating race dropouts.
    * **Trails in the Sky 1st Chapter** (`01002C9022770000`): `upload_bands_gw()` band-overlap texture upload optimization to avoid heavy 21 MB/frame CPU stalls.
    * **Tears of the Kingdom** (`0100F2C0115B6000`), **Breath of the Wild** (`01007EF00011E000`), **Echoes of Wisdom** (`01008CF01BAAC000`), and **Super Mario Odyssey** (`0100000000010000`).
* **SoC Auto-Optimization & Bundled MaliSX2 `Valhall Fix v4`:**
  * Automatically detects the SoC/GPU tier (High-End, Mid-Range, Entry Mali) and fetches remote per-title tuning updates from `mali_profiles.json` while always letting manual settings and `env.txt` win.
  * Bundles **MaliSX2 0.7.0 (Valhall Fix v4)** with UK 1.18 `MEM_ALLOC` fallback (Dimensity 8000/8100 / Mali-G610), pre-extracted automatically on app launch / *GPU driver* on compatible Mali Valhall & 5th-Gen GPUs (`G310–G720`), and auto-enabled for **BOTW**, **TOTK**, **Super Mario Odyssey**, **Echoes of Wisdom**, and **Metroid Prime Remastered**.
* **Valhall Forge UI, In-App Compatibility & Movable HUD:**
  * Deep Obsidian + Amber Gold + Glacial Ice dark/light themes (**Valhall Forge** & **Valhall Frost**), distinct forged Home header buttons, hardware summary pill (`SoC · GPU · Vulkan · Active Driver`), clean bottom controller key hints (`A`, `Y`, `X Settings`), and direct access to the Valhall Compatibility Portal.
  * **In-App Compatibility Card (`CompatDb`):** 24h cached compatibility lookup on every game page showing status, FPS, recommended driver, one-tap **Apply recommended setting**, and portal link.
  * **Movable HUD Overlay:** Hold the in-game HUD for **0.5 s** to drag it freely without accidental taps, saved per preference with a Reset button in HUD settings (`Bar`, `Mini`, `Card`, `Classic`).
  * **1-Click Mali Diagnostics** report sharing + built-in **GPU Driver Manager** (`DriverFetch`).
* **Experimental Tester Channel:**
  * Opt-in `-expN` pre-release channel (`docs/EXPERIMENTAL_RELEASES.md`) for targeted community testing before general release.

---

## TANK 5 / Dimensity 9400e development

This fork has a dedicated target lane for the 8849 TANK 5 (Dimensity 9400e / MT6989T-e / Immortalis-G720 MC12). The hardware identity helper distinguishes MT6989T-e from MT6989 (Dimensity 9300) and MT6991 (Dimensity 9400), and deliberately does not infer MC12 from a generic G720 renderer string.

The target is currently in **CI bring-up and hardware-identification validation**. G720 MC7/MC8 community reports are not treated as MC12 measurements. Android system Vulkan remains the safe default; custom MaliSX2 is only eligible, not guaranteed, and experimental PanVK is never forced automatically.

See [TANK 5 engineering and validation notes](docs/TANK5_9400E_G720_MC12.md). The `tank5-android.yml` workflow builds a debug launcher/UI APK with a fake pack engine for CI validation; this artifact is not a playable release until the native packer, real build kits and on-device tests are complete.

---

## TANK5 0.1.2 field-test dashboard

The 0.1.2 build adds a dedicated **TANK5 Control Center** under Settings → Help. It shows the phone/SoC/GPU identity, available RAM, selected Vulkan driver, last collected Vulkan readiness summary, Android thermal status and battery-cell temperature. It also opens the full Vulkan Readiness check and the standalone graphics self-test, and can copy/share a complete diagnostic report.

The screen is evidence-aware: it distinguishes renderer-reported GPU information from SoC-inferred Immortalis-G720 information, never claims to read GPU-die temperature from battery telemetry, and keeps the system Vulkan driver as the safe default until TANK5 game testing is completed. It does not automatically enable MaliSX2 or experimental PanVK.

## TANK5-specific behavior

- **Device identity:** recognizes MT6989T-e / MT6989T as Dimensity 9400e, distinguishes MT6989 (Dimensity 9300) and MT6991 (Dimensity 9400), and never infers MC12 from a generic G720 renderer string.
- **Conservative GPU driver policy:** Android's system Vulkan driver remains the automatic default on TANK 5. The bundled MaliSX2 driver can still be selected manually, but is not automatically installed for BOTW / TOTK / Odyssey until a physical TANK 5 validation run exists.
- **Evidence-aware diagnostics:** the report separates renderer-reported GPU data from SoC-inferred G720 family, and includes system Vulkan readiness facts, Android thermal status, battery-cell telemetry, supported ABIs and build fingerprint. Battery temperature is not described as GPU-die temperature.
- **TANK5 identity and UI:** dedicated T5 launcher/in-app emblem, navy/cyan/amber palette, Traditional Chinese localization for common navigation/settings terms, and no Banana Native easter-egg counter/background in the TANK5 variant.
- **Packaging:** full ARM64 Prepare-engine workflow validates APK signature, package/version metadata, zipalign and all packaged ARM64 ELF PT_LOAD 16 KiB alignment.

Traditional Chinese localization is intentionally incremental: labels present in the translation map are translated; unmatched upstream text may remain English. No physical TANK 5 runtime, game compatibility or performance result is claimed until it has been tested on the device.

---

## Support & Community / Comunidad y Apoyo

* **Repository & Releases:** https://github.com/NeeKinG-bot/valhall-native
* **Mali Compatibility Explorer:** https://neeking-bot.github.io/valhall-native/ ([COMPATIBILITY.md](COMPATIBILITY.md))
* **Telegram Community:** https://t.me/+8hu4DaOdrIw5NDJh
* **Bug Reports & Logs:** https://github.com/NeeKinG-bot/valhall-native/issues
* **Voluntary Support (100% Free Forever, Zero Paywalls):** https://ko-fi.com/neeking

---

## Credits & License

Valhall Native is released under **GPL-3.0**.

* **Valhall Native (Mali Fork):** Maintained by **NeeKinG**
* **Bundled Mali GPU Driver:** **MaliSX2 0.7.0 (Valhall Fix v4)** (`Copyright (c) 2026 ARMSX2 and bmdhacks`, **MIT License**, https://github.com/bmdhacks/malisx2) built with **Mesa** (`MIT`), patched for Valhall Native (classic Mesa Valhall compiler default, cross-subqueue barrier fix, AFBC+CRC/multi-mip fixes, and UK 1.18 `MEM_ALLOC` fallback — special thanks to **DaviD Benner** for log diagnosis and fallback proposal).
* **Optional Experimental Mali Driver:** **Valhall-PanVK v4.5 (Experimental)** (Mesa `27.0.0-devel` + **Kraid** shader compiler + stock Arm `kbase`, PGO-tuned with Phase 1 stability audit fixes and safe full L2/LSC cache flush) — [Download `valhall-panvk-v4.5`](https://github.com/NeeKinG-bot/valhall-native/releases/tag/valhall-panvk-v4.5).
* **Frame Generation:** **ZeroFG** (`Apache-2.0`) and `lsfg-vk` / **Eden** components (`GPL-3.0-or-later`).
* **Upstream Lineage:** Fork of **Peanuts Native** (`igawa6`, GPL-3.0) and **Banana Native** (`moceure`, GPL-3.0), based on **nxnative** (`seedds`, MIT).
* See [UPSTREAM_README.md](UPSTREAM_README.md), [android/NOTICE.md](android/NOTICE.md), and [dm/third_party/README.md](dm/third_party/README.md) for full upstream documentation and third-party licenses.
