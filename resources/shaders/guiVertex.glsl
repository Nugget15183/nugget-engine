#version 330 core

layout(location = 0) in vec2 position;
layout(location = 1) in vec2 texCoord;

uniform vec2 guiPosition;   // normalized 0..1
uniform vec2 guiSize;       // normalized 0..1
//uniform vec2 windowSize;    // pixel size

out vec2 fragTexCoord;

void main() {
    vec2 screenPos = position * guiSize + guiPosition;

    screenPos = screenPos * 2.0 - 1.0;
    screenPos.y = -screenPos.y;

    //float aspect = windowSize.x / windowSize.y;
    //screenPos.x /= aspect;

    gl_Position = vec4(screenPos, 0.0, 1.0);
    fragTexCoord = texCoord;
}
