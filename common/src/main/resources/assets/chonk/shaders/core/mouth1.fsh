#version 150

uniform float GameTime;

in vec2 localCoord;
in vec3 data;

out vec4 fragColor;

const float CELL_SIZE        = 0.3;
const float RIPPLE_PERIOD    = 7.0;
const float RIPPLE_LIFETIME  = 6.0;
const float EDGE_SOFTNESS    = 0.02;

const float SIGMA_START       = 0.02;
const float SIGMA_END         = 0.12;
const float SIGMA_CUTOFF_MULT = 2.5;
const float SPREAD_RATE       = 4.0;
const float ATTACK_FRAC       = 0.15;
const float DECAY_RATE        = 2.5;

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

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}
vec2 hash22(vec2 p) {
    float n1 = hash21(p);
    float n2 = hash21(p + n1 + 7.0);
    return vec2(n1, n2);
}

float gaussian(float dist, float sigma) {
    return exp(-(dist * dist) / (2.0 * sigma * sigma));
}

float spreadEase(float ageFrac) {
    return 1.0 - exp(-ageFrac * SPREAD_RATE);
}

float amplitude(float ageFrac) {
    float attack = smoothstep(0.0, ATTACK_FRAC, ageFrac);
    float decayFrac = clamp((ageFrac - ATTACK_FRAC) / (1.0 - ATTACK_FRAC), 0.0, 1.0);
    return attack * exp(-decayFrac * DECAY_RATE);
}

float rippleFromCell(vec2 cellId, vec2 pos, float time) {
    float stagger = hash21(cellId + 17.0) * RIPPLE_PERIOD;
    float shiftedTime = time + stagger;
    float cycleIndex = floor(shiftedTime / RIPPLE_PERIOD);
    float age = shiftedTime - cycleIndex * RIPPLE_PERIOD;

    if (age > RIPPLE_LIFETIME) return 0.0;

    vec2 cycleSeed = cellId + cycleIndex * 13.7;
    vec2 origin = (cellId + hash22(cycleSeed)) * CELL_SIZE;

    float ageFrac = clamp(age / RIPPLE_LIFETIME, 0.0, 1.0);
    float sigma = mix(SIGMA_START, SIGMA_END, spreadEase(ageFrac));
    float dist = distance(pos, origin);

    float cutoff = sigma * SIGMA_CUTOFF_MULT;
    if (dist > cutoff + EDGE_SOFTNESS) return 0.0;
    float edgeMask = 1.0 - smoothstep(cutoff - EDGE_SOFTNESS, cutoff, dist);

    float amp = amplitude(ageFrac);
    float rawHeight = gaussian(dist, sigma) * amp;

    return rawHeight * edgeMask;
}

float rippleField(vec2 pos, float time) {
    vec2 cell = floor(pos / CELL_SIZE);
    float height = 0.0;
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 neighbor = cell + vec2(float(x), float(y));
            height = max(height, rippleFromCell(neighbor, pos, time));
        }
    }
    return height;
}

vec2 pixelate(vec2 uv, float width) {
    float pixelsPerSide = width * 16.0;
    float pixelSize = 1.0 / pixelsPerSide;
    return (floor(uv / pixelSize) + 0.5) * pixelSize;
}

const int SHADES_BETWEEN = 2;
const int TOTAL_SHADES = (COLOR_COUNT - 1) * (SHADES_BETWEEN + 1) + 1;

vec3 shadeAt(int i) {
    int segment = i / (SHADES_BETWEEN + 1);
    int stepInSegment = i - segment * (SHADES_BETWEEN + 1);
    segment = min(segment, COLOR_COUNT - 2);
    float frac = float(stepInSegment) / float(SHADES_BETWEEN + 1);
    return mix(COLORS[segment], COLORS[segment + 1], frac);
}

vec3 palette(float t) {
    t = clamp(t, 0.0, 1.0);
    float scaled = t * float(TOTAL_SHADES - 1);
    int idx = int(round(scaled));
    idx = clamp(idx, 0, TOTAL_SHADES - 1);
    return shadeAt(idx);
}

void main() {
    vec2 pixelCoord = pixelate(localCoord, data.x * 255.0f);
    float height = rippleField(pixelCoord, GameTime * 2000.0);
    fragColor = vec4(vec3(palette(height)), 1.0);
}