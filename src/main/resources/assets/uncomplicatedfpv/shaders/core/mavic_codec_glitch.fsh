#version 150

uniform sampler2D Sampler0;
uniform vec2 ScreenSize;
uniform float Time;
uniform float Intensity;
uniform float Blackout;

in vec2 texCoord0;

out vec4 fragColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 blockOffset(vec2 blockId, float frame, float corruption) {
    float n = hash12(blockId + frame * 0.071);
    float blockActive = step(1.0 - corruption, n);
    float direction = step(0.5, hash12(blockId + 19.7)) * 2.0 - 1.0;
    float amount = (hash12(blockId + 51.3 + frame) * 2.0 + 0.35) * corruption;
    return vec2(direction * amount * 0.045, (hash12(blockId + 5.1) - 0.5) * blockActive * corruption * 0.012) * blockActive;
}

void main() {
    vec2 uv = texCoord0;
    vec2 px = uv * ScreenSize;
    float signal = clamp(Intensity, 0.0, 1.0);
    float terminal = clamp(Blackout, 0.0, 1.0);
    float corruption = clamp(signal * 0.55 + terminal * 0.9, 0.0, 1.0);
    float frame = floor(Time * (2.0 + corruption * 3.0));

    float macroSize = mix(32.0, 12.0, signal) + terminal * 20.0;
    vec2 blockId = floor(px / macroSize);
    vec2 local = fract(px / macroSize);

    vec2 offset = blockOffset(blockId, frame, corruption);
    float rowNoise = hash12(vec2(floor(px.y / mix(18.0, 7.0, corruption)), frame));
    float rowTear = smoothstep(0.78 - terminal * 0.35, 1.0, rowNoise) * corruption;
    offset.x += (rowNoise - 0.5) * rowTear * (0.075 + terminal * 0.09);

    float lostBlock = step(1.0 - (0.055 * signal + 0.42 * terminal), hash12(blockId + frame * 1.37));
    float stuckBlock = step(1.0 - (0.035 * signal + 0.2 * terminal), hash12(blockId + floor(frame / 5.0) * 2.1));
    vec2 stuckOffset = blockOffset(blockId, floor(frame / 6.0), corruption * 0.8);
    vec2 sampleUv = clamp(uv + mix(offset, stuckOffset, stuckBlock), vec2(0.001), vec2(0.999));

    vec4 base = texture(Sampler0, sampleUv);
    float chroma = (0.0015 + corruption * 0.007 + terminal * 0.012);
    vec2 chromaDir = vec2(hash12(blockId + 4.0) - 0.5, hash12(blockId + 9.0) - 0.5);
    chromaDir = normalize(chromaDir + vec2(0.001, 0.0)) * chroma;

    float red = texture(Sampler0, clamp(sampleUv + chromaDir, vec2(0.001), vec2(0.999))).r;
    float green = base.g;
    float blue = texture(Sampler0, clamp(sampleUv - chromaDir, vec2(0.001), vec2(0.999))).b;
    vec3 color = vec3(red, green, blue);

    float quantSteps = mix(64.0, 10.0, corruption);
    color = floor(color * quantSteps) / quantSteps;

    vec2 borderDistance = min(local, 1.0 - local);
    float border = 1.0 - smoothstep(0.0, 0.045 + corruption * 0.05, min(borderDistance.x, borderDistance.y));
    float edgeMask = 1.0 - border * corruption * 0.55;
    color = mix(color * (0.9 - corruption * 0.16), color, edgeMask);

    float dropoutNoise = hash12(blockId + vec2(frame * 0.41, frame * 0.17));
    vec3 dropout = mix(vec3(0.015, 0.018, 0.022), vec3(0.78, 0.8, 0.79), step(0.5, dropoutNoise));
    color = mix(color, dropout, lostBlock * (0.42 + terminal * 0.52));

    float scanDrop = step(1.0 - terminal * 0.22, rowNoise) * terminal;
    color = mix(color, vec3(0.0), scanDrop * 0.7);

    float flicker = hash12(vec2(frame, 7.13));
    color *= 1.0 - terminal * 0.28 * flicker;

    float alpha = clamp(signal * 0.62 + terminal * 0.98, 0.0, 0.995);
    fragColor = vec4(color, alpha);
}
