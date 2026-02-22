#version 150

uniform vec2 u_size;
uniform vec4 u_color;
uniform float u_radius;
uniform vec2 u_position;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

// SDF for rounded rectangle - smooth and anti-aliased
float sdRoundedBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

void main() {
    vec2 halfSize = u_size * 0.5;
    vec2 pixelPos = gl_FragCoord.xy - u_position - halfSize;
    
    float dist = sdRoundedBox(pixelPos, halfSize, u_radius);
    
    // Smooth anti-aliasing
    float alpha = 1.0 - smoothstep(-1.0, 1.0, dist);
    
    fragColor = vec4(u_color.rgb, u_color.a * alpha);
}
