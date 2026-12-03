package system.skybox;

import org.camera.Camera;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.maths.Maths;
import org.maths.Matrix4f;
import org.maths.Vector3f;
import org.models.RawModel;

import main.Load;

/**
* Class responsible for rendering the procedural skybox, smoothly transitioning
* colors throughout the day, sunset, and night cycles, as well as loading
* parameters and cloud data into the SkyboxShaderProcedural. 
*/
public class SkyboxProceduralRenderer {
    private RawModel cube;
    private SkyboxShaderProcedural shader;
    private Matrix4f projectionMatrix;
    
    // Sky and cloud configuration parameters
    private final float HORIZON_OFFSET = -0.1f;
    private final float DISTANCE_BETWEEN_SKY_COLORS = 0.25f; // Calculates the distance between the colors on the skybox
    private final float RITHMISTIS_KAMPILOTITAS = 0.25f; // It gives a sense of curvature to the clouds, so they don't look flat overhead.

    Skybox skybox;


    // Solid color for the lower part (darkness below the horizon)
    private final Vector3f bottomColor = new Vector3f(0.05f, 0.05f, 0.05f);
    
    // Cloud color
    private final Vector3f clouds = new Vector3f(0.95f, 0.98f, 1.0f); // White, almost blue-white clouds

    // Pallet timing and transition state
    private float totalTime = 0.0f; 
    private float blendFactor = 0.0f; // 0 = Day, 1 = Sunset

    public SkyboxProceduralRenderer(Load loader, SkyboxShaderProcedural shader, Skybox skybox) {
    	this.skybox = skybox;
        this.shader = shader;
        projectionMatrix = Maths.createProjectionMatrix(800, 600); 
        this.cube = loader.loadSkyboxData(SkyboxData.VERTICES);
        
        shader.start();
        shader.loadProjectionMatrix(projectionMatrix);
        shader.stop(); 
    }
    
    /**
    * Updates the time and color transition, renders the skybox cube,
    * and loads all necessary uniforms into the shader. 
    */
    public void render(Camera camera, float deltaTime) {
    	// Update time and blend factor
        totalTime += deltaTime;
        blendFactor += skybox.getDayNightSpeed() * deltaTime;
        
        // Circular wrap-around within the range [0.0f .. 3.0f), so that after night (2.0..3.0) it returns to day (0.0)
        if (blendFactor >= 3.0f) {
            blendFactor %= 3.0f;
        } else if (blendFactor < 0.0f) {
            blendFactor = (blendFactor % 3.0f + 3.0f) % 3.0f;
        }

        Vector3f currentTop = interpolateCycle(skybox.getDayColours().getSkyColors().get(0), skybox.getEveniningColours().getSkyColors().get(0), skybox.getNightColours().getSkyColors().get(0), blendFactor);
        Vector3f currentMid = interpolateCycle(skybox.getDayColours().getSkyColors().get(1), skybox.getEveniningColours().getSkyColors().get(1), skybox.getNightColours().getSkyColors().get(1), blendFactor);
        Vector3f currentBot = interpolateCycle(skybox.getDayColours().getSkyColors().get(2), skybox.getEveniningColours().getSkyColors().get(1), skybox.getNightColours().getSkyColors().get(2), blendFactor);
        
        // Preparing the colors for the shader
        SkyColors currentSky = new SkyColors(currentBot, currentMid, currentTop);

        GL30.glBindVertexArray(cube.getVaoID());
        GL20.glEnableVertexAttribArray(0);
        GL11.glDepthFunc(GL11.GL_LEQUAL); 
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, cube.getVertexCount());
        GL11.glDepthFunc(GL11.GL_LESS); 
        
        shader.loadViewMatrix(camera);
        
        // Rendering of the Skybox cube
        shader.loadSkyColors(currentSky);
        shader.loadHorizontalOffset(HORIZON_OFFSET); // Κατεβάζουμε λίγο τον ορίζοντα
        shader.loadSkyCurve(DISTANCE_BETWEEN_SKY_COLORS);
        shader.loadBottomColorLocation(bottomColor);
        
        shader.loadCloudColor(clouds);
        shader.loadSkyBias(RITHMISTIS_KAMPILOTITAS);
        shader.loadCloudCoverage(skybox.getCloudCoverange());
        shader.loadCloudSpeed(skybox.getCloudSpeed());
        shader.loadTime(totalTime); 
        

        GL20.glDisableVertexAttribArray(0);
        GL30.glBindVertexArray(0);
    }
    
  //Smoothly calculates the color within a closed cycle consisting of 3 stages
    private Vector3f interpolateCycle(Vector3f dayColor, Vector3f sunsetColor, Vector3f nightColor, float cyclePos) {
        if (cyclePos < 1.0f) {
        	// Day -> Afternoon
            return interpolateTwoColors(dayColor, sunsetColor, cyclePos);
        } else if (cyclePos < 2.0f) {
        	// Afternoon -> Night
            return interpolateTwoColors(sunsetColor, nightColor, cyclePos - 1.0f);
        } else {
        	// Night -> Day
            return interpolateTwoColors(nightColor, dayColor, cyclePos - 2.0f);
        }
    }

    //Method for linear interpolation between two colors for a fraction.
    private Vector3f interpolateTwoColors(Vector3f colorA, Vector3f colorB, float fraction) {
        float r = colorA.x + fraction * (colorB.x - colorA.x);
        float g = colorA.y + fraction * (colorB.y - colorA.y);
        float b = colorA.z + fraction * (colorB.z - colorA.z);
        return new Vector3f(r, g, b);
    }
    
    
    public void resetTime() {
        this.blendFactor = 0;
    }
    
	public void start(SkyboxShaderProcedural skyboxShaderProcedural) {
	    skyboxShaderProcedural.start();
	}

    public void stop(SkyboxShaderProcedural skyboxShaderProcedural) {
	    skyboxShaderProcedural.stop();
	}

}
