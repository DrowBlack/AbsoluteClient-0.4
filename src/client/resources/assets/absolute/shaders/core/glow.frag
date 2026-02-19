#version 150

uniform sampler2D textureIn;
uniform sampler2D textureToCheck;
uniform vec2 texelSize;
uniform vec2 direction;
uniform vec3 color;
uniform bool avoidTexture;
uniform float exposure;
uniform float radius;
uniform float weights[256];

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 offset = direction * texelSize;

    // direction.y == 1.0 genelde dikey (ikinci) pass'i ifade eder.
    // avoidTexture açıksa, orijinal UI elemanının ÜSTÜNE glow çizmez, sadece etrafına çizer.
    if (direction.y == 1.0 && avoidTexture) {
        if (texture(textureToCheck, texCoord).a != 0.0) discard;
    }

    // Merkez pikselin alfa değerini ağırlıkla (weight) çarp
    float innerAlpha = texture(textureIn, texCoord).a * weights[0];

    // Gaussian dağılımına göre etraftaki pikselleri topla (Bulanıklaştırma)
    for (float r = 1.0; r <= radius; r++) {
        innerAlpha += texture(textureIn, texCoord + offset * r).a * weights[int(r)];
        innerAlpha += texture(textureIn, texCoord - offset * r).a * weights[int(r)];
    }

    // Çıktı rengi ve Exposure (parlaklık) hesaplaması
    fragColor = vec4(color, mix(innerAlpha, 1.0 - exp(-innerAlpha * exposure), step(0.0, direction.y)));
}