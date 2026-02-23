#version 150

uniform sampler2D inTexture;
uniform sampler2D textureToCheck;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;
uniform float weights[256];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    if (direction.y > 0.0 && texture(textureToCheck, texCoord).a != 0.0) discard;
    
    vec2 offset = texelSize * direction;
    float blr = texture(inTexture, texCoord).a * weights[0];

    for (float f = 1.0; f <= radius; f++) {
        blr += texture(inTexture, texCoord + f * offset).a * weights[int(abs(f))];
        blr += texture(inTexture, texCoord - f * offset).a * weights[int(abs(f))];
    }

    // Sadece gölge çizdiği için RGB'si sıfır (siyah), alfası hesaplanan değer.
    fragColor = vec4(0.0, 0.0, 0.0, blr);
}