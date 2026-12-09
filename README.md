# AGLUMO WORD

A Filipino-built, green-themed document editor project based on the open-source WordCraft word processor.

## Upstream source

The upstream WordCraft source is tracked as a Git submodule at `upstream/wordcraft`:

- https://github.com/storytold/wordcraft
- Upstream license: MIT OR Apache-2.0 (dual licensed).
- Keep the upstream license files, notices, and third-party asset attributions intact.

Clone with:

```bash
git clone --recurse-submodules https://github.com/BRGYSIBULAN/DEVWORD.git
```

If already cloned:

```bash
git submodule update --init --recursive
```

## AGLUMO product goals

- AGLUMO green visual identity and original branding.
- Desktop and browser experience.
- Android phone and tablet experience with the same document feature set.
- Offline-first document editing and local saving.
- DOCX import/export and PDF export.
- Touch-friendly ribbon, object selection, positioning, and text wrapping.

## Android status

**Android APK conversion is not yet implemented.** The upstream repository documents native desktop builds and a WebAssembly browser build; it does not currently document a supported native Android target. The browser/WASM build is not the same thing as a native offline Android app.

Android work must first validate the Rust UI framework, Android input/IME, file access, printing/export, local persistence, rendering backend, and build toolchain. Do not advertise an APK as ready until an Android build and real-device tests pass.

## Upstream maintenance

The `upstream/wordcraft` submodule is pinned to a specific upstream commit. Update it deliberately and review upstream changes before adopting them. Keep AGLUMO-specific modifications in this repository's own commits or a documented patch series.

## Licensing

WordCraft is dual-licensed under MIT or Apache-2.0. Its bundled fonts, icons, images, and other assets may carry separate licenses; consult upstream `ATTRIBUTION.md` and the individual asset licenses. ArtCraft branding assets are not part of the general code license and must not be reused as AGLUMO branding.
