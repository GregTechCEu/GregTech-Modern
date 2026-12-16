#version 150

const float INV_SQRT_2PI = 1.0 / sqrt(2.0 * 3.141592653);

uniform sampler2D DiffuseSampler;
uniform vec2 ScreenSize;
uniform vec2 OutSize;
uniform float SampleStep;
uniform float Radius;

in vec2 texCoord;
in vec2 sampleStep;

out vec4 fragColor;

vec4 symmetricSamples(float offset) {
    vec2 delta = sampleStep * offset;
    return texture(DiffuseSampler, texCoord + delta) + texture(DiffuseSampler, texCoord - delta);
}

float gaussianWeight(float x, float sigma) {
    float invSigma = 1.0 / sigma;
    return (INV_SQRT_2PI * invSigma) * exp(-(x * x) * (0.5 * invSigma * invSigma));
}

vec4 gaussianBlur() {
    float totalWeight = gaussianWeight(0.0, Radius);
    vec4 sum = texture(DiffuseSampler, texCoord) * totalWeight;
    for (float x = 1.0; x < Radius; x += 1.0) {
        float weight = gaussianWeight(x, Radius);
        sum += symmetricSamples(x) * weight;
        totalWeight += 2.0 * weight;
    }
    return sum / totalWeight;
}

void main() {
    // Only exact 2:1 downsampling with a one-screen-pixel step has these fixed sample positions.
    if (SampleStep != 1.0 || 2.0 * OutSize != ScreenSize) {
        fragColor = gaussianBlur();
        return;
    }

    // Distribute the normalized Gaussian weights over the source texels they touch.
    // Adjacent weights a and b become one linear sample at offset b / (a + b) with weight a + b.
    // Offsets below are in screen pixels, so a half-resolution texel spans two steps.
    vec2 inputSize = vec2(textureSize(DiffuseSampler, 0));
    if (Radius == 3.0 && inputSize == ScreenSize) {
        // The first pass samples halfway between full-resolution texel centers.
        fragColor = texture(DiffuseSampler, texCoord) * 0.4330712107
            + symmetricSamples(1.8143309372) * 0.2834643946;
    } else if (inputSize != OutSize) {
        fragColor = gaussianBlur();
    } else if (Radius == 3.0) {
        fragColor = texture(DiffuseSampler, texCoord) * 0.4330712107
            + symmetricSamples(2.0) * 0.2834643946;
    } else if (Radius == 5.0) {
        fragColor = texture(DiffuseSampler, texCoord) * 0.2497265314
            + symmetricSamples(2.7690248848) * 0.3751367343;
    } else if (Radius == 7.0) {
        fragColor = texture(DiffuseSampler, texCoord) * 0.1751972080
            + symmetricSamples(2.9394709346) * 0.3173132748
            + symmetricSamples(6.0) * 0.0950881212;
    } else if (Radius == 9.0) {
        fragColor = texture(DiffuseSampler, texCoord) * 0.1348699555
            + symmetricSamples(2.9632074677) * 0.2538610175
            + symmetricSamples(6.7896950574) * 0.1787040048;
    } else {
        fragColor = gaussianBlur();
    }
}
