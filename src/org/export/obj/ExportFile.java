package org.export.obj;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import system.terrain.Terrain;
import system.terrain.TerrainGenerate;
import terrainControlPanel.ControlPanel;


//This class coordinates the export of the 3D terrain to Wavefront (.obj / .mtl) files and the copying of the associated textures.
public class ExportFile {
	
	
    public static void exportToObj(Terrain terrain, File outputFile, ControlPanel.Settings settings) {
        exportToObj(terrain, outputFile, settings, null);
    }
    /**
    * Coordinates the entire terrain export process: validates the data, copies available textures to the destination folder,
    * writes the .obj file, and—if materials are present—creates the .mtl file.
    */
    public static void exportToObj(Terrain terrain, File outputFile, ControlPanel.Settings settings, BufferedImage topDownImage) {
        if (terrain == null || terrain.getTerrainGenerator() == null) {
            System.err.println("Δεν υπάρχουν δεδομένα terrain για εξαγωγή.");
            return;
        }

        TerrainGenerate generator = terrain.getTerrainGenerator();

        Path objPath = outputFile.toPath();
        Path parentDir;
        if(objPath.getParent() != null) {
        	parentDir = objPath.getParent();
        }else {
        	parentDir = Path.of(".");
        }

        String baseName = stripExtension(outputFile.getName());
        String mtlFileName = baseName + ".mtl";
        Path mtlPath = parentDir.resolve(mtlFileName);

        //Copy textures next to the exported file
        String lowFile = null;
        String midFile = null;
        String highFile = null;
        String pathFile = null;
        
        if (settings != null) {
            lowFile = TextureFileExporter.copyTextureBesideExport(settings.lowTextureResource, parentDir);
            midFile = TextureFileExporter.copyTextureBesideExport(settings.midTextureResource, parentDir);
            highFile = TextureFileExporter.copyTextureBesideExport(settings.highTextureResource, parentDir);
            pathFile = TextureFileExporter.copyTextureBesideExport(settings.pathTextureResource, parentDir);
        }

        //Locating the first available material
        String defaultMaterial = firstNonNullMaterial(lowFile, midFile, highFile, pathFile);

        try {
        	//Writing geometry to the .obj file
            ObjExporter.writeObj(objPath, mtlFileName, defaultMaterial, generator);

            //Writing materials to the .mtl file (only if at least one texture exists)
            if (defaultMaterial != null) {
                MtlExporter.writeMtl(mtlPath, lowFile, midFile, highFile, pathFile);
            }

            System.out.println("Επιτυχής εξαγωγή στο: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Σφάλμα κατά την εξαγωγή του OBJ/MTL: " + e.getMessage());
        }
    }

  
    //Returns the name of the first material corresponding to a texture that was successfully copied, or null if no texture exists.   
    private static String firstNonNullMaterial(String lowFile, String midFile, String highFile, String pathFile) {
        if (lowFile != null) {
        	 return "LowMaterial";
        }
        if (midFile != null) {
        	return "MidMaterial";
        }
        if (highFile != null) {
        	return "HighMaterial";
        }
        if (pathFile != null) {
        	return "PathMaterial";
        }
        return null;
    }

    //Removes the extension from the filename
    private static String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if(dot > 0) {
        	return fileName.substring(0, dot);
        }else {
        	return fileName;
        }
    }
}
