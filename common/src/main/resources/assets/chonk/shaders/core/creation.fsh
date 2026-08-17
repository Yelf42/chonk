#version 150

// Loosely based on https://www.shadertoy.com/view/ldscWH
// By Shane
// Noise functions mainly

in vec3 localPos;
in vec3 localCamPos;
out vec4 fragColor;

// TODO replace with uniform
const int COLOR_COUNT = 6;
const vec3[] COLORS = vec3[](
    vec3(38.0f/255.0f, 13.0f/255.0f, 52.0f/255.0f),    //#260d34
    vec3(69.0f/255.0f, 36.0f/255.0f, 89.0f/255.0f),    //#452459
    vec3(135.0f/255.0f, 40.0f/255.0f, 106.0f/255.0f),  //#87286a
    vec3(208.0f/255.0f, 55.0f/255.0f, 145.0f/255.0f),  //#d03791
    vec3(254.0f/255.0f, 108.0f/255.0f, 144.0f/255.0f), //#fe6c90
    vec3(255.0f/255.0f, 204.0f/255.0f, 216.0f/255.0f)  //#ffccd8
);

const float PIXEL_SIZE = 1.0f / 12.0f;

vec3 hash33(vec3 p) {
    float n = sin(dot(p, vec3(7.0, 157.0, 113.0)));
    return fract(vec3(2097152.0, 262144.0, 32768.0) * n) * 2.0 - 1.0;
}

float tetraNoise(in vec3 p) {
    vec3 i = floor(p + dot(p, vec3(1.0 / 3.0)));
    p -= i - dot(i, vec3(1.0 / 6.0));

    vec3 i1 = step(p.yzx, p), i2 = max(i1, 1.0 - i1.zxy);
    i1 = min(i1, 1.0 - i1.zxy);

    vec3 p1 = p - i1 + 1.0 / 6.0, p2 = p - i2 + 1.0 / 3.0, p3 = p - 0.5;

    vec4 v = max(0.5 - vec4(dot(p, p), dot(p1, p1), dot(p2, p2), dot(p3, p3)), 0.0);
    vec4 d = vec4(dot(p, hash33(i)), dot(p1, hash33(i + i1)),
    dot(p2, hash33(i + i2)), dot(p3, hash33(i + 1.0)));

    return clamp(dot(d, v * v * v * 8.0) * 1.732 + 0.5, 0.0, 1.0);
}

// Skews x toward 0 (b < 0.5) or 1 (b > 0.5)
float bias(float x, float b) {
    return pow(x, log(b) / log(0.5));
}

// Sharpens the S-curve around 0.5
// g > 0.5 = steeper/taller peaks
// g < 0.5 flattens toward mid
float gain(float x, float g) {
    return x < 0.5
    ? 0.5 * bias(2.0 * x, g)
    : 1.0 - 0.5 * bias(2.0 - 2.0 * x, g);
}

float streakDither(vec3 p) {
    // Compress one axis to create elongated structures.
    p *= vec3(1.0, 0.25, 1.0);

    float n1 = tetraNoise(p);
    float n2 = tetraNoise(p * 2.7 + vec3(17.3, 4.1, 9.7));

    // Combine two scales so it isn't just smooth blobs.
    return n1 * 0.7 + n2 * 0.3;
}

vec3 paletteNoise2(vec3 p) {
    float n = tetraNoise(p);
    n = gain(n, 0.2);

    float palettePos = n * float(COLOR_COUNT);
    int baseIndex = int(floor(palettePos));

    float fraction = fract(palettePos);
    float dither = streakDither(p);

    // Shift the boundary between the two colors.
    if (fraction < dither * 0.35) {
        baseIndex--;
    }

    if (fraction > 1.0 - (1.0 - dither) * 0.35) {
        baseIndex++;
    }

    baseIndex = clamp(baseIndex, 0, COLOR_COUNT - 1);

    return COLORS[baseIndex];
}

vec3 paletteNoise(vec3 p) {
    float n = tetraNoise(p);
    n = gain(n, 0.2);
    int idx = int(floor(n * float(COLOR_COUNT)));
    idx = clamp(idx, 0, COLOR_COUNT - 1);
    return COLORS[idx];
}

void main() {
    vec3 pixelPos = (floor(localPos / PIXEL_SIZE) + 0.5) * PIXEL_SIZE;
    vec3 viewDir = normalize(pixelPos - localCamPos);
    vec3 samplePos = pixelPos * 0.2 + viewDir;
    fragColor = vec4(paletteNoise2(samplePos), 1.0);
}