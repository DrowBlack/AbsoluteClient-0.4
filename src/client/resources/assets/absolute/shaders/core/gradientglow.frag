#version 150

in vec2 scaledCoord;

uniform vec4 color1;
uniform vec4 color2;
uniform vec4 color3;
uniform vec4 color4;

uniform vec2 uLocation; // Panelin X ve Y'si
uniform vec2 uSize;     // Panelin Genişlik ve Yüksekliği
uniform float radius;   // Panelin köşe yuvarlaklığı
uniform float softness; // Parlamanın (Glow) ne kadar uzağa yayılacağı

out vec4 fragColor;

// Mükemmel yuvarlak köşe matematiği
float roundedBoxSDF(vec2 center, vec2 size, float r) {
    return length(max(abs(center) - size + r, 0.0)) - r;
}

vec3 createGradient(vec2 coords){
    vec3 color = mix(mix(color1.rgb, color2.rgb, coords.y), mix(color3.rgb, color4.rgb, coords.y), coords.x);
    // Dithering: Renklerin bant bant ayrılmasını önler
    color += mix(0.0019607843, -0.0019607843, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
    return color;
}

void main() {
    // Panelin tam merkezini buluyoruz
    vec2 center = uLocation + (uSize / 2.0);
    
    // Şu anki pikselin panele olan uzaklığı
    float distance = roundedBoxSDF(scaledCoord - center, uSize / 2.0, radius);
    
    // Dışarıya doğru yumuşayan (Glow) alpha değeri
    float smoothedAlpha = (1.0 - smoothstep(0.0, softness, distance)) * color1.a;
    
    // Gradient renkleri için 0.0 - 1.0 arası normalizasyon
    vec2 gradCoords = (scaledCoord - uLocation) / uSize;
    gradCoords = clamp(gradCoords, 0.0, 1.0);
    
    fragColor = vec4(createGradient(gradCoords), smoothedAlpha);
}