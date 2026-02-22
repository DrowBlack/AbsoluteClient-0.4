#version 150

uniform sampler2D textureIn;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;
uniform float weights[256];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 offset = texelSize * direction;
    vec3 blr = texture(textureIn, texCoord).rgb * weights[0];

    for (float f = 1.0; f <= radius; f++) {
        blr += texture(textureIn, texCoord + f * offset).rgb * weights[int(abs(f))];
        blr += texture(textureIn, texCoord - f * offset).rgb * weights[int(abs(f))];
    }

    fragColor = vec4(blr, 1.0);
}