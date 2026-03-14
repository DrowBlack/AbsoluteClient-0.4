#version 150

in vec3 Position;
in vec3 Normal;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;

out vec3 vertexPosition;
out vec3 vertexNormal;
out vec2 texCoord;

void main() {
    vertexPosition = Position;
    vertexNormal = normalize(IViewRotMat * Normal);
    texCoord = UV0;
    
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
