#version 150

uniform vec2 uLocation;
uniform float uRadius;
uniform vec4 uColor;

in vec2 texCoord;
in vec2 fragCoord; // Passed from vertex shader if needed, or we use gl_FragCoord if we can pass screen size

out vec4 fragColor;

void main() {
    // Simple radial gradient
    // We assume drawing a quad creating the context
    // gl_FragCoord is window-relative coordinates
    
    float dist = distance(gl_FragCoord.xy, uLocation);
    float alpha = 1.0 - smoothstep(0.0, uRadius, dist);
    
    // Apply quadratic falloff for "soft" light
    alpha = pow(alpha, 2.0);

    fragColor = vec4(uColor.rgb, uColor.a * alpha);
}
