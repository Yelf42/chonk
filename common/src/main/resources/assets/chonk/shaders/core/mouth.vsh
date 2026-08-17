#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameTime;

out vec2 localCoord;
out vec3 data;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    localCoord = UV0;
    data = Color.rgb;
}