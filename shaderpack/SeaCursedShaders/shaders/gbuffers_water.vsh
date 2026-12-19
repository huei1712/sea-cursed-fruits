#version 120
// Water surface: broad swell only. Fine ripples are done per pixel in the fragment shader.
#define SEA_WAVES
attribute vec4 mc_Entity;
uniform mat4 gbufferModelView;
uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float isWater;
varying float isPortal;
varying vec3 worldPos;
varying float viewDist;

void main() {
    vec4 world = gbufferModelViewInverse * (gl_ModelViewMatrix * gl_Vertex);
    world.xyz += cameraPosition;
    isWater = (mc_Entity.x > 10007.5 && mc_Entity.x < 10008.5) ? 1.0 : 0.0;
    isPortal = (mc_Entity.x > 10089.5 && mc_Entity.x < 10090.5) ? 1.0 : 0.0;
#ifdef SEA_WAVES
    if (isWater > 0.5) {
        float t = frameTimeCounter;
        vec2 p = world.xz;
        float h = exp(sin(dot(p, vec2(0.8, 0.6)) * 0.6 + t * 0.9) - 1.0)
                + 0.6 * exp(sin(dot(p, vec2(-0.5, 0.87)) * 0.95 + t * 1.15) - 1.0);
        world.y += h * 0.07 - 0.09;
    }
#endif
    worldPos = world.xyz;
    world.xyz -= cameraPosition;
    vec4 vpos = gbufferModelView * world;
    viewDist = length(vpos.xyz);
    gl_Position = gl_ProjectionMatrix * vpos;
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor = gl_Color;
}
