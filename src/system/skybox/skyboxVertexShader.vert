#version 400

// Skybox cube vertex position in the VAO (attribute index 0)
layout (location = 0) in vec3 position;

// Vertex direction, interpolated and passed to the fragment shader
out vec3 vDir;

uniform mat4 projectionMatrix;
uniform mat4 viewMatrix;

void main() {
	// We use the position of the vertex on the cube as a direction vector for the sky
    vDir = position;
	
	// We remove the translation from the viewMatrix so that the cube does not move
	// along with the camera in space, keeping only its rotation
    mat4 viewOnlyRotation = mat4(mat3(viewMatrix));
    gl_Position = projectionMatrix * viewOnlyRotation * vec4(position, 1.0);
}