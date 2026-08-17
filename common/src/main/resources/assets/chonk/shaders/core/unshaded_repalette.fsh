#version 150

uniform sampler2D Sampler0;

in vec2 texCoord;
in vec4 vertColor;

out vec4 fragColor;

// TODO uniform
const int COLOR_COUNT = 6;
const vec3[] COLORS = vec3[](
    vec3(38.0/255.0, 13.0/255.0, 52.0/255.0),
    vec3(69.0/255.0, 36.0/255.0, 89.0/255.0),
    vec3(135.0/255.0, 40.0/255.0, 106.0/255.0),
    vec3(208.0/255.0, 55.0/255.0, 145.0/255.0),
    vec3(254.0/255.0, 108.0/255.0, 144.0/255.0),
    vec3(255.0/255.0, 204.0/255.0, 216.0/255.0)
);

vec3 palette(float v) {
    int idx = int(floor(v * float(COLOR_COUNT)));
    idx = clamp(idx, 0, COLOR_COUNT - 1);
    return COLORS[idx];
}

void main() {
    vec4 texCol = texture(Sampler0, texCoord);
    if (texCol.a <= 0.00001f) {
        fragColor = vertColor;
    } else {
        fragColor = vec4(palette(texCol.r - 0.1), 1.0);
    }
}