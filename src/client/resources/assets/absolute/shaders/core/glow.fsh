#version 150

uniform vec4 uColor1;
uniform vec4 uColor2;
uniform float uRadius;
uniform float uSoftness;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    // Current pixel position relative to center (0,0) ranges -0.5 to 0.5
    vec2 pos = texCoord - 0.5;
    
    // Calculate distance from center (0 to 0.5)
    float dist = length(pos);
    
    // Soft glow calculation
    // 1.0 at center, falling off to 0.0 at edge
    // multiplied by 2.0 to normalize 0.5 distance to 1.0
    float glow = 1.0 - smoothstep(0.0, 0.5, dist);
    
    // Apply softness power
    glow = pow(glow, uSoftness);

    // Mix colors based on glow intensity
    vec4 color = mix(uColor1, uColor2, glow);
    
    fragColor = vec4(color.rgb, color.a * glow);
}
