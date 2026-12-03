#version 400

// Data passed from the vertex shader
in vec2 pass_textureCoords;
in vec3 surfaceNormal;
in vec3 toLightVector;
in float pass_height; 
in vec3 pass_worldPosition;

out vec4 out_Color;

// Texture samplers by elevation zone and trail texture
uniform sampler2D textureLow;  
uniform sampler2D textureMid;
uniform sampler2D textureHigh; 
uniform sampler2D texturePath;

// Light source color
uniform vec3 lightColour;

// Parameters for position, width, transition zone, and the sinusoidal curve of the pathuniform float pathZCenter; 
uniform float pathZCenter; 
uniform float pathWidth;  
uniform float pathBlendWidth;  
uniform float pathCurveAmplitude; 
uniform float pathCurveFrequency;


void main(void) {
	// Normalization of lighting and surface vectors
	vec3 unitNormal = normalize(surfaceNormal);
	vec3 unitLightVector = normalize(toLightVector);

	// Calculation of ambient lighting with a minimum brightness (ambient floor) of 0.5	float nDotl = dot(unitNormal, unitLightVector);
	float nDotl = dot(unitNormal, unitLightVector);
	float brightness = max(nDotl, 0.5);
	vec3 diffuse = brightness * lightColour;

	// Sampling of soil textures by elevation zone
	float blendFactor = clamp(pass_height / 5.0, 0.0, 1.0);
	vec4 colorLow = texture(textureLow, pass_textureCoords);
	vec4 colorMid  = texture(textureMid, pass_textureCoords);
	vec4 colorHigh = texture(textureHigh, pass_textureCoords);
	
	// Smooth blending of textures as `pass_height` increases
	float midFactor  = smoothstep(3.0, 8.0, pass_height); 
	float highFactor = smoothstep(9.0, 18.0, pass_height);
	
	vec4 terrainTexture = mix(colorLow, colorMid, midFactor);
	terrainTexture = mix(terrainTexture, colorHigh, highFactor);

	// Calculation of the fragment's distance from the wavy center of the path along the Z-axis
	float dynamicZCenter = pathZCenter + sin(pass_worldPosition.x * pathCurveFrequency) * pathCurveAmplitude; 
	float distToPath = abs(pass_worldPosition.z - dynamicZCenter);
		
	// Prevent division if `pathBlendWidth` is zero or negative
	float safeBlendWidth = max(pathBlendWidth, 0.001); 
	float pathMask = smoothstep(pathWidth, pathWidth + safeBlendWidth, distToPath);

	vec4 pathColor = texture(texturePath, pass_textureCoords); 
	vec4 finalTexture = mix(pathColor, terrainTexture, pathMask);

	// Final fragment color with multiplication of lighting and texture
	out_Color = vec4(diffuse, 1.0) * finalTexture;
}