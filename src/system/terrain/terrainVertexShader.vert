#version 400

// Vertex inputs from the terrain VAO
layout (location = 0) in vec3 position;
layout (location = 1) in vec2 textureCoords;
layout (location = 2) in vec3 normal;

out vec2 pass_textureCoords;
out vec3 surfaceNormal;
out vec3 toLightVector;
out float pass_height;
out vec3 pass_worldPosition;


uniform mat4 transformationMatrix;
uniform mat4 projectionMatrix;
uniform mat4 viewMatrix;

// Position of the light source in world space
uniform vec3 lightPosition;

void main(void) {
	// Position in world space
    vec4 worldPosition = transformationMatrix * vec4(position, 1.0);
    gl_Position = projectionMatrix * viewMatrix * worldPosition;
	
    pass_textureCoords = textureCoords;
    
    // We calculate the normal in "world space"
    surfaceNormal = (transformationMatrix * vec4(normal, 0.0)).xyz;
    
    // Vector from the vertex to the light
    toLightVector = lightPosition - worldPosition.xyz;

	// Peak elevation and global position for texture blending and path tracing
	pass_height = position.y;
	pass_worldPosition = worldPosition.xyz;
}