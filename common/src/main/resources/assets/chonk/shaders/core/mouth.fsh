#version 150

// Based on https://www.shadertoy.com/view/XXtBRr
// By xxidbr9

uniform float GameTime;

in vec2 localCoord;
in vec3 data;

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

const float SPIN_ROTATION = -2.0;
const float SPIN_SPEED = 7.0;
const float CONTRAST = 3.5;
const float SPIN_AMOUNT = 0.25;
const float SPIN_EASE = 1.0;
const float PI = 3.14159265359;

vec4 effect(vec2 coords, float time) {

    vec2 uv = (coords - vec2(0.5)) * 1.5;
    float uv_len = length(uv);

    float speed = SPIN_ROTATION * SPIN_EASE * 0.2 * time + 302.2; // Rotation added here
    float new_pixel_angle = atan(uv.y, uv.x) + speed - SPIN_EASE * 20.0 * (SPIN_AMOUNT * uv_len + (1.0 - SPIN_AMOUNT));

    vec2 mid = vec2(0.5);
    uv = vec2(uv_len * cos(new_pixel_angle) + mid.x, uv_len * sin(new_pixel_angle) + mid.y) - mid;

    uv *= 30.0;
    speed = time * SPIN_SPEED;

    vec2 uv2 = vec2(uv.x + uv.y);

    for (int i = 0; i < 5; i++) {
        uv2 += sin(max(uv.x, uv.y)) + uv;
        uv += 0.5 * vec2(cos(5.1123314 + 0.353 * uv2.y + speed * 0.131121), sin(uv2.x - 0.113 * speed));
        uv -= cos(uv.x + uv.y) - sin(uv.x * 0.711 - uv.y);
    }

    float contrast_mod = 0.25 * CONTRAST + 0.5 * SPIN_AMOUNT + 1.2;
    float paint_res = min(2.0, max(0.0, length(uv) * 0.035 * contrast_mod));

    float color_pos = paint_res * float(COLOR_COUNT) / 2.0;
    color_pos = clamp(color_pos, 0.0, float(COLOR_COUNT));

    int color_index = int(round(color_pos));
    color_index = max(color_index - 1, 0);
    vec3 color = COLORS[color_index];

    return vec4(color, 1.0);
}

vec2 pixelate(vec2 uv, float width) {
    float pixelsPerSide = width * 16.0;
    float pixelSize = 1.0 / pixelsPerSide;
    return (floor(uv / pixelSize) + 0.5) * pixelSize;
}

void main() {
    fragColor = effect(pixelate(localCoord.yx, data.x * 255.0f), GameTime * 2000.0);
}