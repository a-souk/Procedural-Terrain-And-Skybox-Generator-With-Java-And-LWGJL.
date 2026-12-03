package system.terrain;

import org.models.RawModel;
import org.textures.Texture;

import main.Load;

//This class represents an individual terrain tile within the world grid. It links its position,
//height/path textures, and height provider to the generated `RawModel` rendered by the `TerrainRenderer`.
public class Terrain {
	private float x;
    private float z; 
    private RawModel model;
    
    private Texture textureLow;
	private Texture textureMid;
    private Texture textureHigh;
    private Texture texturePath;
    private HeightProvider provider;
    private PathHeightProvider pathProvider;
    private TerrainGenerate terrainGenerator;

    
    //Basic constructor for a simple terrain with a single texture and a given `HeightProvider`.
    public Terrain(int gridX, int gridZ, Load loader, Texture textureLow, HeightProvider provider) {
        this.textureLow = textureLow;
        this.provider = provider;
        this.x = gridX * TerrainGenerate.SIZE;
        this.z = gridZ * TerrainGenerate.SIZE;
        generateModel(loader);
    }

    //Full constructor with support for four textures, a base `HeightProvider`, and a `PathHeightProvider` for path tracing.
    public Terrain(int gridX, int gridZ, Load loader, Texture textureLow, Texture textureMid, Texture textureHigh, Texture texturePath, HeightProvider provider, PathHeightProvider pathProvider) {
        this.textureLow = textureLow;
        this.textureMid = textureMid;
        this.textureHigh = textureHigh;
        this.texturePath = texturePath;
        this.provider = provider;
        this.pathProvider = pathProvider;
        this.x = gridX * TerrainGenerate.SIZE;
        this.z = gridZ * TerrainGenerate.SIZE;
        generateModel(loader);
    }
     

    //Constructor with a default `PerlinNoiseHeightProvider` and `PathHeightProvider`.
    public Terrain(int gridX, int gridZ, Load loader, Texture textureLow, Texture textureMid, Texture textureHigh, Texture texturePath) {
        this(gridX, gridZ,loader,textureLow, textureMid, textureHigh, texturePath, new PerlinNoiseHeightProvider(100), new PathHeightProvider(new PerlinNoiseHeightProvider(100),40f,50f,30f));
    } 
    
    
    //Recreates the terrain mesh
    public void updateTerrain(Load loader) {
        generateModel(loader);
    }

    
    
    private void generateModel(Load loader) {
    	if (this.model != null) {
        }
    	HeightProvider activeProvider = (this.pathProvider != null) ? this.pathProvider : this.provider;
        this.terrainGenerator = new TerrainGenerate((int)(x / TerrainGenerate.SIZE), (int)(z / TerrainGenerate.SIZE), activeProvider);
        this.model = loader.loadTerrainData(terrainGenerator.getVertices(), terrainGenerator.getTextureCoords(), terrainGenerator.getNormals(), terrainGenerator.getIndices());
    }
    
    
    public RawModel getModel() { 
    	return model; 
    	}
    
    public Texture getTextureMid() { 
    	return textureMid; 
    	}
    
    public Texture getTextureLow() { 
    	return textureLow; 
    	}
    
    public Texture getTextureHigh() { 
    	return textureHigh; 
    	}
    
    public Texture getTexturePath() {
		return texturePath;
	}
    
    public float getX() { 
    	return x; 
    	}
    
    public float getZ() { 
    	return z; 
    	}

	public HeightProvider getProvider() {
		return provider;
	}
    
	public void setTexturePath(Texture texturePath) {
	    this.texturePath = texturePath;
	}
	 public void setTextureLow(Texture textureLow) {
		this.textureLow = textureLow;
	}

	public void setTextureMid(Texture textureMid) {
		this.textureMid = textureMid;
	}

	public void setTextureHigh(Texture textureHigh) {
		this.textureHigh = textureHigh;
	}

	public TerrainGenerate getTerrainGenerator() {
		return terrainGenerator;
	}

}
