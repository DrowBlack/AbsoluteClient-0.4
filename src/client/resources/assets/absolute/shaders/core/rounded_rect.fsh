#version 150

uniform vec2 uSize;
uniform float uRadius;
uniform vec4 uColor;

in vec2 texCoord;
out vec4 fragColor;

// Yuvarlatılmış kutu için Signed Distance Field fonksiyonu
float sdRoundedBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    // texCoord 0-1 arası olduğu için merkeze (0,0) çekiyoruz
    vec2 halfSize = uSize * 0.5;
    vec2 centerPos = (texCoord - 0.5) * uSize;
    
    float dist = sdRoundedBox(centerPos, halfSize, uRadius);
    
    // Kenar yumuşatması (Antialiasing)
    float smoothing = 0.5;
    float alpha = 1.0 - smoothstep(-smoothing, smoothing, dist);
    
    fragColor = vec4(uColor.rgb, uColor.a * alpha);
}