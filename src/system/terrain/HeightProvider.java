package system.terrain;

//An interface that defines the maximum height (MAX_HEIGHT) and the method getHeight(x, z), which calculates 
//and returns the height y at the point (x, z).
public interface HeightProvider {
	
	static final float  MAX_HEIGHT = 40;
	
	//Calculates the terrain height at world coordinates `(x, z)`.
    float getHeight(float x, float z); 
}
