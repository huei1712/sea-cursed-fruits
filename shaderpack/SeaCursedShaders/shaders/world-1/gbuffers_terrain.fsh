#version 120
//#define FULLBRIGHT
#define FULLBRIGHT_LEVEL 0.9 // [0.6 0.75 0.9 1.0]
// Nether: no sun, so light the world with warm, soft ambient glow + strong torch/lava light.
uniform sampler2D texture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float far;
uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying vec3 normal;
varying float viewDist;
varying float emissive;
varying vec3 wpos;

void main() {
    vec4 tex = texture2D(texture, texcoord);
    if (tex.a < 0.1) discard;
    vec3 albedo = tex.rgb * glcolor.rgb;
    vec2 lm = clamp((lmcoord - 0.0313) / 0.9375, 0.0, 1.0);

    vec3 wn = normalize(mat3(gbufferModelViewInverse) * normalize(normal));
    float shade = 0.80 + 0.20 * wn.y - 0.06 * abs(wn.x) + 0.03 * wn.z;
    vec3 light = vec3(0.66, 0.46, 0.40) * shade;                 // warm infernal ambient
    light += vec3(1.0, 0.58, 0.28) * pow(lm.x, 2.2) * 1.7;       // torches, lava, glowstone
    light += 0.10;

#ifdef FULLBRIGHT
    light = max(light, vec3(FULLBRIGHT_LEVEL));
#endif

    vec3 col = albedo * light;
    if (emissive > 0.5) {
        float flick = 1.0;
        if (emissive > 1.5)
            flick = 1.0 + 0.22 * sin(frameTimeCounter * 1.6 + wpos.x * 1.7 + wpos.z * 1.3) * sin(frameTimeCounter * 1.1 + wpos.z * 2.1 - wpos.x * 0.9);
        col = max(col, albedo * 1.6 * flick);
    }
    col = mix(col, fogColor * 1.8, smoothstep(far * 0.4, far, viewDist));

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, tex.a);
}
