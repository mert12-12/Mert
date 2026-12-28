#version 330

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

// Cerceve kalinligi (piksel). Daha kalin icin artir.
const int THICKNESS = 3;

void main(){
    vec2 oneTexel = 1.0 / InSize;
    vec4 center = texture(InSampler, texCoord);
    vec3 colorSum = center.rgb * center.a;
    float alphaSum = center.a;
    float edge = 0.0;

    for (int i = 1; i <= THICKNESS; i++) {
        vec2 x = vec2(oneTexel.x * float(i), 0.0);
        vec2 y = vec2(0.0, oneTexel.y * float(i));
        vec4 samples[4] = vec4[4](
            texture(InSampler, texCoord - x),
            texture(InSampler, texCoord + x),
            texture(InSampler, texCoord - y),
            texture(InSampler, texCoord + y)
        );
        for (int j = 0; j < 4; j++) {
            edge = max(edge, abs(center.a - samples[j].a));
            colorSum += samples[j].rgb * samples[j].a;
            alphaSum += samples[j].a;
        }
    }

    fragColor = vec4(colorSum / max(alphaSum, 0.0001), edge);
}
