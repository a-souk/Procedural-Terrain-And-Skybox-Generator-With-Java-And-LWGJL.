package org.textures;

import static org.lwjgl.opengl.GL11.*;

import java.util.HashMap;
import java.util.Map;

import org.file.manager.ImageLoader;
import org.lwjgl.opengl.GL11;

//This class manages the loading of 2D textures in OpenGL and maintains a map of texture IDs
//keyed by filename to avoid redundant loading.
public class LoadTexture {
	private static Map<String, Integer> loadedTextures = new HashMap<>();

    public static int loadTexture(String fileName) {
        if (loadedTextures.containsKey(fileName)) {
            return loadedTextures.get(fileName);
        }

        //We call on Java to provide us with the data
        TextureData data = ImageLoader.decodeTextureFile(fileName);

        //We use OpenGL to create the ID
        int textureID = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, textureID);

        // OpenGL Settings
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

        // Upload to GPU
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, data.getWidth(), data.getHeight(), 
                     0, GL_RGBA, GL_UNSIGNED_BYTE, data.getBuffer());

        glBindTexture(GL_TEXTURE_2D, 0);
        
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);

        loadedTextures.put(fileName, textureID);
        return textureID;
    }
}
