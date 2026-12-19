#version 120
// Water: animated wave normals, fresnel sky reflection, sun glitter, depth-like tint.
uniform sampler2D texture;
uniform sampler2D lightmap;
uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform vec3 shadowLightPosition;
uniform vec3 sunPosition;
uniform vec3 upPosition;
uniform vec3 skyColor;
uniform vec3 fogColor;
uniform float frameTimeCounter;
uniform float rainStrength;
uniform float far;
uniform int isEyeInWater;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float isWater;
varying vec3 worldPos;
varying float viewDist;

// slope of the summed waves
vec2 waveSlope(vec2 p, float t) {
    vec2 d1 = vec2(0.8, 0.6), d2 = vec2(-0.6, 0.8), d3 = vec2(0.3, -0.95), d4 = vec2(-0.9, -0.4);
    vec2 g = d1 * cos(dot(p, d1) * 1.1 + t * 1.3) * 0.55;
    g += d2 * cos(dot(p, d2) * 1.9 + t * 1.7) * 0.57;
    g += d3 * cos(dot(p, d3) * 3.1 + t * 2.3) * 0.43;
    g += d4 * cos(dot(p, d4) * 5.3 + t * 3.1) * 0.32;
    return g;
}

void main() {
    vec4 tex = texture2D(texture, texcoord) * glcolor;
    vec2 lm = clamp((lmcoord - 0.0313) / 0.9375, 0.0, 1.0);

    if (isWater < 0.5) {   // ice, glass, other translucent blocks
        tex.rgb *= texture2D(lightmap, lmcoord).rgb;
        /* DRAWBUFFERS:0 */
        gl_FragData[0] = tex;
        return;
    }

    float t = frameTimeCounter;
    vec2 g = waveSlope(worldPos.xz, t) * 0.2;
    vec3 n = normalize(vec3(-g.x, 1.0, -g.y));

    vec3 viewDir = normalize(worldPos - cameraPosition);
    float cosT = clamp(dot(-viewDir, n), 0.0, 1.0);
    float fres = 0.02 + 0.98 * pow(1.0 - cosT, 5.0);

    vec3 upW = vec3(0.0, 1.0, 0.0);
    float sunUp = smoothstep(-0.12, 0.12, dot(normalize(sunPosition), normalize(upPosition)));
    float wet = 1.0 - rainStrength * 0.7;

    // sky colour in the reflected direction
    vec3 r = reflect(viewDir, n);
    r.y = abs(r.y);
    vec3 horizon = mix(fogColor, vec3(0.7, 0.8, 0.95), 0.25 * sunUp);
    vec3 sky = mix(horizon, skyColor * 1.15, pow(clamp(r.y, 0.0, 1.0), 0.45));
    sky *= mix(0.25, 1.0, sunUp);

    // sun / moon glitter
    vec3 Lw = normalize(mat3(gbufferModelViewInverse) * normalize(shadowLightPosition));
    float sd = max(dot(r, Lw), 0.0);
    vec3 lightCol = mix(vec3(0.5, 0.6, 1.0), vec3(1.4, 1.15, 0.85), sunUp) * wet;
    vec3 spec = lightCol * (pow(sd, 350.0) * 8.0 + pow(sd, 14.0) * 0.25);
    spec *= smoothstep(0.3, 0.9, lm.y);

    // body colour: biome tint pulled toward a clean teal, darker when unlit
    vec3 body = mix(glcolor.rgb * 0.35, vec3(0.03, 0.30, 0.40), 0.6);
    float dayLight = mix(0.18, 1.0, sunUp) * (0.35 + 0.65 * lm.y) + lm.x * 0.3;
    body *= dayLight;

    vec3 col;
    float alpha;
    if (isEyeInWater == 1) {
        col = mix(body, vec3(0.02, 0.2, 0.3), 0.5);
        alpha = 0.45;
    } else {
        col = mix(body, sky * (0.4 + 0.6 * lm.y), clamp(fres * 1.1, 0.0, 1.0)) + spec;
        alpha = mix(0.6, 1.0, clamp(fres * 1.3, 0.0, 1.0));
    }

    float fogF = smoothstep(far * 0.55, far, viewDist);
    col = mix(col, fogColor, fogF);

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, alpha);
}
