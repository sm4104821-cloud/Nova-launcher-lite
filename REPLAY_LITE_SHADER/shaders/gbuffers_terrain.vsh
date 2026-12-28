#version 330 compatibility

out vec2 novaTexCoord;
out vec2 novaLightCoord;
out vec4 novaVertexColor;

void main() {
    gl_Position = ftransform();
    novaTexCoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    novaLightCoord = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    novaVertexColor = gl_Color;
}
