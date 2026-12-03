package org.textures;

//This class represents a texture object for 3D models or surfaces, loading and storing
//the OpenGL ID of the base texture
public class Texture {
	
    private int diffuseTexture;
    private String path;
    
	public Texture(String path) {
        this.diffuseTexture = LoadTexture.loadTexture(path);
        this.path = path;
    }

	public int getDiffuseTextureID() {
		return diffuseTexture;
	}

	public String getPath() {
		return path;
	}
	
	
	
	
	
}
 