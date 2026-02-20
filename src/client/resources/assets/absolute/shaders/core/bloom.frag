#version 150

uniform sampler2D u_inTexture;
uniform sampler2D u_textureToCheck;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;
uniform float weights[256];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 offset = texelSize * direction;

    if (direction.y > 0.0 && texture(u_textureToCheck, texCoord).a != 0.0) {
        discard;
    }

    float blr = texture(u_inTexture, texCoord).a * weights[0];

    for (float f = 1.0; f <= radius; f++) {
        blr += texture(u_inTexture, texCoord + f * offset).a * weights[int(abs(f))];
        blr += texture(u_inTexture, texCoord - f * offset).a * weights[int(abs(f))];
    }

    fragColor = vec4(0.0, 0.0, 0.0, blr);
}