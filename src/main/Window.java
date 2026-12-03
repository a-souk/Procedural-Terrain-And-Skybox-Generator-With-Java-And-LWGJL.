package main;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

/**
* This class manages the application window via GLFW and initializes the OpenGL context
* via LWJGL, while also calculating the deltaTime per frame. 
*/
public class Window {

	private int width, height;
    private String title;
    private long glfwWindow;
    private double lastFrameTime;
    private float deltaTime;

    //Κατασκευαστής που αποθηκεύει τις αρχικές διαστάσεις και τον τίτλο του παραθύρου.
    public Window(int width, int height, String title) {
        this.width = width;
        this.height = height;
        this.title = title; 
    }

    //Constructor that stores the initial dimensions and the title of the window.
    public void init() {
    	lastFrameTime = GLFW.glfwGetTime();
        GLFWErrorCallback.createPrint(System.err).set();


        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Αδυναμία αρχικοποίησης της GLFW.");
        }

        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE); 
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_MAXIMIZED, GLFW.GLFW_FALSE);
        

        glfwWindow = GLFW.glfwCreateWindow(width, height, title, MemoryUtil.NULL, MemoryUtil.NULL);

        GLFW.glfwMakeContextCurrent(glfwWindow);
        
        GLFW.glfwSwapInterval(1);
        
        GL.createCapabilities(); 
        
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    
    /**
    * Calculates the deltaTime for the current frame, swaps the buffers,
    * and reads system events. 
    */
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
    
    public void clear() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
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
