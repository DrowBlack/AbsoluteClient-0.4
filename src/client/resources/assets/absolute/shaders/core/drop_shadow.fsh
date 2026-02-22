#version 150

uniform vec2 u_size;
uniform vec4 u_shadowColor;
uniform float u_radius;
uniform float u_shadowOffset;
uniform vec2 u_position;

in vec2 texCoord;
out vec4 fragColor;

float sdRoundedBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

void main() {
    vec2 halfSize = u_size * 0.5;
    vec2 pixelPos = gl_FragCoord.xy - u_position - halfSize;
    
    // Offset for shadow
    pixelPos.y -= u_shadowOffset;
    
    float dist = sdRoundedBox(pixelPos, halfSize, u_radius);
    
    // Soft shadow with exponential falloff
    float shadow = exp(-dist * 0.1) * 0.5;
    shadow = clamp(shadow, 0.0, 1.0);
    
    fragColor = vec4(u_shadowColor.rgb, u_shadowColor.a * shadow);
}
