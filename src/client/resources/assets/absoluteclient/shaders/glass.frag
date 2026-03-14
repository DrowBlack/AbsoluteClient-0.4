#version 150

uniform sampler2D uTexture;
uniform vec2 resolution;
uniform vec2 size;
uniform vec2 location;
uniform float radius;
uniform float brightness;
uniform vec4 color;

out vec4 fragColor;

float roundedRectSDF(vec2 center, vec2 size, float radius) {
    return length(max(abs(center) - size + radius, 0.0)) - radius;
}

void main() {
    // Current pixel coordinate (in window pixels)
    vec2 fragCoord = gl_FragCoord.xy;
    
    // Calculate center of the rectangle
    // location is bottom-left corner
    vec2 center = location + size / 2.0;
    
    // Calculate distance field
    // We try to find distance from the rounded rectangle
    vec2 d = abs(fragCoord - center) - (size / 2.0 - radius);
    float dist = length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - radius;

    // Soft edge
    float smoothing = 1.0;
    float alpha = 1.0 - smoothstep(0.0, smoothing, dist);

    if (alpha <= 0.0) {
        discard;
    }

    // Sample the blurred texture
    // gl_FragCoord is in pixels, map to 0..1 for texture lookup
    vec2 uv = fragCoord / resolution;
    vec4 bg = texture(uTexture, uv);
    
    // Apply brightness
    bg.rgb *= brightness;
    
    // Mix with tint color
    // Use the alpha of the supplied color to determine how much tint
    vec4 tint = color;
    vec4 finalColor = mix(bg, tint, tint.a);
    
    // Make sure we keep the alpha of the shape
    finalColor.a = alpha;
    
    fragColor = finalColor;
}
