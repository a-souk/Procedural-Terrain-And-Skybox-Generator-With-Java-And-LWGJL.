package main;


import java.io.File;
import java.util.ArrayList;
import java.util.List;


import org.camera.Camera;
import org.export.obj.ExportFile;
import org.file.manager.ViewportCaptureExporter;
import org.lights.Light;
import org.lwjgl.glfw.GLFW;
import org.maths.Vector3f;
import org.textures.Texture;

import system.skybox.SkyColors;
import system.skybox.Skybox;
import system.skybox.SkyboxProceduralRenderer;
import system.skybox.SkyboxShaderProcedural;
import system.terrain.PathHeightProvider;
import system.terrain.PerlinNoiseHeightProvider;
import system.terrain.Terrain;
import system.terrain.TerrainRenderer;
import system.terrain.TerrainShader;
import system.terrain.TerrainUpdates;
import terrainControlPanel.ControlPanel;

public class Main {

	public static void main(String[] args) throws Exception {

        /*********************************************************WINDOW*****************************************************************************************/
        Window windowGame = new Window(800, 800, "Το πρώτο σχέδιο");
        windowGame.init();
        int windowWidth = windowGame.getWidth();
        int windowHeight = windowGame.getHeight();
        /*********************************************************WINDOW*****************************************************************************************/

        Load loader = new Load();
        
       
        /*********************************************************CAMERA*****************************************************************************************/
        Camera camera = new Camera();
        camera.initScroll(windowGame.getWindowID());
        /*********************************************************CAMERA*****************************************************************************************/

        
        /*********************************************************LIGHTS*****************************************************************************************/
        Light light = new Light(new Vector3f(0, 1000, -1000), new Vector3f(1, 1, 1));
        /*********************************************************LIGHTS*****************************************************************************************/

        
        /*********************************************************SKYBOX*****************************************************************************************/
        SkyColors day = new SkyColors(new Vector3f(0.02f, 0.15f, 0.65f), new Vector3f(0.10f, 0.40f, 0.85f), new Vector3f(0.45f, 0.75f, 1.00f));
        SkyColors evening = new SkyColors(new Vector3f(0.30f, 0.10f, 0.35f), new Vector3f(0.85f, 0.30f, 0.20f), new Vector3f(1.00f, 0.60f, 0.20f));
        SkyColors night = new SkyColors(new Vector3f(0.01f, 0.02f, 0.08f), new Vector3f(0.03f, 0.06f, 0.18f), new Vector3f(0.08f, 0.12f, 0.25f));
        Skybox skybox = new Skybox(day, evening, night, 0.5f, 0.3f, 0.2f);
        SkyboxShaderProcedural skyboxShaderProcedural = new SkyboxShaderProcedural("/system/skybox/skyboxVertexShader.vert","/system/skybox/skyboxFragmentShader.frag");
        SkyboxProceduralRenderer skyboxRendererProcedural = new SkyboxProceduralRenderer(loader,skyboxShaderProcedural,skybox);
        /*********************************************************SKYBOX*****************************************************************************************/


        
        /*********************************************************SLIDERS*****************************************************************************************/
        ControlPanel.Settings terrainSettings = new ControlPanel.Settings();
        // 2. Εκκίνηση του Swing UI σε ξεχωριστό thread
        javax.swing.SwingUtilities.invokeLater(() -> {
            new ControlPanel(terrainSettings, skybox);
        });
        /*********************************************************SLIDERS*****************************************************************************************/
        
        
        /*********************************************************TERRAINS*****************************************************************************************/
        List<Terrain> terrains = new ArrayList<>();
        Texture pathTexture = new Texture("/resources/stone.png");
        Texture lowTexture = new Texture("/resources/grass.png");
        Texture midTexture = new Texture("/resources/dirt.png");
        Texture highTexture = new Texture("/resources/stone.png");
        terrains.add(new Terrain(-1, 0, loader, lowTexture, midTexture, highTexture, pathTexture,
        		    new PerlinNoiseHeightProvider(terrainSettings),new PathHeightProvider(new PerlinNoiseHeightProvider(terrainSettings),
        			terrainSettings)));
        TerrainShader terrainShader = new TerrainShader("/system/terrain/terrainVertexShader.vert", "/system/terrain/terrainFragmentShader.frag");	
        TerrainRenderer terrainR = new TerrainRenderer(terrainShader, windowWidth, windowHeight);
        /*********************************************************TERRAINS*****************************************************************************************/

        
        TerrainUpdates terrainUpdates = new TerrainUpdates(terrains, terrainSettings, loader, pathTexture, lowTexture, midTexture, highTexture);
        
        
        while (!windowGame.isClosed()) {
        	windowGame.clear();
        	camera.move(windowGame.getWindowID());
        	
            /*********************************************************TERRAIN LIVE***********************************************************************/
        	terrainUpdates.updateAttributes();
            terrainUpdates.updateTextures();
            /*********************************************************TERRAIN LIVE***********************************************************************/


            
            skyboxRendererProcedural.start(skyboxShaderProcedural);
            skyboxRendererProcedural.render(camera, windowGame.getDeltaTime());
            skyboxRendererProcedural.stop(skyboxShaderProcedural);
            
            // 3. RENDER TERRAIN
            terrainR.start(terrainShader);
            terrainR.render(terrains, camera, light,terrainSettings.pathZCenter,terrainSettings.pathWidth,terrainSettings.pathBlendWidth,
            		terrainSettings.pathCurveAmplitude,terrainSettings.pathCurveFrequency);
            terrainR.stop(terrainShader);
                   
            if(terrainSettings.exportRequested == true) {
            	windowGame.clear();
            	camera.setPitch(90.0f);
            	camera.setYaw(-90.0f);
            	camera.setPosition(-246.0f, 348.0f, 249.0f);
            	terrainR.start(terrainShader);
                terrainR.render(terrains, camera, light,terrainSettings.pathZCenter,terrainSettings.pathWidth,terrainSettings.pathBlendWidth,
                 	terrainSettings.pathCurveAmplitude,terrainSettings.pathCurveFrequency);
                terrainR.stop(terrainShader);
            	File objFile = new File(terrainSettings.exportFilePath);
            	File pngFile = new File(objFile.getParentFile(), "_topdown.png");
                ViewportCaptureExporter.saveViewportAsPng(windowWidth, windowHeight, pngFile);
            	ExportFile.exportToObj(terrains.get(0), new File(terrainSettings.exportFilePath), terrainSettings);
            	terrainSettings.exportRequested = false;
            }
            windowGame.update();
        }

        loader.cleanUp();
        terrainShader.cleanup();
        skyboxShaderProcedural.cleanup();
        windowGame.cleanup();
        GLFW.glfwTerminate();

    }
	
}