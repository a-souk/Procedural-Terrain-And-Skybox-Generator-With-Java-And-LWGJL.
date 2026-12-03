package system.terrain;

import terrainControlPanel.ControlPanel;

//This class is responsible for carving a path along the X-axis,
//with a smooth transition (blend) toward the natural elevation of the surrounding terrain.
public class PathHeightProvider implements HeightProvider{
	private final HeightProvider baseProvider;
    private final ControlPanel.Settings settings;

    // Fallback values
    private float pathZCenter = 400f;
    private float pathWidth = 50f;
    private float blendWidth = 30f;
    
    // Fallback values ​​for curve if no settings exist
    private float curveAmplitude = 100f;
    private float curveFrequency = 0.005f;

    // Constructor that accepts the Control Panel settings
    public PathHeightProvider(HeightProvider baseProvider, ControlPanel.Settings settings) {
        this.baseProvider = baseProvider;
        this.settings = settings;
    }

    // Constructor for compatibility without sliders
    public PathHeightProvider(HeightProvider baseProvider, float pathZCenter, float pathWidth, float blendWidth) {
        this.baseProvider = baseProvider;
        this.settings = null;
        this.pathZCenter = pathZCenter;
        this.pathWidth = pathWidth;
        this.blendWidth = blendWidth;
    }

    
    //Returns the final height at `(worldX, worldZ)`:
    @Override
    public float getHeight(float worldX, float worldZ) {
        float rawHeight = baseProvider.getHeight(worldX, worldZ);

        // We read dynamically from the sliders, if they exist
        float baseCenter = (settings != null) ? settings.pathZCenter : pathZCenter;
        float currentWidth = (settings != null) ? settings.pathWidth : pathWidth;
        float currentBlend = (settings != null && settings.pathBlendWidth > 0.001f) ? settings.pathBlendWidth : blendWidth;

        float amplitude = (settings != null) ? settings.pathCurveAmplitude : curveAmplitude;
        float frequency = (settings != null) ? settings.pathCurveFrequency : curveFrequency;
        
        // The center of the path along the Z-axis now varies as a function of the X-axis, using a sine wave!
        float dynamicZCenter = baseCenter + (float) Math.sin(worldX * frequency) * amplitude;

        // The center of the path along the Z-axis now varies as a function of the X-axis, using a sine wave!
        float distanceToPath = Math.abs(worldZ - dynamicZCenter);
        
        if (distanceToPath < currentWidth) {
            return 0.0f;
        }

        // In the smooth transition zone, we perform smoothstep interpolation toward the natural ground.
        if (distanceToPath < currentWidth + currentBlend) {
            float distFromEdge = distanceToPath - currentWidth;
            float blendFactor = distFromEdge / currentBlend;
            float smoothBlend = blendFactor * blendFactor * (3f - 2f * blendFactor);
            return smoothBlend * rawHeight;
        }

        return rawHeight;
    }
}
