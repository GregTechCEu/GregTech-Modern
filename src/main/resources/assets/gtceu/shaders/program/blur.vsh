#version 150

in vec4 Position;

uniform vec2 OutSize;
uniform vec2 ScreenSize;
uniform vec2 BlurDir;
uniform float SampleStep;

out vec2 texCoord;
out vec2 sampleStep;

void main() {
    // Cover the entire output regardless of the main target's projection.
    texCoord = Position.xy / OutSize;
    gl_Position = vec4(texCoord * 2.0 - 1.0, 0.2, 1.0);

    // Keep the configured blur radius in screen pixels, even for the smaller targets.
    sampleStep = BlurDir * SampleStep / ScreenSize;
}
