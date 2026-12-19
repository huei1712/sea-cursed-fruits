#version 120
//#define FULLBRIGHT
#define FULLBRIGHT_LEVEL 0.9 // [0.6 0.75 0.9 1.0]
// Mobs, items, the player's hand and block entities: vanilla lighting, or fullbright when enabled.
uniform sampler2D texture;
uniform sampler2D lightmap;
uniform vec4 entityColor;   // hurt flash etc.
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;

void main() {
    vec4 color = texture2D(texture, texcoord) * glcolor;
    if (color.a < 0.1) discard;
    color.rgb = mix(color.rgb, entityColor.rgb, entityColor.a);
    vec3 lm = texture2D(lightmap, lmcoord).rgb;
#ifdef FULLBRIGHT
    lm = max(lm, vec3(FULLBRIGHT_LEVEL));
#endif
    color.rgb *= lm;
    /* DRAWBUFFERS:0 */
    gl_FragData[0] = color;
}
