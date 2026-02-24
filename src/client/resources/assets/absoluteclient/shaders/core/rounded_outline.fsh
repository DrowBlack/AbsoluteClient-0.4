#version 150

uniform vec2 uSize;
uniform vec4 uColor;
uniform vec4 uOutlineColor;
uniform float uRadius;
uniform float uOutlineThickness;

in vec2 texCoord;
out vec4 fragColor;

float roundedSDF(vec2 centerPos, vec2 size, float radius) {
    return length(max(abs(centerPos) - size + radius, 0.0)) - radius;
}

void main() {
    vec2 centerPos = (texCoord - 0.5) * uSize;
    vec2 halfSize = (uSize * 0.5);
    
    float distance = roundedSDF(centerPos, halfSize - (uOutlineThickness * 0.5), uRadius);
    float blendAmount = smoothstep(0.0, 2.0, abs(distance) - (uOutlineThickness * 0.5));
    
    vec4 insideColor = (distance < 0.0) ? uColor : vec4(uOutlineColor.rgb, 0.0);
    fragColor = mix(uOutlineColor, insideColor, blendAmount);
}