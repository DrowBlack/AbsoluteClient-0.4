#version 150

uniform vec4 ColorModulator;
uniform float OutlineWidth;
uniform float GlowIntensity;

in vec3 vertexPosition;
in vec3 vertexNormal;
in vec2 texCoord;

out vec4 fragColor;

void main() {
    // Calculate edge intensity based on normal
    vec3 viewDir = normalize(-vertexPosition);
    float edgeFactor = 1.0 - abs(dot(viewDir, vertexNormal));
    
    // Apply outline width
    edgeFactor = pow(edgeFactor, OutlineWidth);
    
    // Add glow effect
    float glow = edgeFactor * GlowIntensity;
    
    // Combine color with edge detection
    vec4 outlineColor = ColorModulator;
    outlineColor.rgb += vec3(glow);
    outlineColor.a *= edgeFactor;
    
    fragColor = outlineColor;
}
