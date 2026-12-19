#version 120
uniform sampler2D texture;
uniform sampler2D lightmap;
uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float isWater;
varying vec3 worldPos;

void main() {
    vec4 color = texture2D(texture, texcoord) * glcolor;
    if (isWater > 0.5) {
        float t = frameTimeCounter;
        float glint = sin(worldPos.x * 3.1 + t * 2.0) * sin(worldPos.z * 2.7 - t * 1.7);
        glint = max(glint, 0.0);
        vec3 deep = vec3(0.04, 0.32, 0.45);
        color.rgb = mix(color.rgb, deep, 0.55) + vec3(0.10, 0.14, 0.16) * glint * glint;
        color.a = 0.72;
    }
    color.rgb *= texture2D(lightmap, lmcoord).rgb;
    /* DRAWBUFFERS:0 */
    gl_FragData[0] = color;
}
