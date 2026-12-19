#version 120
// Final pass: gentle tone mapping and colour grading.
#define EXPOSURE 1.0 // [0.8 0.9 1.0 1.1 1.2 1.3]
#define SATURATION 1.1 // [0.8 0.9 1.0 1.1 1.2 1.35]
#define CONTRAST 1.04 // [0.9 1.0 1.04 1.1 1.2]
#define VIGNETTE_STRENGTH 0.25 // [0.0 0.15 0.25 0.4 0.6]

uniform sampler2D colortex0;
uniform int isEyeInWater;
varying vec2 texcoord;

void main() {
    vec3 c = texture2D(colortex0, texcoord).rgb * EXPOSURE;
    // soft shoulder: leaves normal values almost untouched, compresses only bright highlights
    c = c * (1.0 + c / 9.0) / (1.0 + c * 0.12);
    c = (c - 0.5) * CONTRAST + 0.5;
    float luma = dot(c, vec3(0.299, 0.587, 0.114));
    c = mix(vec3(luma), c, SATURATION);

    vec2 uv = texcoord - 0.5;
    float vig = smoothstep(0.9, 0.25, length(uv * vec2(1.0, 0.9)));
    c *= mix(1.0 - VIGNETTE_STRENGTH, 1.0, vig);

    gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
