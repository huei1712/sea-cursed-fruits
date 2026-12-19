#version 120
// Volumetric sunlight: marches the view ray through the shadow map, so light shafts appear
// exactly where sun passes between leaves and branches.
#define GODRAYS_STRENGTH 1.0 // [0.0 0.5 1.0 1.5 2.0 3.0]
#define RAY_STEPS 24 // [12 16 24 32]
const int shadowMapResolution = 2048;
const float shadowDistance = 112.0;

uniform sampler2D colortex0;
uniform sampler2D depthtex0;
uniform sampler2D shadowtex1;
uniform mat4 gbufferProjectionInverse;
uniform mat4 gbufferModelViewInverse;
uniform mat4 shadowModelView;
uniform mat4 shadowProjection;
uniform vec3 shadowLightPosition;
uniform vec3 sunPosition;
uniform vec3 upPosition;
uniform float rainStrength;
uniform int isEyeInWater;
varying vec2 texcoord;

float ign(vec2 p) {   // interleaved gradient noise, hides banding
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

void main() {
    vec3 scene = texture2D(colortex0, texcoord).rgb;
    float depth = texture2D(depthtex0, texcoord).r;

    vec4 e = gbufferProjectionInverse * vec4(texcoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec3 endV = e.xyz / e.w;
    float len = length(endV);
    vec3 dirV = endV / len;
    float maxD = 64.0;
    float rayLen = min(len, maxD);

    vec3 L = normalize(shadowLightPosition);
    float sunUp = smoothstep(-0.12, 0.12, dot(normalize(sunPosition), normalize(upPosition)));

    float jitter = ign(gl_FragCoord.xy);
    float lit = 0.0;
    for (int i = 0; i < RAY_STEPS; i++) {
        float t = (float(i) + jitter) / float(RAY_STEPS);
        vec3 vp = dirV * (rayLen * t);
        vec3 wp = (gbufferModelViewInverse * vec4(vp, 1.0)).xyz;
        vec4 sp = shadowProjection * (shadowModelView * vec4(wp, 1.0));
        float f = length(sp.xy) * 0.85 + 0.15;
        vec3 sc = vec3(sp.xy / f, sp.z) * 0.5 + 0.5;
        float s = 1.0;
        if (sc.x > 0.0 && sc.x < 1.0 && sc.y > 0.0 && sc.y < 1.0)
            s = (sc.z - 0.0009 <= texture2D(shadowtex1, sc.xy).r) ? 1.0 : 0.0;
        lit += s;
    }
    lit /= float(RAY_STEPS);

    // forward scattering: strongest when looking toward the light
    float c = dot(dirV, L);
    float g = 0.62;
    float phase = (1.0 - g * g) / pow(1.0 + g * g - 2.0 * g * c, 1.5) * 0.045 + 0.02;

    float density = 0.5 * (1.0 + rainStrength);
    vec3 lightCol = mix(vec3(0.25, 0.32, 0.6) * 0.4, vec3(1.0, 0.82, 0.55), sunUp);
    float amount = lit * phase * density * (rayLen / maxD) * GODRAYS_STRENGTH;
    // no shafts in air that is only lit by the sky; fade near the horizon of the light
    vec3 shafts = lightCol * amount * mix(0.25, 1.0, sunUp);
    if (isEyeInWater == 1) shafts *= vec3(0.4, 0.9, 1.0);

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(scene + shafts, 1.0);
}
