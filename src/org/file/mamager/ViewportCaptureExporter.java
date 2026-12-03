package org.file.manager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

import javax.imageio.ImageIO;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

//Class for capturing and saving a top-down view (plan view) of the terrain from the current OpenGL viewport to a PNG file.
public class ViewportCaptureExporter {

	/**
	* Reads the RGB pixels from the current OpenGL framebuffer and writes them to a PNG file. 
	* Must be called within the render thread at the moment the frame has been rendered. 
	*/
    public static void saveViewportAsPng(int width, int height, File outputFile) throws IOException {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Οι διαστάσεις width και height πρέπει να είναι θετικές.");
        }

        ByteBuffer buffer = BufferUtils.createByteBuffer(width * height * 3);

        // Reads the RGB bytes of the active framebuffer
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glReadPixels(0, 0, width, height, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, buffer);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // OpenGL starts from the bottom-left, while BufferedImage starts from the top-left
        for (int y = 0; y < height; y++) {
            int flippedY = height - 1 - y;
            for (int x = 0; x < width; x++) {
                int index = (x + flippedY * width) * 3;
                int r = buffer.get(index) & 0xFF;
                int g = buffer.get(index + 1) & 0xFF;
                int b = buffer.get(index + 2) & 0xFF;

                int rgb = (r << 16) | (g << 8) | b;
                image.setRGB(x, y, rgb);
            }
        }

        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        ImageIO.write(image, "PNG", outputFile);
    }
}
