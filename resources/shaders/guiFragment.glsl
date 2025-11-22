#version 330 core

in vec2 fragTexCoord;
out vec4 fragColor;

uniform sampler2D textureSampler;
uniform vec4 tint;

void main() {
    vec4 texColor = texture(textureSampler, fragTexCoord);
    fragColor = texColor* tint;
}