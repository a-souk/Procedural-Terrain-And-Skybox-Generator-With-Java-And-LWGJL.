package system.skybox;

//Defines the configuration parameters for the procedural skybox (color palettes for day,
//evening/sunset, and night, as well as cloud speeds/density).
public class Skybox {
	
	private SkyColors dayColours;
	private SkyColors eveniningColours;
	private SkyColors nightColours;
	private volatile float cloudCoverange;
	private volatile float cloudSpeed;
	private volatile float dayNightSpeed;
	
	public Skybox(SkyColors dayColours, SkyColors eveniningColours, SkyColors nightColours, float cloudCoverange, 
				float cloudSpeed, float dayNightSpeed) {
		this.dayColours = dayColours;
		this.eveniningColours = eveniningColours;
		this.nightColours = nightColours;
		this.cloudCoverange = cloudCoverange;
		this.cloudSpeed = cloudSpeed;
		this.dayNightSpeed = dayNightSpeed;
	}

	public SkyColors getDayColours() {
		return dayColours;
	}

	public SkyColors getEveniningColours() {
		return eveniningColours;
	}

	public SkyColors getNightColours() {
		return nightColours;
	}

	public float getCloudCoverange() {
		return cloudCoverange;
	}

	public float getCloudSpeed() {
		return cloudSpeed;
	}

	public float getDayNightSpeed() {
		return dayNightSpeed;
	}

	public void setDayColours(SkyColors dayColours) {
		this.dayColours = dayColours;
	}

	public void setEveniningColours(SkyColors eveniningColours) {
		this.eveniningColours = eveniningColours;
	}

	public void setNightColours(SkyColors nightColours) {
		this.nightColours = nightColours;
	}

	public void setCloudCoverange(float cloudCoverange) {
		this.cloudCoverange = cloudCoverange;
	}

	public void setCloudSpeed(float cloudSpeed) {
		this.cloudSpeed = cloudSpeed;
	}

	public void setDayNightSpeed(float dayNightSpeed) {
		this.dayNightSpeed = dayNightSpeed;
	}
	
}
