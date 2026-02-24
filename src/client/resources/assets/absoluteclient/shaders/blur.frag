#version 150

uniform sampler2D textureIn;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;
uniform float weights[256];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = vec4(0.0);
    float totalWeight = 0.0;
    
    // Simple Gaussian blur loop
    // Note: Actual implementation often computed on CPU side and passed as uniform array 'weights'
    // But for simplicity we might just do a standard box/gaussian mix here or rely on valid weights passed
    
    for (float f = -radius; f <= radius; f++) {
        color += texture(textureIn, texCoord + f * texelSize * direction) * weights[int(abs(f))];
        totalWeight += weights[int(abs(f))];
    }
    
    fragColor = color / totalWeight;
}
