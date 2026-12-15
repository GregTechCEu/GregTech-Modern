#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 highlight = texture(DiffuseSampler, texCoord);
    if (highlight.a == 0.0) {
        discard;
    }
    fragColor = highlight;
}
