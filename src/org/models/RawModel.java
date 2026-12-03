package org.models;


//This class holds basic information about a loaded model: the VAO ID and the number of vertices to be drawn.
public class RawModel {
    private int vaoID;
    private int vertexCount;

    public RawModel(int vaoID, int vertexCount) {
        this.vaoID = vaoID;
        this.vertexCount = vertexCount;
    }

    public int getVaoID() { 
    	return vaoID; 
    	}
    
    public int getVertexCount() {
    	return vertexCount; 
    	}
}
