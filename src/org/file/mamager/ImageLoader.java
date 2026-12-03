package org.file.manager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import javax.imageio.ImageIO;

import org.textures.TextureData;

public class ImageLoader {
	
	/*
	* Decodes a texture image either from the classpath (e.g., embedded within
	* the JAR or in the project's resource folders) or from the disk file system,
	* converting its pixels to (RGBA) format and inverting the Y-axis for
	* compatibility with OpenGL texture coordinates. 
	*/
	public static TextureData decodeTextureFile(String fileName) {
		//Reading from a .jar file as well
        InputStream is = ImageLoader.class.getResourceAsStream(fileName);
        if (is == null) {
            File file = new File(fileName);
            if (file.exists() && file.isFile()) {
                try { 
                    is = new FileInputStream(file);
                } catch (Exception e) { 
                    e.printStackTrace();
                    throw new RuntimeException("Failed to open file: " + fileName);
                }
            }
        }

        if (is == null) {
            throw new RuntimeException("Texture not found: " + fileName);
        }
        //Reading from a hard disk        
        try (InputStream stream = is) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new RuntimeException("Unsupported or corrupted image: " + fileName);
            }

            int width = image.getWidth();
            int height = image.getHeight();

            int[] pixels = new int[width * height];
            image.getRGB(0, 0, width, height, pixels, 0, width);

            ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * 4);
            buffer.order(ByteOrder.nativeOrder());

            for (int y = height - 1; y >= 0; y--) {
                for (int x = 0; x < width; x++) {
                    int pixel = pixels[y * width + x];
                    buffer.put((byte) ((pixel >> 16) & 0xFF)); // Red
                    buffer.put((byte) ((pixel >> 8) & 0xFF));  // Green
                    buffer.put((byte) (pixel & 0xFF));         // Blue
                    buffer.put((byte) ((pixel >> 24) & 0xFF)); // Alpha
                }
            }
            buffer.flip();

            return new TextureData(buffer, width, height);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load texture: " + fileName);
        }
    }
}
