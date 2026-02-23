#version 150

uniform sampler2D u_texture;
uniform vec2 u_texelSize;
uniform float u_offset;

in vec2 texCoord;
out vec4 fragColor;

// Kawase Blur - Fast and high quality
void main() {
    vec4 sum = vec4(0.0);
    
    // 4-tap Kawase blur pattern
    sum += texture(u_texture, texCoord + vec2(-u_offset, -u_offset) * u_texelSize);
    sum += texture(u_texture, texCoord + vec2(u_offset, -u_offset) * u_texelSize);
    sum += texture(u_texture, texCoord + vec2(-u_offset, u_offset) * u_texelSize);
    sum += texture(u_texture, texCoord + vec2(u_offset, u_offset) * u_texelSize);
    
    fragColor = sum * 0.25;
}
