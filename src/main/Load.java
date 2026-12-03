package main;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

import org.models.RawModel;

/**
* Responsible for loading geometric data (VAO, VBO, EBO) onto the graphics card (GPU)
* via OpenGL/LWJGL, and for releasing them upon application termination. 
*/
public class Load {
	private int vaoId;
	private int vboId;
	
	private List<Integer> vaos = new ArrayList<Integer>();
	private List<Integer> vbos = new ArrayList<Integer>();
	
	/**
	* Creates a VAO for the terrain with vertex positions (attr 0), UV coordinates,
	* normal vectors, and an index array. 
	*/
	public RawModel loadTerrainData(float[] vertices,float[] texCoords,float[] normals, int[] indices) {
		vaoId = glGenVertexArrays();
		vaos.add(vaoId);
		glBindVertexArray(vaoId);
	    createVBO(0, 3, vertices);
	    createVBO(1, 2, texCoords);
	    createVBO(2, 3, normals);
	    bindIndicesBuffer(indices);
	    unbind();
		return new RawModel(vaoId, indices.length);
	}
	
	//Creates a VAO for the skybox using only vertex positions.
	public RawModel loadSkyboxData(float[] positions) {
		vaoId = glGenVertexArrays();
		vaos.add(vaoId);
		glBindVertexArray(vaoId);
		createVBO(0, 3, positions);
		unbind();
	    return new RawModel(vaoId, positions.length / 3);
	}

	/**
	* Creates a VBO, uploads the data to the GPU, and binds it to a specific
	* attribute index of the active VAO. 
	*/
	public void createVBO(int attributeNumber,int floatNumbers, float[] vertices) {
		vboId = glGenBuffers();
	    vbos.add(vboId);
	    glBindBuffer(GL_ARRAY_BUFFER, vboId);
	    FloatBuffer data = addDataToBuffer(vertices);
	    glBufferData(GL_ARRAY_BUFFER, data, GL_STATIC_DRAW);
	    glVertexAttribPointer(attributeNumber, floatNumbers, GL_FLOAT, false, 0, 0);
	    glEnableVertexAttribArray(attributeNumber);
	    glBindBuffer(GL_ARRAY_BUFFER, 0);
	}
	
	// Method for connecting indices (EBO) so that rendering is performed using indices instead of duplicate vertices.
	private void bindIndicesBuffer(int[] indices) {
	    int vboId = glGenBuffers();
	    vbos.add(vboId);
	    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, vboId);
	    IntBuffer buffer = addDataToIntegerBuffer(indices);
	    glBufferData(GL_ELEMENT_ARRAY_BUFFER, buffer, GL_STATIC_DRAW);
	}
	
	//Allocates a native direct IntBuffer in memory and copies the int[] array into it.
	private IntBuffer addDataToIntegerBuffer(int[] indices) {
	    ByteBuffer byteBuffer = ByteBuffer.allocateDirect(indices.length * 4);
	    byteBuffer.order(ByteOrder.nativeOrder());
	    IntBuffer buffer = byteBuffer.asIntBuffer();
	    buffer.put(indices).flip();
	    return buffer;
	}
	
	//Δεσμεύει native direct FloatBuffer στη μνήμη και αντιγράφει μέσα τον πίνακα float[].
	private FloatBuffer addDataToBuffer(float[] vertices) {
		ByteBuffer byteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
	    byteBuffer.order(ByteOrder.nativeOrder());
	    FloatBuffer verticesBuffer = byteBuffer.asFloatBuffer();
	    verticesBuffer.put(vertices).flip(); 
	    return verticesBuffer;
	}
	
	//Unbinds the current VBO and the current VAO from the OpenGL context.
	public void unbind() {
		glBindBuffer(GL_ARRAY_BUFFER, 0);
	    glBindVertexArray(0);
	}
	
	//Deletes all registered VAOs and VBOs and clears the lists.
	public void cleanUp() {
		for(int vao:vaos) {
			glDeleteVertexArrays(vao);
		}
		vaos.clear();
		for(int vbo:vbos) {
			glDeleteBuffers(vbo);
		}
		vbos.clear();
    }
}