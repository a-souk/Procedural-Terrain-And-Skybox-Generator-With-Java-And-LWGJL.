package main;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;

import inputs.KeyboardInput;
import inputs.MouseInput;
public class Window {

	private int width, height;
    private String title;
    private long glfwWindow;
    private KeyboardInput input;
    private MouseInput mouseInput;
    private double lastFrameTime;
    private float deltaTime;

    public Window(int width, int height, String title) {
        this.width = width;
        this.height = height;
        this.title = title;
        this.input = new KeyboardInput(); 
        this.mouseInput = new MouseInput();
    }

    public void init() {
    	lastFrameTime = GLFW.glfwGetTime();
        GLFWErrorCallback.createPrint(System.err).set();


        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Αδυναμία αρχικοποίησης της GLFW.");
        }

        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE); 
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);
        GLFW.glfwWindowHint(GLFW.GLFW_MAXIMIZED, GLFW.GLFW_FALSE);
        

        glfwWindow = GLFW.glfwCreateWindow(width, height, title, MemoryUtil.NULL, MemoryUtil.NULL);

        GLFW.glfwSetKeyCallback(glfwWindow, input::keyCallback);
        
        GLFW.glfwSetCursorPosCallback(glfwWindow, mouseInput::cursorPosCallback);
        GLFW.glfwSetMouseButtonCallback(glfwWindow, mouseInput::mouseButtonCallback);
        GLFW.glfwSetScrollCallback(glfwWindow, mouseInput::mouseScrollCallback);

        GLFW.glfwMakeContextCurrent(glfwWindow);
        
        GLFW.glfwSwapInterval(1);
        
        GL.createCapabilities(); 
    }

    public void update() {
        double currentFrameTime = GLFW.glfwGetTime();
        deltaTime = (float) (currentFrameTime - lastFrameTime);
        lastFrameTime = currentFrameTime;
        GLFW.glfwSwapBuffers(glfwWindow);
        GLFW.glfwPollEvents();
    }
    
    public float getDeltaTime() {
        return deltaTime;
    }
    
    public KeyboardInput getInput() {
        return this.input;
    }
    
    public MouseInput getMouseInput() { 
    	return mouseInput; 
    	}
    
    public boolean isClosed() {
        return GLFW.glfwWindowShouldClose(glfwWindow);
    }
    
    public void cleanup() {
        GLFW.glfwDestroyWindow(glfwWindow);
    }
    
    public long getWindowID() {
        return glfwWindow;
    }

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
    
    
    
}
