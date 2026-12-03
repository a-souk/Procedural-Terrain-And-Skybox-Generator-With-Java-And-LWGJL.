package org.camera;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.maths.Vector3f;

/**
* Camera class for 3D navigation using GLFW in Java/LWJGL. 
* Supports horizontal movement relative to yaw, rotation via
* left-click and drag, vertical movement using the mouse wheel,
* and resetting to the initial state. 
*/

public class Camera {
	
	
	private static final float MIN_HEIGHT = 10.0f;
	private static final float MAX_HEIGHT = 500.0f;
	private static final float INIT_X = 50f;
	private static final float INIT_Y = 30f;
	private static final float INIT_Z = 20f;
	private static final float INIT_PITCH = 0f;
	private static final float INIT_YAW = -95f;
	private static final float INIT_ROLL = 0f;


	//Reusable single-position array for reading the horizontal position of the cursor.
	private final double[] xpos = new double[1];

	//Επαναχρησιμοποιούμενος πίνακας μιας θέσης για την ανάγνωση της κατακόρυφης θέσης του κέρσορα.
	private final double[] ypos = new double[1];


	//Reusable single-position array for reading the vertical position of the cursor.
	private double lastMouseX;


	//Previous recorded Y-coordinate of the mouse pointer during a drag operation.
	private double lastMouseY;

	
	 private float x = 50;
	 private float y = 30;
	 private float z = 20;
	 
	//Camera position in 3D space.
    private final Vector3f position = new Vector3f(x, y, z);


    //Vertical tilt angle (up-down) in degrees (rotation around the X-axis).
    private float pitch = INIT_PITCH;


    //Γωνία οριζόντιας περιστροφής αριστερά-δεξιά σε μοίρες (περιστροφή γύρω από τον άξονα {@code Y}).
    private float yaw = INIT_YAW;


    //Horizontal rotation angle (left-right) in degrees (rotation around the Y-axis).
    private float roll = INIT_ROLL;

    //Linear motion speed of the camera per frame.
    private float moveSpeed = 3.0f;


    //Mouse sensitivity during rotation via drag.
    private float mouseSensitivity = 0.2f;


    //Indicates whether a drag operation using the left mouse button is in progress.
    private boolean dragging = false;


 	//Accumulated mouse wheel displacement pending application.
    private float scrollDelta = 0f;

     
    //Vertical movement speed via the mouse wheel.
    private float scrollSpeed = 3.0f;


    public Camera() {}

    /**
    * Updates the camera position and orientation on each frame
    * based on keyboard, mouse, scroll wheel, and backspace key.
    */
    public void move(long window) {
        updateMove(window);
        updateRotation(window);
        updateZoom();
        resetCameraPosition(window);
    }


    //Calculates movement on the XZ plane based on the yaw angle and the movement keys.
    private void updateMove(long window) {
        float yawRad = (float) Math.toRadians(yaw);
        float forwardX = (float) Math.sin(yawRad);
        float forwardZ = -(float) Math.cos(yawRad);

        float rightX = (float) Math.cos(yawRad);
        float rightZ = (float) Math.sin(yawRad);


        if (isPressed(window, GLFW.GLFW_KEY_W)) {
            position.x += forwardX * moveSpeed;
            position.z += forwardZ * moveSpeed;
        }
        if (isPressed(window, GLFW.GLFW_KEY_S)) {
            position.x -= forwardX * moveSpeed;
            position.z -= forwardZ * moveSpeed;
        }
        if (isPressed(window, GLFW.GLFW_KEY_D)) {
            position.x += rightX * moveSpeed;
            position.z += rightZ * moveSpeed;
        }
        if (isPressed(window, GLFW.GLFW_KEY_A)) {
            position.x -= rightX * moveSpeed;
            position.z -= rightZ * moveSpeed;
        }
    }

 
    //Checks whether a specific GLFW key is pressed at the given moment.
    private boolean isPressed(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }


    //Updates the corners when dragging with the left-click.
    private void updateRotation(long window) {
        GLFW.glfwGetCursorPos(window, xpos, ypos);

        int leftMouseState = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT);

        if (leftMouseState == GLFW.GLFW_PRESS) {
            if (!dragging) {
            	// Left click just pressed: store the initial position of the pointer
            	lastMouseX = xpos[0];
                lastMouseY = ypos[0];
                dragging = true;
            } else {
            	// While dragging with the left mouse button held down: we calculate the movement delta
                double deltaX = xpos[0] - lastMouseX;
                double deltaY = ypos[0] - lastMouseY;
                lastMouseX = xpos[0];
                lastMouseY = ypos[0];

                yaw += (float) (deltaX * mouseSensitivity);
                pitch += (float) (deltaY * mouseSensitivity);

                // Limits on pitch to prevent the camera from flipping over
                if (pitch > 90f) pitch = 90f;
                if (pitch < -90f) pitch = -90f;
            }
        } else {
        	// When you release the left click, the drag stops
            dragging = false;
        }
    }

    /**
    * Registers the mouse wheel callback for the GLFW window. 
    * Must be called once before the render loop. 
    */
    public void initScroll(long window) {
        GLFW.glfwSetScrollCallback(window, new GLFWScrollCallback() {
            @Override
            public void invoke(long w, double xoffset, double yoffset) {
                scrollDelta += (float) yoffset;
            }
        });
    }


    private void updateZoom() {
        if (scrollDelta != 0f) {
            position.y -= scrollDelta * scrollSpeed;
            scrollDelta = 0f;
            clampHeight();
        }
    }


    private void clampHeight() {
        if (position.y < MIN_HEIGHT) {
            position.y = MIN_HEIGHT;
        }
        if (position.y > MAX_HEIGHT) {
            position.y = MAX_HEIGHT;
        }
    }

    /**
    * Resets the camera's position, angles, and input state to their initial values
    * when the R key is pressed.
    */
    public void resetCameraPosition(long window) {
        if (isPressed(window, GLFW.GLFW_KEY_R)) {
            position.x = INIT_X;
            position.y = INIT_Y;
            position.z = INIT_Z;
            pitch = INIT_PITCH;
            yaw = INIT_YAW;
            roll = INIT_ROLL;
            scrollDelta = 0f;
            dragging = false;
        }
    }


    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(float x, float y, float z) {
        this.position.x = x;
        this.position.y = y;
        this.position.z = z;
    }

    public float getPitch() {
        return pitch;
    }


    public float getYaw() {
        return yaw;
    }


    public float getRoll() {
        return roll;
    }

	public void setPitch(float pitch) {
		this.pitch = pitch;
	}

	public void setYaw(float yaw) {
		this.yaw = yaw;
	}
	

}
