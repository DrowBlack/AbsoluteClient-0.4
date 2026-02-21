#version 150

uniform vec4 ColorModulator;
uniform float ShineIntensity;

in vec3 vertexPosition;
in vec3 vertexNormal;
in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 color = ColorModulator;
    
    // Add shine effect if enabled
    if (ShineIntensity > 0.0) {
        vec3 viewDir = normalize(-vertexPosition);
        float shine = pow(max(dot(viewDir, normalize(vertexNormal)), 0.0), 32.0);
        color.rgb += vec3(shine * ShineIntensity);
    }
    
    fragColor = color;
}
