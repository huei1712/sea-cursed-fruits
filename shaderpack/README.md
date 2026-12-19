# Sea-Cursed Shaders
GLSL 120 shader pack for Iris / OptiFine (Minecraft 1.20.1).
- Sun and moon light with soft shadow maps, sky ambient light, warm torch light
- Water with layered wave normals (sharp crests, domain warping), fresnel sky reflection, depth-based colour, shoreline foam and sun glitter
- Volumetric light shafts through leaves (ray marched through the shadow map; strength and steps in the shader options)
- Swaying grass, flowers and leaves (shadows follow the motion)
- Distance fog, underwater fog, gentle tone mapping, saturation/contrast/vignette options

Install: put `releases/SeaCursedShaders.zip` in `.minecraft/shaderpacks`, then pick it in Video Settings > Shader Packs.
Needs shadows enabled in the shader options; if it is slow, lower the render distance.

- Nether and End have their own lighting (warm infernal glow / violet ambient), no longer dark
- Nether portal swirl, glowing blocks (glowstone, lanterns, magma, froglights...) and flickering lava

`previews/` holds mock renders made with `preview-harness.html` (same maths as the shaders, not in-game screenshots).

`screenshots/` are real in-game captures (Minecraft 1.20.1 + Oculus/Embeddium, software OpenGL). Known issue: the End island is still dark (see end-still-dark.png), the Nether/End override is under investigation.

## Fullbright
Shader options > FULLBRIGHT (and FULLBRIGHT_LEVEL) keeps everything at least that bright, also at night and in caves, including mobs and your hand. `releases/SeaCursedShaders-Fullbright.zip` has it switched on by default.
