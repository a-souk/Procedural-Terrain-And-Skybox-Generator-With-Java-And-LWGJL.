package system.skybox;

import java.util.List;

import org.camera.Camera;
import org.maths.Maths;
import org.maths.Matrix4f;
import org.maths.Vector3f;

import program.shader.ShaderProgram;

/**
* A subclass of ShaderProgram for the skybox procedural shader. 
* It handles the retrieval of uniform locations and the transmission
* of sky colors, clouds, time, and view/projection matrices to the GPU. 
*/
public class SkyboxShaderProcedural extends  ShaderProgram{
	
	private int location_projectionMatrix;
    private int location_viewMatrix;
    private int location_topColorLocation;
    private int location_horizonColorLocation;
    private int location_bottomColorLocation;
    private int location_cloudColor;
    private int location_cloudCoverage;
    private int location_cloudSpeed;
    private int location_time;
    private int location_colorsCount;
    private int location_horizonOffset;
    private int location_skyCurve;
    private int location_bias;
    private int[] location_skyColors;
    
	public SkyboxShaderProcedural(String vertexFile, String fragmentFile) {
		super(vertexFile, fragmentFile);
	}
    
	@Override
	protected void bindAttributes() {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected void getAllUniformLocations() {
		location_projectionMatrix = super.getUniformLocation("projectionMatrix");
        location_viewMatrix = super.getUniformLocation("viewMatrix");
        location_topColorLocation = super.getUniformLocation("topColor");
        location_horizonColorLocation = super.getUniformLocation("horizonColor");
        location_bottomColorLocation = super.getUniformLocation("bottomColor");
        location_cloudColor = super.getUniformLocation("cloudColor");
        location_cloudCoverage = super.getUniformLocation("cloudCoverage");
        location_cloudSpeed = super.getUniformLocation("cloudSpeed");
        location_time = super.getUniformLocation("time");
        location_colorsCount = super.getUniformLocation("colorsCount");
        location_horizonOffset = super.getUniformLocation("horizonOffset");
        location_skyCurve = super.getUniformLocation("skyCurve");
        location_bias = super.getUniformLocation("bias");
        location_skyColors = new int[8];
        for(int i=0; i<8; i++) {
            location_skyColors[i] = super.getUniformLocation("skyColors[" + i + "]");
        }
	}

	public void loadTopColorLocation(Vector3f topColor) {
        super.setUniform3f(location_topColorLocation, topColor.x, topColor.y, topColor.z);
    }
	
	public void loadHorizontalColorLocation(Vector3f horizontalColor) {
        super.setUniform3f(location_horizonColorLocation, horizontalColor.x, horizontalColor.y, horizontalColor.z);
    }
	
	public void loadBottomColorLocation(Vector3f bottomColor) {
        super.setUniform3f(location_bottomColorLocation, bottomColor.x, bottomColor.y, bottomColor.z);
    }
	
	public void loadProjectionMatrix(Matrix4f matrix) {
        super.setUniformMatrix4f(location_projectionMatrix, matrix);
    }
	
	public void loadCloudColor(Vector3f color) {
        super.setUniform3f(location_cloudColor, color.x, color.y, color.z);
    }

    public void loadCloudCoverage(float coverage) {
        super.setUniform1f(location_cloudCoverage, coverage);
    }
    
    public void loadCloudSpeed(float speed) {
        super.setUniform1f(location_cloudSpeed, speed);
    }
    
    public void loadTime(float time) {
        super.setUniform1f(location_time, time);
    }

    public void loadHorizontalOffset(float horizonOffset) {
        super.setUniform1f(location_horizonOffset, horizonOffset);
    }
    
    public void loadSkyCurve(float skyCurve) {
        super.setUniform1f(location_skyCurve, skyCurve);
    }
    
    public void loadSkyBias(float bias) {
        super.setUniform1f(location_bias, bias);
    }
    

    public void loadSkyColors(SkyColors colors) {
        List<Vector3f> list = colors.getSkyColors();
        int count = list.size();
        // We send the number of colors
        super.setUniform1i(location_colorsCount, count);
        // We send each color separately to the shader's array
        for (int i = 0; i < count; i++) {
        	Vector3f color = list.get(i);
            super.setUniform3f(location_skyColors[i], color.x, color.y, color.z);
        }
    }
    
    /**
    * Calculates the camera view matrix and zeroes the translation
    * so that the skybox always remains "centered" around the observer.
    */
    public void loadViewMatrix(Camera camera) {
        Matrix4f matrix = Maths.createViewMatrix(camera);
        // We zero out the last column of the displacement (x, y, z) so that the cube "follows" the camera everywhere.
        matrix.m[12] = 0;
        matrix.m[13] = 0;
        matrix.m[14] = 0;
        super.setUniformMatrix4f(location_viewMatrix, matrix);
    }
}
