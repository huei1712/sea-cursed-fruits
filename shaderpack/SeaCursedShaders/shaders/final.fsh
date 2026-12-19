#version 120
// Final pass: bloom-like glow, tone mapping, colour grading, vignette, underwater tint.
#define EXPOSURE 1.05 // [0.8 0.9 1.0 1.05 1.1 1.2 1.3]
#define SATURATION 1.15 // [0.8 0.9 1.0 1.1 1.15 1.25 1.4]
#define CONTRAST 1.08 // [0.9 1.0 1.08 1.15 1.25]
#define VIGNETTE_STRENGTH 0.35 // [0.0 0.2 0.35 0.5 0.7]

uniform sampler2D colortex0;
uniform float viewWidth;
uniform float viewHeight;
uniform int isEyeInWater;
uniform float frameTimeCounter;
varying vec2 texcoord;

vec3 tonemap(vec3 x) {
    // ACES approximation
    const float a = 2.51, b = 0.03, c = 2.43, d = 0.59, e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}

void main() {
    vec2 px = vec2(1.0 / viewWidth, 1.0 / viewHeight);
    vec3 color = texture2D(colortex0, texcoord).rgb;

    // cheap glow from bright neighbours
    vec3 glow = vec3(0.0);
    for (int i = 0; i < 8; i++) {
        float a = float(i) * 0.7854;
        vec2 o = vec2(cos(a), sin(a)) * px * 6.0;
        vec3 s = texture2D(colortex0, texcoord + o).rgb;
        glow += max(s - 0.8, 0.0);
    }
    color += glow * 0.12;

    color = tonemap(color * EXPOSURE);
    color = (color - 0.5) * CONTRAST + 0.5;

    float luma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(luma), color, SATURATION);

    // warm highlights, cool shadows
    color += vec3(0.02, 0.0, -0.015) * luma - vec3(0.0, 0.0, -0.02) * (1.0 - luma);

    if (isEyeInWater == 1) {
        float pulse = 0.5 + 0.5 * sin(frameTimeCounter * 0.8);
        color = mix(color, color * vec3(0.55, 0.85, 1.0), 0.6 + 0.1 * pulse);
    }

    vec2 uv = texcoord - 0.5;
    float vig = smoothstep(0.85, 0.2, length(uv * vec2(1.0, 0.9)));
    color *= mix(1.0 - VIGNETTE_STRENGTH, 1.0, vig);

    gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
