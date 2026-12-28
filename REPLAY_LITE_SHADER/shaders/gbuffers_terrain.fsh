#version 330 compatibility

uniform sampler2D gtexture;
uniform sampler2D lightmap;

in vec2 novaTexCoord;
in vec2 novaLightCoord;
in vec4 novaVertexColor;

out vec4 fragColor;

void main() {
    vec4 base = texture(gtexture, novaTexCoord) * novaVertexColor;
    vec3 light = texture(lightmap, novaLightCoord).rgb;
    vec3 colour = base.rgb * light;

    // Very subtle cinematic grade; intentionally avoids extra render passes.
    colour = mix(colour, colour * vec3(1.025, 1.015, 0.985), 0.12);
    fragColor = vec4(colour, base.a);
}
