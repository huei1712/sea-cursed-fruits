#version 120
// Water surface: gentle swell, wave normals are computed per pixel.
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
varying vec3 worldPos;
varying float viewDist;

void main() {
    vec4 world = gbufferModelViewInverse * (gl_ModelViewMatrix * gl_Vertex);
    world.xyz += cameraPosition;
    isWater = (mc_Entity.x > 10007.5 && mc_Entity.x < 10008.5) ? 1.0 : 0.0;
#ifdef SEA_WAVES
    if (isWater > 0.5) {
        float t = frameTimeCounter;
        vec2 p = world.xz;
        float h = 0.5 * sin(dot(p, vec2(0.8, 0.6)) * 1.1 + t * 1.3)
                + 0.3 * sin(dot(p, vec2(-0.6, 0.8)) * 1.9 + t * 1.7);
        world.y += h * 0.05 - 0.05;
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
