package org.lights;

import org.maths.Vector3f;


//Αυτή η κλάση αναπαριστά μια πηγή φωτός στη 3D σκηνή κρατώντας δύο βασικά χαρακτηριστικά: τη θέση της και το χρώμα της
public class Light {
	private Vector3f position;
    private Vector3f colour;

    public Light(Vector3f position, Vector3f colour) {
        this.position = position;
        this.colour = colour;
    }

    public Vector3f getPosition() { 
    	return position; 
    	}
    
    public void setPosition(Vector3f position) {
    	this.position = position; 
    	}
    
    public Vector3f getColour() {
    	return colour; 
    	}
    
    public void setColour(Vector3f colour) { 
    	this.colour = colour; 
    	}
}
