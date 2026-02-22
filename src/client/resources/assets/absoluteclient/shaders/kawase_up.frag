#version 150

uniform sampler2D uTexture;
uniform vec2 resolution;
uniform float offset;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 halfPixel = 0.5 / resolution;
    vec2 uv = texCoord;
    
    vec4 sum = texture(uTexture, uv + vec2(-halfPixel.x * 2.0, 0.0) * offset);
    sum += texture(uTexture, uv + vec2(-halfPixel.x, halfPixel.y) * offset) * 2.0;
    sum += texture(uTexture, uv + vec2(0.0, halfPixel.y * 2.0) * offset);
    sum += texture(uTexture, uv + vec2(halfPixel.x, halfPixel.y) * offset) * 2.0;
    sum += texture(uTexture, uv + vec2(halfPixel.x * 2.0, 0.0) * offset);
    sum += texture(uTexture, uv + vec2(halfPixel.x, -halfPixel.y) * offset) * 2.0;
    sum += texture(uTexture, uv + vec2(0.0, -halfPixel.y * 2.0) * offset);
    sum += texture(uTexture, uv + vec2(-halfPixel.x, -halfPixel.y) * offset) * 2.0;
    
    fragColor = sum / 12.0;
}