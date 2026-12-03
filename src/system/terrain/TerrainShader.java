package system.terrain;

import org.camera.Camera;
import org.lights.Light;
import org.maths.Maths;
import org.maths.Matrix4f;

import program.shader.ShaderProgram;

//A subclass of `ShaderProgram` that manages attributes and uniforms for terrain rendering
//(textures based on elevation, paths, lighting, and space matrices).
public class TerrainShader extends ShaderProgram {


    private int location_transformationMatrix;
    private int location_projectionMatrix;
    private int location_viewMatrix;
    private int location_textureLow;
    private int location_textureMid;
    private int location_texturePath;
    private int location_textureHigh;
    private int location_lightPosition;
    private int location_lightColour;
    
    
    private int location_pathZCenter; 
    private int location_pathWidth;
    private int location_pathBlendWidth;
    private int location_pathCurveAmplitude;
    private int location_pathCurveFrequency;

    public TerrainShader(String vertexShader, String fragmentShader) {
        super(vertexShader, fragmentShader);
    }

    @Override
    protected void bindAttributes() {
        super.bindAttribute(0, "position");
        super.bindAttribute(1, "textureCoords");
        super.bindAttribute(2, "normal");
        
    }
    
    @Override
    protected void getAllUniformLocations() {
        this.location_textureLow = super.getUniformLocation("textureLow");
        this.location_textureMid = super.getUniformLocation("textureMid");
        this.location_textureHigh = super.getUniformLocation("textureHigh");
        this.location_texturePath = super.getUniformLocation("texturePath");
        this.location_transformationMatrix = super.getUniformLocation("transformationMatrix");
        this.location_projectionMatrix = super.getUniformLocation("projectionMatrix");
        this.location_viewMatrix = super.getUniformLocation("viewMatrix");
        this.location_lightPosition = super.getUniformLocation("lightPosition");
        this.location_lightColour = super.getUniformLocation("lightColour");
        
        this.location_pathZCenter = super.getUniformLocation("pathZCenter");
        this.location_pathWidth = super.getUniformLocation("pathWidth");
        this.location_pathBlendWidth = super.getUniformLocation("pathBlendWidth");
        this.location_pathCurveAmplitude = super.getUniformLocation("pathCurveAmplitude");
        this.location_pathCurveFrequency = super.getUniformLocation("pathCurveFrequency");
    }
    
    
    //Maps each texture sampler to the corresponding OpenGL texture unit
    public void connectTextureUnits() {
        super.setUniform1i(location_textureLow, 0);
        super.setUniform1i(location_textureMid, 1);
        super.setUniform1i(location_textureHigh, 2);
        super.setUniform1i(location_texturePath, 3);
    }

    //Sends the path's position, width, smooth blending, and curve parameters to the shader.
    public void loadPathSettings(float zCenter, float width, float blendWidth, float curveAmplitude, float curveFrequency) {
        super.setUniform1f(location_pathZCenter, zCenter);
        super.setUniform1f(location_pathWidth, width);
        super.setUniform1f(location_pathBlendWidth, blendWidth);
        super.setUniform1f(location_pathCurveAmplitude, curveAmplitude);
        super.setUniform1f(location_pathCurveFrequency, curveFrequency);
    }
    
    public void loadTransformationMatrix(Matrix4f matrix) {
        super.setUniformMatrix4f(location_transformationMatrix, matrix);
    }

    public void loadProjectionMatrix(Matrix4f projection) {
        super.setUniformMatrix4f(location_projectionMatrix, projection);
    }

    public void loadViewMatrix(Camera camera) {
        Matrix4f viewMatrix = Maths.createViewMatrix(camera);
        super.setUniformMatrix4f(location_viewMatrix, viewMatrix);
    }

    //Sends the position and color of the light source to the shader.
    public void loadLight(Light light) {
        super.setUniform3f(location_lightPosition,light.getPosition().x, light.getPosition().y, light.getPosition().z);
        super.setUniform3f(location_lightColour, light.getColour().x, light.getColour().y, light.getColour().z);
    }

}
