package system.terrain;
import java.util.List;

import org.textures.Texture;

import main.Load;
import terrainControlPanel.ControlPanel;


/**
* Manages the live update of terrain parameters and textures
* when settings are changed via the control panel. 
*/
public class TerrainUpdates {

    private final List<Terrain> terrains;
    private final ControlPanel.Settings terrainSettings;
    private final Load loader;

    private Texture pathTexture;
    private Texture lowTexture;
    private Texture midTexture;
    private Texture highTexture;

    // Terrain settings
    private int lastSeed;
    private float lastScale;
    private float lastRoughness;
    private float lastHeight;

    // Path settings
    private float lastPathCenter;
    private float lastPathWidth;
    private float lastBlendWidth;

    // Path curve settings
    private float lastCurveAmplitude;
    private float lastCurveFrequency;

    public TerrainUpdates(List<Terrain> terrains, ControlPanel.Settings terrainSettings, Load loader, Texture pathTexture, 
    		Texture lowTexture, Texture midTexture, Texture highTexture
    ) {
        this.terrains = terrains;
        this.terrainSettings = terrainSettings;
        this.loader = loader;
        this.pathTexture = pathTexture;
        this.lowTexture = lowTexture;
        this.midTexture = midTexture;
        this.highTexture = highTexture;
        syncLastSettings();
    }
    
    // Synchronizes previous values ​​with current settings
    private void syncLastSettings() {
        this.lastSeed = terrainSettings.seed;
        this.lastScale = terrainSettings.scale;
        this.lastRoughness = terrainSettings.roughness;
        this.lastHeight = terrainSettings.heightMultiplier;
        this.lastPathCenter = terrainSettings.pathZCenter;
        this.lastPathWidth = terrainSettings.pathWidth;
        this.lastBlendWidth = terrainSettings.pathBlendWidth;
        this.lastCurveAmplitude = terrainSettings.pathCurveAmplitude;
        this.lastCurveFrequency = terrainSettings.pathCurveFrequency;
    }

    /**
    * Checks whether a texture change has been requested for a specific terrain level/path
    * and applies the new texture to all terrains. 
    */
    public void updateTextures() {
        if (terrainSettings.pathTexture && terrainSettings.pathTextureResource != null) {
            pathTexture = new Texture(terrainSettings.pathTextureResource);
            for (Terrain t : terrains) {
                t.setTexturePath(pathTexture);
            }
            terrainSettings.pathTexture = false;
        }

        if (terrainSettings.lowTerrainTextures && terrainSettings.lowTextureResource != null) {
            lowTexture = new Texture(terrainSettings.lowTextureResource);
            for (Terrain t : terrains) {
                t.setTextureLow(lowTexture);
            }
            terrainSettings.lowTerrainTextures = false;
        }

        if (terrainSettings.midTerrainTextures && terrainSettings.midTextureResource != null) {
            midTexture = new Texture(terrainSettings.midTextureResource);
            for (Terrain t : terrains) {
                t.setTextureMid(midTexture);
            }
            terrainSettings.midTerrainTextures = false;
        }

        if (terrainSettings.highTerrainTextures && terrainSettings.highTextureResource != null) {
            highTexture = new Texture(terrainSettings.highTextureResource);
            for (Terrain t : terrains) {
                t.setTextureHigh(highTexture);
            }
            terrainSettings.highTerrainTextures = false;
        }
    }
    
    /**
    * Checks whether any parameter of the terrain or the path has changed and,
    * if so, updates the mesh and synchronizes the values. 
    */
    public void updateAttributes() {
        int currentSeed = terrainSettings.seed;
        float currentScale = terrainSettings.scale;
        float currentRoughness = terrainSettings.roughness;
        float currentHeight = terrainSettings.heightMultiplier;

        float currentPathCenter = terrainSettings.pathZCenter;
        float currentPathWidth = terrainSettings.pathWidth;
        float currentBlendWidth = terrainSettings.pathBlendWidth;

        float currentCurveAmplitude = terrainSettings.pathCurveAmplitude;
        float currentCurveFrequency = terrainSettings.pathCurveFrequency;

        if (currentScale != lastScale || currentRoughness != lastRoughness || currentHeight != lastHeight
                || currentSeed != lastSeed || currentPathCenter != lastPathCenter || currentPathWidth != lastPathWidth
                || currentBlendWidth != lastBlendWidth || currentCurveAmplitude != lastCurveAmplitude
                || currentCurveFrequency != lastCurveFrequency) {
            for (Terrain terrain : terrains) {
                terrain.updateTerrain(loader);
            }
            syncLastSettings();
        }
    }
}