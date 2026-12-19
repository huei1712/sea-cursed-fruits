#version 120
// Terrain: swaying foliage + data for sun/shadow lighting.
#define WAVING
attribute vec4 mc_Entity;
attribute vec2 mc_midTexCoord;
uniform mat4 gbufferModelView;
uniform mat4 gbufferModelViewInverse;
uniform mat4 shadowModelView;
uniform mat4 shadowProjection;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying vec3 normal;     // view space
varying vec3 shadowPos;  // shadow clip space (undistorted)
varying float viewDist;
varying float emissive;   // 1 = glowing block, 2 = lava
varying vec3 wpos;        // absolute world position

void main() {
    vec4 world = gbufferModelViewInverse * (gl_ModelViewMatrix * gl_Vertex);
    world.xyz += cameraPosition;
    float id = mc_Entity.x;
    float weight = 0.0;
#ifdef WAVING
    if (id > 10030.5 && id < 10031.5) weight = (gl_MultiTexCoord0.t < mc_midTexCoord.t) ? 1.0 : 0.0;
    else if (id > 10017.5 && id < 10018.5) weight = 0.6;
    if (weight > 0.0) {
        float t = frameTimeCounter;
        world.x += sin(t * 1.7 + world.z * 0.8 + world.x * 0.5) * 0.07 * weight;
        world.z += cos(t * 1.3 + world.x * 0.7 + world.y * 0.3) * 0.05 * weight;
        world.y += sin(t * 2.1 + world.x + world.z) * 0.015 * weight;
    }
#endif
    wpos = world.xyz;
    emissive = (id > 10099.5 && id < 10100.5) ? 1.0 : ((id > 10100.5 && id < 10101.5) ? 2.0 : 0.0);
    world.xyz -= cameraPosition;

    vec4 vpos = gbufferModelView * world;
    viewDist = length(vpos.xyz);
    gl_Position = gl_ProjectionMatrix * vpos;

    // plants and leaves are lit as if facing up, so they do not turn black on the shaded side
    bool foliage = (id > 10030.5 && id < 10031.5) || (id > 10017.5 && id < 10018.5);
    vec3 n = foliage ? vec3(0.0, 1.0, 0.0) : gl_Normal;
    normal = normalize(gl_NormalMatrix * n);
    vec3 wn = mat3(gbufferModelViewInverse) * normal;
    vec4 sp = shadowProjection * (shadowModelView * (world + vec4(wn * 0.08, 0.0)));
    shadowPos = sp.xyz;

    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor = gl_Color;
}
