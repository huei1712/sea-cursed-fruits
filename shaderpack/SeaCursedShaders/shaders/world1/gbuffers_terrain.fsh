#version 120
//#define FULLBRIGHT
#define FULLBRIGHT_LEVEL 0.9 // [0.6 0.75 0.9 1.0]
// The End: cool violet ambient with a faint light from above, so the island has form.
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
    vec3 Ld = normalize(vec3(0.35, 0.85, 0.25));
    float ndl = max(dot(wn, Ld), 0.0);
    vec3 light = vec3(0.46, 0.42, 0.62) * (0.78 + 0.22 * wn.y);  // violet ambient
    light += vec3(0.55, 0.50, 0.75) * ndl * 0.55;                // soft key light
    light += vec3(1.0, 0.75, 0.45) * pow(lm.x, 2.2) * 1.5;
    light += 0.08;

#ifdef FULLBRIGHT
    light = max(light, vec3(FULLBRIGHT_LEVEL));
#endif

    vec3 col = albedo * light;
    if (emissive > 0.5) col = max(col, albedo * 1.6);
    col = mix(col, fogColor, smoothstep(far * 0.45, far, viewDist));

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, tex.a);
}
