#version 150

uniform vec2 uSize;
uniform sampler2D textureIn;
uniform float uRadius;
uniform float uAlpha;

in vec2 texCoord;
out vec4 fragColor;

float roundedBoxSDF(vec2 centerPos, vec2 size, float radius) {
    return length(max(abs(centerPos) - size, 0.0)) - radius;
}

void main() {
    vec2 centerPos = (texCoord - 0.5) * uSize;
    vec2 halfSize = (uSize * 0.5);
    
    float distance = roundedBoxSDF(centerPos, halfSize - uRadius - 1.0, uRadius);
    float smoothedAlpha = (1.0 - smoothstep(0.0, 2.0, distance)) * uAlpha;
    
    vec4 texColor = texture(textureIn, texCoord);
    fragColor = vec4(texColor.rgb, texColor.a * smoothedAlpha);
}