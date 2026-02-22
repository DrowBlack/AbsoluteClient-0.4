#version 150

uniform vec2 u_size;
uniform float u_radius;
uniform vec4 u_color;
uniform vec4 u_color2;
uniform int u_gradient; // 0 = solid, 1 = horizontal gradient

in vec2 texCoord;
out vec4 fragColor;

float roundedRect(vec2 center, vec2 size, float radius) {
    return length(max(abs(center) - size + radius, 0.0)) - radius;
}

void main() {
    vec2 center = (texCoord * u_size) - (u_size / 2.0);
    float dist = roundedRect(center, u_size / 2.0, u_radius);
    float alpha = smoothstep(0.0, -1.0, dist);
    
    vec4 finalColor = u_color;
    if (u_gradient == 1) {
        finalColor = mix(u_color, u_color2, texCoord.x);
    }
    
    fragColor = vec4(finalColor.rgb, finalColor.a * alpha);
}