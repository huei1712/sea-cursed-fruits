#version 120
// Water: layered wave normals (peaky crests, domain warping, distance fade), fresnel reflection,
// depth-based absorption, shoreline foam and sun glitter.
uniform sampler2D texture;
uniform sampler2D lightmap;
uniform sampler2D depthtex1;
uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform vec3 shadowLightPosition;
uniform vec3 sunPosition;
uniform vec3 upPosition;
uniform vec3 skyColor;
uniform vec3 fogColor;
uniform float frameTimeCounter;
uniform float rainStrength;
uniform float near;
uniform float far;
uniform float viewWidth;
uniform float viewHeight;
uniform int isEyeInWater;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float isWater;
varying vec3 worldPos;
varying float viewDist;

float linearDepth(float d) {
    return 2.0 * near * far / (far + near - (2.0 * d - 1.0) * (far - near));
}

// Surface slope. Each octave: exp(sin) gives sharp crests and wide troughs; points are dragged
// toward crests by the previous octaves (domain warping) so the pattern never looks like plain sines.
vec2 waveSlope(vec2 p, float t, float dist) {
    vec2 slope = vec2(0.0);
    float freq = 0.9;
    float amp = 1.0;
    vec2 q = p;
    for (int i = 0; i < 10; i++) {
        float a = float(i) * 2.39996;                 // golden angle: directions never repeat
        vec2 d = vec2(cos(a), sin(a));
        float phase = dot(q, d) * freq + t * sqrt(freq) * 1.1;
        float e = exp(sin(phase) - 1.0);
        float dh = cos(phase) * e;
        float fade = clamp(1.0 - dist * freq / 170.0, 0.0, 1.0);  // far ripples fade, no shimmering
        slope += d * dh * freq * amp * fade;
        q += d * dh * amp * 0.22;
        freq *= 1.3;
        amp *= 0.76;
    }
    return slope;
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
    vec2 g = waveSlope(worldPos.xz, t, viewDist) * 0.085;
    vec3 n = normalize(vec3(-g.x, 1.0, -g.y));

    vec3 viewDir = normalize(worldPos - cameraPosition);
    float cosT = clamp(dot(-viewDir, n), 0.0, 1.0);
    float fres = 0.02 + 0.98 * pow(1.0 - cosT, 5.0);

    float sunUp = smoothstep(-0.12, 0.12, dot(normalize(sunPosition), normalize(upPosition)));
    float wet = 1.0 - rainStrength * 0.7;

    // reflected sky
    vec3 r = reflect(viewDir, n);
    r.y = abs(r.y);
    vec3 horizon = mix(fogColor, vec3(0.72, 0.82, 0.96), 0.3 * sunUp);
    vec3 sky = mix(horizon, skyColor * 1.1, pow(clamp(r.y, 0.0, 1.0), 0.5));
    sky *= mix(0.22, 1.0, sunUp);

    // sun / moon in the reflection: sharp disc + glitter + soft glow
    vec3 Lw = normalize(mat3(gbufferModelViewInverse) * normalize(shadowLightPosition));
    float sd = max(dot(r, Lw), 0.0);
    vec3 lightCol = mix(vec3(0.5, 0.6, 1.0), vec3(1.45, 1.2, 0.9), sunUp) * wet;
    vec3 spec = lightCol * (pow(sd, 1200.0) * 14.0 + pow(sd, 220.0) * 1.6 + pow(sd, 10.0) * 0.12);
    spec *= smoothstep(0.3, 0.9, lm.y);

    // depth of water above the opaque floor
    vec2 uv = gl_FragCoord.xy / vec2(viewWidth, viewHeight);
    float floorDepth = texture2D(depthtex1, uv).r;
    float thick = max(linearDepth(floorDepth) - linearDepth(gl_FragCoord.z), 0.0);
    if (floorDepth >= 1.0) thick = 60.0;

    // absorption: clear turquoise in the shallows, deep blue further down
    float deepF = 1.0 - exp(-thick * 0.22);
    vec3 shallow = mix(glcolor.rgb * 0.5, vec3(0.10, 0.52, 0.55), 0.7);
    vec3 deep = vec3(0.01, 0.10, 0.20);
    vec3 body = mix(shallow, deep, deepF);
    float dayLight = mix(0.16, 1.0, sunUp) * (0.3 + 0.7 * lm.y) + lm.x * 0.3;
    body *= dayLight;
    float absorb = clamp(1.0 - exp(-thick * 0.55), 0.18, 1.0);

    vec3 col;
    float alpha;
    if (isEyeInWater == 1) {
        col = mix(body, vec3(0.02, 0.2, 0.3), 0.5);
        alpha = 0.45;
    } else {
        float f = clamp(fres * 1.15, 0.0, 1.0);
        col = mix(body, sky * (0.35 + 0.65 * lm.y), f) + spec;
        alpha = mix(absorb, 1.0, f);

        // shoreline foam
        float edge = 1.0 - smoothstep(0.0, 0.55, thick);
        float n1 = sin(worldPos.x * 3.7 + t * 0.9 + sin(worldPos.z * 2.3)) * sin(worldPos.z * 4.3 - t * 0.7 + sin(worldPos.x * 1.9));
        float foam = edge * smoothstep(-0.1, 0.5, n1) * step(0.02, thick);
        vec3 foamCol = vec3(0.9, 0.96, 1.0) * (0.35 + 0.65 * dayLight);
        col = mix(col, foamCol, foam * 0.85);
        alpha = max(alpha, foam * 0.9);
    }

    float fogF = smoothstep(far * 0.55, far, viewDist);
    col = mix(col, fogColor, fogF);

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, alpha);
}
