#version 150

in vec3 Position;

uniform mat4 ProjMat;
uniform mat4 ModelViewMat;

out vec2 scaledCoord;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    // Java'daki X ve Y koordinatlarını (p.x, p.y) direkt Fragment'a gönderiyoruz!
    scaledCoord = Position.xy; 
}