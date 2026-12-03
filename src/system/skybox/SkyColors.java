package system.skybox;

import java.util.ArrayList;
import java.util.List;

import org.maths.Vector3f;

//A simple class for storing sky colors (in RGB, as Vector3f) that are sent to the skybox's procedural shader.
public class SkyColors {
	
	private List<Vector3f> skyColors = new ArrayList<Vector3f>();

	//Creates a set of sky colors, accepting a variable number of colors (varargs).
	public SkyColors(Vector3f... skyColor) {
		
		for(Vector3f color: skyColor) {
			this.skyColors.add(color);
		}
		
	}

	public List<Vector3f> getSkyColors() {
		return skyColors;
	}
	
	public int getSkyColorsSize() {
		return skyColors.size();
	}
}
