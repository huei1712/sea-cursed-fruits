#version 120
// Animated water surface.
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

void main() {
    vec4 pos = gl_ModelViewMatrix * gl_Vertex;
    vec4 world = gbufferModelViewInverse * pos;
    world.xyz += cameraPosition;
    isWater = (mc_Entity.x > 10007.5 && mc_Entity.x < 10008.5) ? 1.0 : 0.0;
#ifdef SEA_WAVES
    if (isWater > 0.5) {
        float t = frameTimeCounter;
        float w = sin(world.x * 1.3 + t * 1.6) * 0.5 + cos(world.z * 1.7 + t * 1.2) * 0.5
                + sin((world.x + world.z) * 0.7 + t * 0.9) * 0.4;
        world.y += w * 0.035 - 0.03;
    }
#endif
    worldPos = world.xyz;
    world.xyz -= cameraPosition;
    gl_Position = gl_ProjectionMatrix * (gbufferModelView * world);
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor = gl_Color;
}
