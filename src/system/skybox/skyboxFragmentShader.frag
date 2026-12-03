#version 400

in vec3 vDir;
out vec4 out_Color;

// Palette and sky curve parameters
uniform vec3 skyColors[8];
uniform int colorsCount;
uniform float horizonOffset;
uniform float skyCurve;
uniform float bias;

// Cloud and simulation time parameters
uniform vec3 cloudColor;
uniform float cloudCoverage;
uniform float cloudSpeed;
 
uniform float time;

// ---------------- CONSTANTS ----------------
const float DITHER_STRENGTH = 0.01;

// ---------------- NOISE ----------------
// Pseudorandom hash function for 1D input
float hash(float n) {
    return fract(sin(n) * 43758.5453123);
}

// 3D value noise with smooth interpolation (smoothstep) along each axis
float noise(vec3 x) {
    vec3 p = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);

    float n = p.x + p.y * 57.0 + 113.0 * p.z;

    return mix(
        mix(mix(hash(n+0.0), hash(n+1.0), f.x),
            mix(hash(n+57.0), hash(n+58.0), f.x), f.y),
        mix(mix(hash(n+113.0), hash(n+114.0), f.x),
            mix(hash(n+170.0), hash(n+171.0), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float f = 0.0;
    f += 0.5 * noise(p); p *= 2.02;
    f += 0.25 * noise(p); p *= 2.03;
    f += 0.125 * noise(p); p *= 2.01;
    f += 0.0625 * noise(p);
    return f;
}

// ---------------- DITHER ----------------
// A small amount of dithering noise to avoid color banding in smooth gradients
float dither(vec2 uv) {
    return fract(sin(dot(uv, vec2(12.9898,78.233))) * 43758.5453 + time) * DITHER_STRENGTH;
}

// ---------------- STARS ----------------
// Creates a static starfield in 3D space
float drawStars(vec3 dir) {
    vec3 p = dir * 150.0;

    vec3 f = fract(p) - 0.5;
    vec3 id = floor(p);

    float h = hash(dot(id, vec3(12.7,43.3,74.1)));

    float starMask = step(0.995, h);

    float dist = length(f);
    float star = smoothstep(0.4, 0.0, dist) * starMask;

    return star;
}

// ---------------- MAIN ----------------
void main(void)
{
   vec3 dir = normalize(vDir);
    
    // Constrain vertical coordinate to [horizonOffset, 1.0] and map to [0.0, 1.0]
    float y_raw = clamp(dir.y, horizonOffset, 1.0); 
    float y = (y_raw - horizonOffset) / (1.0 - horizonOffset); 
    float ditherVal = dither(dir.xy);


    // ---------------- SKY GRADIENT ----------------    
    float factor = clamp(pow(y, skyCurve), 0.0, 1.0);
    vec3 skyColor;
    if (colorsCount < 2) {
    	skyColor = skyColors[0];
	} else {
    	float floatCount = float(colorsCount - 1);
    	float seg = factor * floatCount;
    
    	int index = int(floor(seg));
    	index = clamp(index, 0, colorsCount - 2);

   	 	float t = fract(seg);
    
    	// Quintic smoothstep (C2 continuity) for smoother zone transitions
    	t = t * t * t * (t * (t * 6.0 - 15.0) + 10.0); 

    	// Interpolation in a square space for more natural brightness
    	vec3 c1 = skyColors[index];
    	vec3 c2 = skyColors[index + 1];
    	skyColor = sqrt(mix(c1 * c1, c2 * c2, t));
	}


    // ---------------- STARS ----------------
    if (y > 0.0) {
        float stars = drawStars(dir);

        float skyBrightness = dot(skyColors[0], vec3(0.333));
        float starIntensity = smoothstep(0.7, 0.1, skyBrightness);

        skyColor += stars * starIntensity * smoothstep(0.0, 0.1, y);
    }

    // ---------------- CLOUDS ----------------
  	if (y > 0.0) {
		// Direction projection at cloud level with a bias parameter for curvature
        vec2 uv = dir.xz / (max(abs(y), 0.001) + bias);
        
        // Shifting coordinates over time for the movement and gradual evolution of the clouds
        vec3 p = vec3(uv * 0.5 + time * cloudSpeed * 0.02, time * 0.01);
        float n = fbm(p);
        float density = smoothstep(1.0 - cloudCoverage, 1.0 - cloudCoverage + 0.4, n);
        
        if (density > 0.0) {
			// Calculation of local shading
            float shadow = fbm(p + vec3(0.1));
            float light = clamp(density - shadow, 0.0, 1.0);

        	vec3 finalCloudCol = mix(cloudColor * 0.6, cloudColor, light);
            // Fading into the horizon so that there are no sharp edges
            float horizonFade = smoothstep(0.0, 0.2, y);
            density *= horizonFade;
            
            skyColor = mix(skyColor, finalCloudCol, density);
        }
    }

    // ---------------- FINAL DITHER ----------------
    float luminance = length(skyColor);
    skyColor += (ditherVal - 0.5 * DITHER_STRENGTH) * (1.0 - luminance);

    out_Color = vec4(skyColor, 1.0);
}