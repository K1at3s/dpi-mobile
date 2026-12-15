/*
   Copyright 2025 Kyant

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
 */

package com.kyant.backdrop.internal


private const val RoundedRectSDF = """
float radiusAt(float2 centeredCoord, float4 radii) {
    if (centeredCoord.x >= 0.0) {
        if (centeredCoord.y <= 0.0) return radii.y;
        else return radii.z;
    } else {
        if (centeredCoord.y <= 0.0) return radii.x;
        else return radii.w;
    }
}

float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    float outside = length(max(cornerCoord, 0.0)) - radius;
    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);
    return outside + inside;
}

float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {
        float2 q = max(cornerCoord, 0.0);
        float len = length(q);
        if (len > 1e-5) {
            return sign(coord) * (q / len);
        }
    }
    float gradX = step(cornerCoord.y, cornerCoord.x);
    return sign(coord) * float2(gradX, 1.0 - gradX);
}"""

internal const val RoundedRectRefractionShaderString = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;
uniform float lightAngle;
uniform float bevelSpecular;

$RoundedRectSDF

float circleMap(float x) {
    return 1.0 - sqrt(max(1.0 - x * x, 0.0));
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
    float radius = radiusAt(centeredCoord, cornerRadii);
    
    float sd = sdRoundedRect(centeredCoord, halfSize, radius);
    if (-sd >= refractionHeight) {
        return content.eval(coord);
    }
    sd = min(sd, 0.0);
    
    float edge = clamp(1.0 - -sd / refractionHeight, 0.0, 1.0);
    float d = circleMap(edge) * refractionAmount;
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 radialDir = length(centeredCoord) > 0.001 ? normalize(centeredCoord) : float2(0.0);
    float2 rawGrad = gradSdRoundedRect(centeredCoord, halfSize, gradRadius) + depthEffect * radialDir;
    float2 grad = length(rawGrad) > 1e-5 ? normalize(rawGrad) : float2(0.0, -1.0);
    
    float2 refractedCoord = coord + d * grad;
    half4 color = content.eval(refractedCoord);
    if (bevelSpecular > 0.001) {
        float2 lightDir = float2(cos(lightAngle), sin(lightAngle));
        float ndl = dot(grad, lightDir);
        float litPrimary = -ndl > 0.0 ? pow(-ndl, 2.4) : 0.0;
        float litBounce = ndl > 0.0 ? pow(ndl, 2.8) : 0.0;
        float fresnel = edge * edge * edge;
        float shoulder = fresnel * (0.14 + 0.86 * litPrimary + 0.48 * litBounce);
        float caustic = sin(edge * 3.14159265) * 0.06 * (0.35 + 0.65 * max(litPrimary, litBounce));
        color.rgb += half3((shoulder + caustic) * bevelSpecular);
    }
    return color;
}"""

internal val RoundedRectRefractionWithDispersionShaderString = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;
uniform float chromaticAberration;
uniform float lightAngle;
uniform float bevelSpecular;

$RoundedRectSDF

float circleMap(float x) {
    return 1.0 - sqrt(max(1.0 - x * x, 0.0));
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
    float radius = radiusAt(centeredCoord, cornerRadii);
    
    float sd = sdRoundedRect(centeredCoord, halfSize, radius);
    if (-sd >= refractionHeight) {
        return content.eval(coord);
    }
    sd = min(sd, 0.0);
    
    float edge = clamp(1.0 - -sd / refractionHeight, 0.0, 1.0);
    float d = circleMap(edge) * refractionAmount;
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 radialDir = length(centeredCoord) > 0.001 ? normalize(centeredCoord) : float2(0.0);
    float2 rawGrad = gradSdRoundedRect(centeredCoord, halfSize, gradRadius) + depthEffect * radialDir;
    float2 grad = length(rawGrad) > 1e-5 ? normalize(rawGrad) : float2(0.0, -1.0);
    
    float2 refractedCoord = coord + d * grad;
    float cornerFactor = (centeredCoord.x * centeredCoord.y) / max(halfSize.x * halfSize.y, 1.0);
    float edgeSign = cornerFactor >= 0.0 ? 1.0 : -1.0;
    float dispersionIntensity = chromaticAberration * (cornerFactor * 0.85 + edgeSign * edge * edge * 0.28);
    float2 dispersedCoord = d * grad * dispersionIntensity;
    
    half4 color = half4(0.0);
    
    half4 red = content.eval(refractedCoord + dispersedCoord);
    color.r += red.r / 3.5;
    color.a += red.a / 7.0;
    
    half4 orange = content.eval(refractedCoord + dispersedCoord * (2.0 / 3.0));
    color.r += orange.r / 3.5;
    color.g += orange.g / 7.0;
    color.a += orange.a / 7.0;
    
    half4 yellow = content.eval(refractedCoord + dispersedCoord * (1.0 / 3.0));
    color.r += yellow.r / 3.5;
    color.g += yellow.g / 3.5;
    color.a += yellow.a / 7.0;
    
    half4 green = content.eval(refractedCoord);
    color.g += green.g / 3.5;
    color.a += green.a / 7.0;
    
    half4 cyan = content.eval(refractedCoord - dispersedCoord * (1.0 / 3.0));
    color.g += cyan.g / 3.5;
    color.b += cyan.b / 3.0;
    color.a += cyan.a / 7.0;
    
    half4 blue = content.eval(refractedCoord - dispersedCoord * (2.0 / 3.0));
    color.b += blue.b / 3.0;
    color.a += blue.a / 7.0;
    
    half4 purple = content.eval(refractedCoord - dispersedCoord);
    color.r += purple.r / 7.0;
    color.b += purple.b / 3.0;
    color.a += purple.a / 7.0;

    if (bevelSpecular > 0.001) {
        float2 lightDir = float2(cos(lightAngle), sin(lightAngle));
        float ndl = dot(grad, lightDir);
        float litPrimary = -ndl > 0.0 ? pow(-ndl, 2.4) : 0.0;
        float litBounce = ndl > 0.0 ? pow(ndl, 2.8) : 0.0;
        float fresnel = edge * edge * edge;
        float shoulder = fresnel * (0.14 + 0.86 * litPrimary + 0.48 * litBounce);
        float caustic = sin(edge * 3.14159265) * 0.06 * (0.35 + 0.65 * max(litPrimary, litBounce));
        color.rgb += half3((shoulder + caustic) * bevelSpecular);
    }
    
    return color;
}"""

internal const val DefaultHighlightShaderString = """
uniform float2 size;
uniform float4 cornerRadii;
layout(color) uniform half4 color;
uniform float angle;
uniform float falloff;

$RoundedRectSDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = coord - halfSize;
    float radius = radiusAt(centeredCoord, cornerRadii);
    
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = gradSdRoundedRect(centeredCoord, halfSize, gradRadius);
    float2 normal = float2(cos(angle), sin(angle));
    float d = dot(grad, normal);
    float absD = abs(d);
    float intensity = absD > 1e-5 ? pow(absD, falloff) : 0.0;
    return color * intensity;
}"""

internal const val AmbientHighlightShaderString = """
uniform float2 size;
uniform float4 cornerRadii;
uniform float angle;
uniform float falloff;

$RoundedRectSDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = coord - halfSize;
    float radius = radiusAt(centeredCoord, cornerRadii);
    
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = gradSdRoundedRect(centeredCoord, halfSize, gradRadius);
    float2 normal = float2(cos(angle), sin(angle));
    float d = dot(grad, normal);
    float absD = abs(d);
    float intensity = absD > 1e-5 ? pow(absD, falloff) : 0.0;
    float t = step(0.0, d);
    return half4(t, t, t, 1.0) * intensity;
}"""

internal const val LiquidGlassHighlightShaderString = """
uniform float2 size;
uniform float4 cornerRadii;
layout(color) uniform half4 primaryColor;
layout(color) uniform half4 secondaryColor;
layout(color) uniform half4 ambientColor;
uniform float angle;
uniform float falloff;

$RoundedRectSDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = coord - halfSize;
    float radius = radiusAt(centeredCoord, cornerRadii);

    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = gradSdRoundedRect(centeredCoord, halfSize, gradRadius);
    float2 lightDir = float2(cos(angle), sin(angle));
    // Screen coordinates have +y downward, so the top-left rim has grad near (-0.707, -0.707).
    // Negative dot faces the primary top-left light; positive dot is the opposite crystal bounce.
    float d = dot(grad, lightDir);
    float primary = -d > 0.0 ? pow(-d, falloff) : 0.0;
    float bounce = d > 0.0 ? pow(d, falloff * 1.15) : 0.0;
    float ambient = max(1.0 - primary - bounce, 0.0);
    return primaryColor * primary + secondaryColor * bounce + ambientColor * ambient;
}"""
