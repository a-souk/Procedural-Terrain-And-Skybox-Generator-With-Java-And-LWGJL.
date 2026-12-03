package system.terrain;


import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.glBindTexture;
import static org.lwjgl.opengl.GL13.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13.GL_TEXTURE1;
import static org.lwjgl.opengl.GL13.GL_TEXTURE2;
import static org.lwjgl.opengl.GL13.GL_TEXTURE3;
import static org.lwjgl.opengl.GL13.glActiveTexture;

import java.util.List;

import org.camera.Camera;
import org.lights.Light;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.maths.Maths;
import org.maths.Matrix4f;
import org.maths.Vector3f;
import org.models.RawModel;

//This class is responsible for rendering the terrain, using multiple textures based on elevation
//(low/mid/high) as well as a path texture.
public class TerrainRenderer {
	private TerrainShader shader;

	private Matrix4f projectionMatrix;
	
    public TerrainRenderer(TerrainShader shader, int windowWidth, int windowHeight) {
    	projectionMatrix = Maths.createProjectionMatrix(windowWidth, windowHeight);
        this.shader = shader;
        shader.start();
        shader.loadProjectionMatrix(projectionMatrix);
        shader.connectTextureUnits();
        shader.stop();
    }

    public void render(List<Terrain> terrains, Camera camera, Light light) {
        render(terrains, camera, light, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
    }
    
    public void render(List<Terrain> terrains, Camera camera, Light light,
                       float pathZCenter, float pathWidth, float pathBlendWidth,
                       float pathCurveAmplitude, float pathCurveFrequency) {
        shader.loadViewMatrix(camera);
        shader.loadLight(light);
        shader.loadPathSettings(
            pathZCenter,
            pathWidth,
            pathBlendWidth,
            pathCurveAmplitude,
            pathCurveFrequency
        );

        for (Terrain terrain : terrains) {
            RawModel rawModel = terrain.getModel();
            GL30.glBindVertexArray(rawModel.getVaoID());
            bindTerrain();
            shader.loadTransformationMatrix(loadModelMatrix(terrain));
            bindTextures(terrain);
            GL11.glDrawElements(GL11.GL_TRIANGLES, terrain.getModel().getVertexCount(), GL11.GL_UNSIGNED_INT, 0);
        }
        unbindTerrain();
    }
    
    private Matrix4f loadModelMatrix(Terrain terrain) {
        Matrix4f transformationMatrix = Maths.createTransformationMatrix(new Vector3f(terrain.getX(), 0, terrain.getZ()), 0, 0, 0, 1);
        return transformationMatrix;

    }
    
    
    //Binds the terrain textures to texture slots GL_TEXTURE0..GL_TEXTURE3,
    //falling back to textureLow if any secondary texture is missing.
    private void bindTextures(Terrain terrain) {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, terrain.getTextureLow().getDiffuseTextureID());
        
        glActiveTexture(GL_TEXTURE1);
        int midTexId = (terrain.getTextureMid() != null)
            ? terrain.getTextureMid().getDiffuseTextureID()
            : terrain.getTextureLow().getDiffuseTextureID();
        glBindTexture(GL_TEXTURE_2D, midTexId);
        
        glActiveTexture(GL_TEXTURE2);
        int baseTexture = (terrain.getTextureHigh() != null)
                ? terrain.getTextureHigh().getDiffuseTextureID()
                : terrain.getTextureLow().getDiffuseTextureID();
        glBindTexture(GL_TEXTURE_2D, baseTexture);
        
        glActiveTexture(GL_TEXTURE3);
        int pathTexId = (terrain.getTexturePath() != null)
            ? terrain.getTexturePath().getDiffuseTextureID()
            : terrain.getTextureLow().getDiffuseTextureID();
        glBindTexture(GL_TEXTURE_2D, pathTexId);
    }
    private void bindTerrain() {
    	GL20.glEnableVertexAttribArray(0); // Positions
		GL20.glEnableVertexAttribArray(1); // textureCoords
		GL20.glEnableVertexAttribArray(2); // Ενεργοποιούμε τα Normals
    }
    
    private void unbindTerrain() {
        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL20.glDisableVertexAttribArray(2);
        GL30.glBindVertexArray(0);
    }
    
    public void start(TerrainShader shader) {
	    shader.start();
	}
    
    public void stop(TerrainShader shader) {
	    shader.stop();
	}
}
