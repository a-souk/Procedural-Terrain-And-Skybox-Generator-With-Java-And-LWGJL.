package program.shader;
import static org.lwjgl.opengl.GL20.*;

import java.nio.FloatBuffer;

import org.file.manager.TextLoader;
import org.lwjgl.BufferUtils;
import org.maths.Matrix4f;

//This is the base class that manages the lifecycle of an OpenGL shader program (vertex + fragment shader, compilation, linking,
//sending uniform variables, and releasing memory).
public abstract class ShaderProgram {

    private static FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);
	private final int shaderProgramId;
    private int vertexShaderId;
    private int fragmentShaderId;

    //Creates the shader program, compiles the vertex and fragment shaders,
    //binds the attributes, performs linking/validation, and retrieves the locations of the uniforms.
    public ShaderProgram(String vertexFile, String fragmentFile) {
    	//Creation, loading, and compilation of shaders
        shaderProgramId = glCreateProgram();
        vertexShaderId = createShader(vertexFile, GL_VERTEX_SHADER);
        fragmentShaderId = createShader(fragmentFile, GL_FRAGMENT_SHADER);
        //Binding of attributes (e.g., position, texCoord)
        bindAttributes();
        //Linking
        glLinkProgram(shaderProgramId);
        glValidateProgram(shaderProgramId);
        getAllUniformLocations();
    }

    //Requires subclasses to define which vertex attributes (e.g., in_position) are associated with which VAO indices.
    protected abstract void bindAttributes();

    //Forces subclasses to retrieve and store the locations of their shaders' uniform variables.
    protected abstract void getAllUniformLocations();
    
    //Helper method for subclasses: associates an attribute index with the variable name within the shader.
    protected void bindAttribute(int attribute, String variableName) {
        glBindAttribLocation(shaderProgramId, attribute, variableName);
    }

    //Reads the shader code from a file, compiles it,
    //checks for compilation errors, and attaches it to the shader program.
    protected int createShader(String shaderFile, int shaderType) {
    	try {
            String shaderSource = TextLoader.loadResource(shaderFile);
            int shaderId = glCreateShader(shaderType);
            glShaderSource(shaderId, shaderSource);
            glCompileShader(shaderId);

            if (glGetShaderi(shaderId, GL_COMPILE_STATUS) == 0) {
                System.err.println("Error compiling Shader [" + shaderFile + "]: " + glGetShaderInfoLog(shaderId));
            }
            
            glAttachShader(shaderProgramId, shaderId);
            return shaderId;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    //We get the memory location on the GPU where the variable is located
    public int getUniformLocation(String uniformName) {
        return glGetUniformLocation(shaderProgramId, uniformName);
    }

    public void setUniform1f(int location, float value) {
        glUniform1f(location, value);
    }

    public void setUniform1i(int location, int  value) {
        glUniform1i(location, value); 
    }
    
    public void setUniform3f(int location, float r, float g, float b) {
        glUniform3f(location, r, g, b);
    }
    
    public void setUniformMatrix4f(int location, Matrix4f matrix) {
        matrixBuffer.clear();
        for (int i = 0; i < 16; i++) {
            matrixBuffer.put(matrix.m[i]);
        }
        matrixBuffer.flip();
        glUniformMatrix4fv(location, false, matrixBuffer);
    }
    public void start() { 
    	glUseProgram(shaderProgramId);
    	
    	}
    public void stop() { 
    	glUseProgram(0); 
    	}
    
    //Safely detaches and deletes the shaders and the shader program
    //upon application termination, ensuring no resources remain on the GPU.
    public void cleanup() {
        stop();
        glDetachShader(shaderProgramId, vertexShaderId);
        glDetachShader(shaderProgramId, fragmentShaderId);
        glDeleteShader(vertexShaderId);
        glDeleteShader(fragmentShaderId);
        glDeleteProgram(shaderProgramId);   
   }
}
