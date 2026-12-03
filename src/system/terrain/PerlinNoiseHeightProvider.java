package system.terrain;

import terrainControlPanel.ControlPanel;

//Implementation of `HeightProvider` that generates terrain height using multi-octave smoothed noise,
//supporting dynamic adjustments via the Swing UI.
public class PerlinNoiseHeightProvider implements HeightProvider {


    private final ControlPanel.Settings settings;
    
    //Values ​​if no settings object is provided
    private float amplitude = 40f; 
    private float roughness = 0.5f; 
    private int octaves = 3; 
    private float scale = 10.0f; 

    private int seed;

    //Constructor with support for dynamic settings from Swing
    public PerlinNoiseHeightProvider(ControlPanel.Settings settings) {
        this.settings = settings;
    }

    //Constructor for compatibility, in case it's called elsewhere without sliders
    public PerlinNoiseHeightProvider(int seed) {
        this.seed = seed;
        this.settings = null;
    }

    
    //Calculates the terrain height at world coordinates `(worldX, worldZ)` by summing successive
    //octaves with increasing frequency and decreasing amplitude.
    @Override
    public float getHeight(float worldX, float worldZ) {
    	// If settings exist, we retrieve the current values ​​dynamically
        float currentScale = (settings != null && settings.scale > 0.001f) ? settings.scale : scale;
        float currentRoughness = (settings != null) ? settings.roughness : roughness;
        float currentAmplitude = (settings != null) ? settings.heightMultiplier : amplitude;

        float total = 0;
        float d = (float) Math.pow(2, octaves - 1);
        float freq = 1.0f / d; 
        float amp = currentAmplitude;
        
        for (int i = 0; i < octaves; i++) {
            total += getInterpolatedNoise(worldX * freq / currentScale, worldZ * freq / currentScale) * amp;
            freq *= 2.0f; 
            amp *= currentRoughness;
        }
        return total;
    }

    //Smoothly interpolates the smoothed noise values ​​at the 4 corners of the cell `(intX, intZ)`.
    private float getInterpolatedNoise(float x, float z) {
        int intX = (int) Math.floor(x);
        int intZ = (int) Math.floor(z);
        float fracX = x - intX;
        float fracZ = z - intZ;

        float v1 = getSmoothNoise(intX, intZ); 
        float v2 = getSmoothNoise(intX + 1, intZ);
        float v3 = getSmoothNoise(intX, intZ + 1);
        float v4 = getSmoothNoise(intX + 1, intZ + 1);

        float i1 = interpolate(v1, v2, fracX);
        float i2 = interpolate(v3, v4, fracX);
        return interpolate(i1, i2, fracZ);
    }

    //Generates a noise value in the range `[-1.0f, 1.0f]` for integer coordinates `(x, z)` and the active `seed`.
    private float getNoise(int x, int z) {
    	int currentSeed = (settings != null) ? settings.seed : this.seed;
    	int n = x * 49632 + z * 325176 + currentSeed;
        n = (n << 13) ^ n;
        return (1.0f - ((n * (n * n * 15731 + 789221) + 1376312589) & 0x7fffffff) / 1073741824.0f);
    }


    //Applies a smooth transition curve before linear interpolation to avoid abrupt slopes.
    private float interpolate(float a, float b, float blend) {
    	float f = blend * blend * (3f - 2f * blend); 
        return a + f * (b - a);
    }

    //Smooths out the "raw" grid noise around `(x, z)`
    private float getSmoothNoise(int x, int z) {
        float corners = (getNoise(x-1, z-1) + getNoise(x+1, z-1) + getNoise(x-1, z+1) + getNoise(x+1, z+1)) / 16f;
        float sides = (getNoise(x-1, z) + getNoise(x+1, z) + getNoise(x, z-1) + getNoise(x, z+1)) / 8f;
        float center = getNoise(x, z) / 4f;
        return corners + sides + center;
    }

}
