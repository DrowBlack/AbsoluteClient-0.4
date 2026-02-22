#version 150

uniform sampler2D Sampler0;
uniform vec2 texelSize;
uniform float outlineWidth;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 self = texture(Sampler0, texCoord);
    if (self.a > 0.01) {
        discard;
    }

    float sigma = outlineWidth * 0.5 + 0.001;
    int r = int(ceil(outlineWidth));

    vec3 colorAccum = vec3(0.0);
    float weightAccum = 0.0;
    float totalWeight = 0.0;

    for (int x = -r; x <= r; x++) {
        for (int y = -r; y <= r; y++) {
            float dist = length(vec2(float(x), float(y)));
            float w = exp(-(dist * dist) / (2.0 * sigma * sigma));
            totalWeight += w;
            vec4 s = texture(Sampler0, texCoord + vec2(float(x), float(y)) * texelSize);
            if (s.a > 0.01) {
                colorAccum += s.rgb * w;
                weightAccum += w;
            }
        }
    }

    if (weightAccum < 0.0001) discard;

    vec3 glowColor = colorAccum / weightAccum;
    float alpha = clamp((weightAccum / totalWeight) * 5.0, 0.0, 1.0);
    fragColor = vec4(glowColor, alpha);
}
