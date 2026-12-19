#version 120
//#define FULLBRIGHT
#define FULLBRIGHT_LEVEL 0.9 // [0.6 0.75 0.9 1.0]
// Sun / moon light with soft shadows, sky ambient, warm torch light, distance fog.
const int shadowMapResolution = 2048;
const float shadowDistance = 112.0;

uniform sampler2D texture;
uniform sampler2D shadowtex1;
uniform vec3 shadowLightPosition;
uniform vec3 sunPosition;
uniform vec3 upPosition;
uniform vec3 skyColor;
uniform vec3 fogColor;
uniform float rainStrength;
uniform float far;
uniform int isEyeInWater;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying vec3 normal;
varying vec3 shadowPos;
varying float viewDist;
varying float emissive;
varying vec3 wpos;
uniform float frameTimeCounter;

float shadowAt(vec3 clip, float ndl) {
    float f = length(clip.xy) * 0.85 + 0.15;
    vec3 sc = vec3(clip.xy / f, clip.z) * 0.5 + 0.5;
    if (sc.x < 0.0 || sc.x > 1.0 || sc.y < 0.0 || sc.y > 1.0) return 1.0;
    float bias = 0.0006 + 0.0012 * (1.0 - ndl);
    float texel = 1.0 / float(shadowMapResolution);
    float lit = 0.0;
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            float d = texture2D(shadowtex1, sc.xy + vec2(float(x), float(y)) * texel * 1.4).r;
            lit += (sc.z - bias <= d) ? 1.0 : 0.0;
        }
    }
    return lit / 9.0;
}

void main() {
    vec4 tex = texture2D(texture, texcoord);
    if (tex.a < 0.1) discard;
    vec3 albedo = tex.rgb * glcolor.rgb;

    vec2 lm = clamp((lmcoord - 0.0313) / 0.9375, 0.0, 1.0);
    vec3 N = normalize(normal);
    vec3 up = normalize(upPosition);
    vec3 L = normalize(shadowLightPosition);
    float sunUp = smoothstep(-0.12, 0.12, dot(normalize(sunPosition), up));
    float wet = 1.0 - rainStrength * 0.75;

    vec3 lightCol = mix(vec3(0.10, 0.13, 0.26), vec3(1.30, 1.08, 0.86), sunUp) * wet;
    vec3 daySky = mix(vec3(0.46, 0.54, 0.68), skyColor * 0.8 + 0.3, 0.5);
    vec3 ambient = mix(vec3(0.05, 0.07, 0.13), daySky, sunUp);
    ambient *= 0.78 + 0.22 * dot(N, up);

    float ndl = max(dot(N, L), 0.0);
    float shadow = shadowAt(shadowPos, ndl);
    shadow = mix(shadow, 1.0, smoothstep(shadowDistance * 0.75, shadowDistance, viewDist));
    float skyL = lm.y * lm.y;

    vec3 light = ambient * skyL;
    light += lightCol * ndl * shadow * smoothstep(0.35, 0.9, lm.y);
    light += vec3(1.0, 0.62, 0.32) * pow(lm.x, 3.0) * 1.5;   // torches, lava
    light += 0.03;

#ifdef FULLBRIGHT
    light = max(light, vec3(FULLBRIGHT_LEVEL));
#endif

    vec3 col = albedo * light;

    // glowing blocks ignore lighting; lava flickers slowly
    if (emissive > 0.5) {
        float flick = 1.0;
        if (emissive > 1.5) {
            float t = frameTimeCounter;
            flick = 1.0 + 0.22 * sin(t * 1.6 + wpos.x * 1.7 + wpos.z * 1.3) * sin(t * 1.1 + wpos.z * 2.1 - wpos.x * 0.9);
        }
        col = max(col, albedo * 1.55 * flick);
    }

    float fogF = smoothstep(far * 0.55, far, viewDist);
    col = mix(col, fogColor, fogF);
    if (isEyeInWater == 1) col = mix(col, vec3(0.02, 0.2, 0.28), 1.0 - exp(-viewDist * 0.07));

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, tex.a);
}
