#version 150

uniform sampler2D u_texture;
uniform vec2 texelSize;

uniform vec3 color;

uniform float radius;
uniform float divider;
uniform float maxSample;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 centerCol = texture(u_texture, texCoord);

    // If this pixel IS the entity silhouette, make it invisible in the
    // glow pass — the entity is already rendered normally in the scene.
    if (centerCol.a > 0.01) {
        fragColor = vec4(centerCol.rgb, 0.0);
        return;
    }

    // Sample neighbours to detect nearby silhouette pixels.
    float alpha = 0.0;
    vec3  glowColor = vec3(0.0);
    float bestDist = radius * 2.0;

    for (float x = -radius; x < radius; x++) {
        for (float y = -radius; y < radius; y++) {
            vec4 sampleCol = texture(u_texture, texCoord + vec2(texelSize.x * x, texelSize.y * y));

            if (sampleCol.a > 0.01) {
                float dist = distance(vec2(x, y), vec2(0.0));

                // Accumulate glow alpha
                if (divider > 0.0) {
                    alpha += max(0.0, (maxSample - dist) / divider);
                } else {
                    alpha += 1.0;
                }

                // Track nearest colored pixel for glow color
                if (dist < bestDist) {
                    bestDist = dist;
                    glowColor = sampleCol.rgb;
                }
            }
        }
    }

    alpha = clamp(alpha, 0.0, 1.0);
    fragColor = vec4(glowColor, alpha);
}
