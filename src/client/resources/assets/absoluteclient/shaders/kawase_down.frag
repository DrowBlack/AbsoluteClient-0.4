#version 150

uniform sampler2D uTexture;
uniform vec2 resolution;
uniform float offset;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 halfPixel = 0.5 / resolution;
    vec2 uv = texCoord;
    
    vec4 sum = texture(uTexture, uv) * 4.0;
    sum += texture(uTexture, uv - halfPixel.xy * offset);
    sum += texture(uTexture, uv + halfPixel.xy * offset);
    sum += texture(uTexture, uv + vec2(halfPixel.x, -halfPixel.y) * offset);
    sum += texture(uTexture, uv - vec2(halfPixel.x, -halfPixel.y) * offset);
    
    fragColor = sum / 8.0;
}