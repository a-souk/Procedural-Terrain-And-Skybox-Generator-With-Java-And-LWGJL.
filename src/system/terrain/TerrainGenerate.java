package system.terrain;

import org.maths.Vector3f;


//This class generates the geometry (vertices, textureCoords, normals, indices) of a terrain tile as a grid of vertices.
public class TerrainGenerate {

	private float[] vertices;
    private float[] textureCoords;
    private float[] normals;
    private int[] indices;
    
    private float x;
    private float z;
    
    
 // Grid density per side, texture repetition, and physical size of the floor tile
    private static final int VERTEX_COUNT = 100;
    private static final float TILING = 1.0f;
    protected static final float SIZE = 500;
    
    // Ground-level reference for consistent performance between adjacent tiles
    private HeightProvider heightProvider;
    
    
    //Calculates the position of the tile from the grid coordinates (gridX, gridZ) and immediately constructs the terrain mesh. 
    public TerrainGenerate(int gridX, int gridZ, HeightProvider provider) {
    	this.x = gridX * SIZE;
        this.z = gridZ * SIZE;
        this.heightProvider = provider;
        generateTerrain();
    }
    
    
    //Creates the vertices, UV coordinates, normals, and triangle indices
    private void generateTerrain() {
        int count = VERTEX_COUNT * VERTEX_COUNT;
        vertices = new float[count * 3];
        textureCoords = new float[count * 2];
        indices = new int[6 * (VERTEX_COUNT - 1) * (VERTEX_COUNT - 1)];
        this.normals = new float[count * 3];
        
        int vertexPointer = 0;
        for (int i = 0; i < VERTEX_COUNT; i++) {
            for (int j = 0; j < VERTEX_COUNT; j++) {
            	// We use world-space coordinates for the height and the normal
            	// so that there are no "seams" between adjacent tiles
            	float worldX = this.x + ((float) j / (VERTEX_COUNT - 1)) * SIZE;
                float worldZ = this.z + ((float) i / (VERTEX_COUNT - 1)) * SIZE;
                
                vertices[vertexPointer * 3] = (float) j / ((float) VERTEX_COUNT - 1) * SIZE;
                vertices[vertexPointer * 3 + 1] = heightProvider.getHeight(worldX, worldZ);
                vertices[vertexPointer * 3 + 2] = (float) i / ((float) VERTEX_COUNT - 1) * SIZE;
                
                textureCoords[vertexPointer * 2] = (float) j / ((float) VERTEX_COUNT - 1) * TILING;
                textureCoords[vertexPointer * 2 + 1] = (float) i / ((float) VERTEX_COUNT - 1) * TILING;
                
                Vector3f normal = calculateNormal(worldX, worldZ, heightProvider);
                normals[vertexPointer * 3] = normal.x;
                normals[vertexPointer * 3 + 1] = normal.y;
                normals[vertexPointer * 3 + 2] = normal.z;
                vertexPointer++;
            }
        }

        // Construction of two triangles per grid square
        int pointer = 0;
        for (int gz = 0; gz < VERTEX_COUNT - 1; gz++) {
            for (int gx = 0; gx < VERTEX_COUNT - 1; gx++) {
                int topLeft = (gz * VERTEX_COUNT) + gx;
                int topRight = topLeft + 1;
                int bottomLeft = ((gz + 1) * VERTEX_COUNT) + gx;
                int bottomRight = bottomLeft + 1;
                indices[pointer++] = topLeft;
                indices[pointer++] = bottomLeft;
                indices[pointer++] = topRight;
                indices[pointer++] = topRight;
                indices[pointer++] = bottomLeft;
                indices[pointer++] = bottomRight;
            }
        }
    }

    
  //Estimates the normal at a point (worldX, worldZ) using central differences to the left/right and above/below, obtained from the `HeightProvider`.
    private Vector3f calculateNormal(float worldX, float worldZ, HeightProvider provider) {
        float gap = 1.0f; // Μικρή απόσταση για τον υπολογισμό της κλίσης
        float hL = provider.getHeight(worldX - gap, worldZ);
        float hR = provider.getHeight(worldX + gap, worldZ);
        float hD = provider.getHeight(worldX, worldZ - gap);
        float hU = provider.getHeight(worldX, worldZ + gap);

        Vector3f normal = new Vector3f(hL - hR, 2.0f, hD - hU);
        normal.normalise();
        return normal;
    }
    
    public float[] getVertices() {
    	return vertices; 
    	}
    
    public float[] getTextureCoords() { 
    	return textureCoords; 
    	}
    
    public float[] getNormals() { 
    	return normals; 
    	}
    
    public int[] getIndices() { 
    	return indices; 
    	}
    
    public float getX() { 
    	return x; 
    	}
    
    public float getZ() { 
    	return z; 
    	}
}
