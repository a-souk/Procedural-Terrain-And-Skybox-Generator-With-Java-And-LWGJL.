package org.textures;

import java.nio.ByteBuffer;

/**
* This class contains the decoded pixels of an image (ByteBuffer) along with its dimensions (width and height),
* so that they can be easily passed to OpenGL for texture creation. 
*/
public class TextureData {
	private int width;
	private int height;
	private ByteBuffer buffer;
	
	public TextureData(ByteBuffer buffer, int width, int height) {
		this.buffer = buffer;
		this.width = width;
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public ByteBuffer getBuffer() {
		return buffer;
	}

}
