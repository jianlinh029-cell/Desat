#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform DesatConfig {
    float Strength;
    float Protect;
    float ProtectThreshold;
    float ProtectSoftness;
};

out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec4 src = texture(InSampler, texCoord);
    vec3 c = src.rgb;

    float luma = dot(c, LUMA);
    vec3 gray = vec3(luma);

    float maxC = max(c.r, max(c.g, c.b));
    float minC = min(c.r, min(c.g, c.b));
    float chroma = maxC - minC;

    float protectMask = smoothstep(ProtectThreshold, ProtectThreshold + ProtectSoftness, chroma);
    float amount = Strength * (1.0 - protectMask * Protect);

    vec3 outColor = mix(c, gray, amount);

    // keep midtone contrast from collapsing
    outColor = clamp((outColor - 0.5) * 1.06 + 0.5, 0.0, 1.0);

    float d = (hash(gl_FragCoord.xy) - 0.5) / 255.0;
    fragColor = vec4(outColor + d, 1.0);
}
