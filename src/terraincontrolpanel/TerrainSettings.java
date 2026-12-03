package terrainControlPanel;

//Shared settings data structure between the Swing UI and the OpenGL render loop.
//The `volatile` fields ensure immediate visibility of changes across threads.
public class TerrainSettings {

	public volatile float tiling = 0.5f;
	// Noise generation parameters
	public volatile float roughness = 0.5f;
    public volatile float scale = 100.0f;
    public volatile float heightMultiplier = 20.0f;
    public volatile int seed = 100;

    // Flag for regenerating the terrain mesh when a parameter changes
    public volatile boolean changeParameter = true;

    // Path tracing and curve parameters
    public volatile float pathZCenter = 400.0f;
    public volatile float pathWidth = 50.0f;
    public volatile float pathBlendWidth = 60.0f;
    public volatile float pathCurveAmplitude = 100.0f;
    public volatile float pathCurveFrequency = 0.005f;

    // Paths and flags for changing terrain and path textures
    public volatile String pathTextureResource = "/resources/stone.png";
    public volatile boolean pathTexture = false;

    public volatile String lowTextureResource = "/resources/grass.png";
    public volatile String midTextureResource = "/resources/dirt.png";
    public volatile String highTextureResource = "/resources/stone.png";
    public volatile boolean lowTerrainTextures = false;
    public volatile boolean midTerrainTextures = false;
    public volatile boolean highTerrainTextures = false;

    // Status of request to export to a Wavefront OBJ file
    public volatile boolean exportRequested = false;
    public volatile String exportFilePath = "terrain_export.obj";
}
