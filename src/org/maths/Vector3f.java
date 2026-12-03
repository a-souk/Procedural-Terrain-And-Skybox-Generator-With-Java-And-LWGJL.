package org.maths;

//Represents a 3D vector with coordinates x, y, z. 
public class Vector3f {
	
    public float x, y, z;

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    //Normalizes the vector (converts it to a unit vector of length 1), preserving its direction and avoiding
    //division by zero.
    public void normalise() {
    	// Length calculation
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        
        // Avoid division by zero
        if (length > 0) {
            x /= length;
            y /= length;
            z /= length;
        }
    }
    
    //Creates a new independent copy by copying the coordinates of an existing Vector3f.
    public Vector3f(Vector3f other) {
    	this.x = other.x;
        this.y = other.y;
        this.z = other.z;

    }

}