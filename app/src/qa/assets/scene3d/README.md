# Cat reference asset — QA only

- Title: Animated Animales Low Poly / Animal Pack Vol.2
- Author: Quaternius
- Source: https://opengameart.org/content/animated-animales-low-poly
- License: CC0 1.0 (https://creativecommons.org/publicdomain/zero/1.0/)
- Archive entry: Animal Pack Vol.2 by @Quaternius/FBX/Cat.fbx
- SHA-256: 24d03762bcbcdf5414516354b0d80c6580a0ffd7b5abe4d8edd26ad7bf7a0db5
- Changes: none; extracted unchanged from author-provided archive.

This is a low-poly reference candidate for test builds only, not a final art selection. Its rig, clips, format conversion, visual quality and compatibility have not been verified; it is not connected to the renderer and is stored under docs/3d-redesign/reference, not shipped in any APK.

## Static mesh for renderer proof

`cat_mesh.bin` is a derived triangulation of the author’s `OBJ/Cat.obj` from the same CC0 archive. It is normalized, flat-shaded with colors assigned by material name, and interleaves little-endian float32 xyz/rgb. Six vertices form an added seabed plane. It contains no skeleton or animation; the FBX remains a reference only. This is a QA demonstration, not final artwork.

## Animated QA cat

`cat_animated.glb` derives from `client/src/models/cat.glb` in https://github.com/NoahSurprenant/pspsps (MIT, copyright Noah Surprenant; see LICENSE-NOAH-MIT.txt). That model is derived from Kenney Cube Pets (CC0 1.0): https://kenney.nl/assets/cube-pets. The model has node animations (not a skinned skeleton): idle, walk, sit, sleep, wave, meow and dance. We added unlit glTF materials by mesh-name suffix; geometry and animations are unchanged. The model is a technical placeholder, not the final approved-quality cat.

Original GLB SHA-256: f50aa959896ba520be60398ed8d3be939d81d63b0960b07efe7e29aadacee832
Modified GLB SHA-256: 255328fa16c7d87193625be535a653a65a871bf5ec3f88d5441a74f647f4b443

## Experimental Ocean world

`ocean_world.glb` is produced by `tools/make_ocean_scene.py` from the animated cat above. The script creates original simplified geometry for seabed, rocks, coral, plants and bubbles, then packages it with the cat and its existing animations. This is an unfinished QA prototype, not the approved final visual design.

## External environment assets

Two CC0 rocks from Kenney Nature Kit 2.1 are merged into the Ocean QA scene, with placement and scale adjusted; original GLBs, license and hashes are in `kenney-nature/`. Palm, tree and flower are available for later environments but are not yet placed. The merging tool handles a restricted subset of static glTF and rejects unsupported features. Scene rendering and artistic quality remain unverified.

## Additional theme-world prototypes

`tools/make_theme_world.py` builds Sakura and Synthwave scene prototypes around the same animated cat, using original simple geometry plus CC0 Kenney props. Sakura includes blossoms and lanterns; Synthwave includes a sunset, skyline and palms. These QA scenes are unfinished, have not been visually verified, and do not represent final approved fidelity.

## Cyber and Arcade QA worlds

The same generator also creates simple placeholder geometry for Cyber (street, towers, glowing signs) and Arcade (platform, towers, coins). Each is wired to its matching theme only in QA. These worlds and the renderer are not yet visually verified.

## Holo, Ember and Gold QA worlds

The generator also creates initial geometric QA scenes: a holo deck with beacons, an ember stone shelter, and a gold gallery. They remain placeholders, are not final art, and have not been visually verified.

## Remaining five theme-world prototypes

`tools/make_theme_world.py` now also generates early QA-only Noir, Glass, Nothing, Brutal and Matrix scenes using original simple geometry. The complete set covers the 13 current skin IDs in QA; the placeholder cat and geometric environments are not the approved final designs. The earlier eight were captured on an API 30 emulator in GitHub run 50001554966 after disabling expensive QA-only effects; a nonblank image is not evidence of animation quality, phone compatibility or production readiness. The five additions, per-world clear colors, controls and full 13-world integration require their own capture and review. Public builds still use the existing fallback.
