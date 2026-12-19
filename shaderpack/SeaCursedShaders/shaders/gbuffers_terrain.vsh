#version 120
// Terrain with swaying grass, flowers and leaves.
#define WAVING
attribute vec4 mc_Entity;
attribute vec2 mc_midTexCoord;
uniform mat4 gbufferModelView;
uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;

void main() {
    vec4 pos = gl_ModelViewMatrix * gl_Vertex;
    vec4 world = gbufferModelViewInverse * pos;
    world.xyz += cameraPosition;
#ifdef WAVING
    float id = mc_Entity.x;
    float weight = 0.0;
    if (id > 10030.5 && id < 10031.5) {
        weight = (gl_MultiTexCoord0.t < mc_midTexCoord.t) ? 1.0 : 0.0; // only the upper half moves
    } else if (id > 10017.5 && id < 10018.5) {
        weight = 0.6;
    }
    if (weight > 0.0) {
        float t = frameTimeCounter;
        world.x += sin(t * 1.7 + world.z * 0.8 + world.x * 0.5) * 0.07 * weight;
        world.z += cos(t * 1.3 + world.x * 0.7 + world.y * 0.3) * 0.05 * weight;
        world.y += sin(t * 2.1 + world.x + world.z) * 0.015 * weight;
    }
#endif
    world.xyz -= cameraPosition;
    gl_Position = gl_ProjectionMatrix * (gbufferModelView * world);
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor = gl_Color;
}
