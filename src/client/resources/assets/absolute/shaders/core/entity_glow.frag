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

    if (centerCol.a != 0.0) {
        fragColor = vec4(centerCol.rgb, 0.0);
    } else {
        float alpha = 0.0;

        for (float x = -radius; x < radius; x++) {
            for (float y = -radius; y < radius; y++) {
                vec4 currentColor = texture(u_texture, texCoord + vec2(texelSize.x * x, texelSize.y * y));

                if (currentColor.a != 0.0) {
                    alpha += divider > 0.0 ? max(0.0, (maxSample - distance(vec2(x, y), vec2(0.0))) / divider) : 1.0;
                }
            }
        }
        fragColor = vec4(color, alpha);
    }
}
