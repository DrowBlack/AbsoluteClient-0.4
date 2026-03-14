#version 150

uniform vec2 uSize;
uniform vec4 uColor;
uniform float uRadius;

in vec2 texCoord;
out vec4 fragColor;

float roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {
    return length(max(abs(CenterPosition) - Size + Radius, 0.0)) - Radius;
}

void main() {
    vec2 halfSize = uSize * 0.5;
    vec2 centerPos = (texCoord - 0.5) * uSize;
    float distance = roundedBoxSDF(centerPos, halfSize, uRadius);
    
    // Antialiasing (Pürüzsüz köşeler)
    float smoothedAlpha = (1.0 - smoothstep(-1.0, 1.0, distance)) * uColor.a;
    
    if (smoothedAlpha <= 0.0) discard;
    
    fragColor = vec4(uColor.rgb, smoothedAlpha);
}