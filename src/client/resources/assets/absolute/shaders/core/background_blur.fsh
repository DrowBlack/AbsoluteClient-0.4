#version 150

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform float u_blurAmount;

in vec2 texCoord;
out vec4 fragColor;

// Dual Kawase Blur for background
void main() {
    vec2 texelSize = 1.0 / u_resolution;
    vec4 sum = vec4(0.0);
    
    float offset = u_blurAmount;
    
    // Sample in a plus pattern for better quality
    sum += texture(u_texture, texCoord) * 0.4;
    sum += texture(u_texture, texCoord + vec2(offset, 0.0) * texelSize) * 0.15;
    sum += texture(u_texture, texCoord + vec2(-offset, 0.0) * texelSize) * 0.15;
    sum += texture(u_texture, texCoord + vec2(0.0, offset) * texelSize) * 0.15;
    sum += texture(u_texture, texCoord + vec2(0.0, -offset) * texelSize) * 0.15;
    
    fragColor = sum;
}
