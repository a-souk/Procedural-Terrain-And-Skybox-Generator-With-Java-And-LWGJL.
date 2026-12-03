package org.export.obj;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
* Responsible for locating and copying texture files to the export folder of the OBJ model,
* whether they originate from the JAR or the local file system. 
*/
public class TextureFileExporter {

	/**
	* Copies a texture file to the destination folder and returns only the filename,
	* so that it can be referenced accordingly within the .mtl file. If the path is empty,
	* or if the file cannot be found or copied, it returns null. 
	*/
    public static String copyTextureBesideExport(String texturePath, Path targetDir) {
        if (texturePath == null || texturePath.isBlank()) {
            return null;
        }

        try {
        	// Ensures that the export folder exists before copying
            Files.createDirectories(targetDir);

            // Normalizes the slashes and keeps only the final filename
            String cleanName = Path.of(texturePath.replace('\\', '/')).getFileName().toString();
            Path destFile = targetDir.resolve(cleanName);

            //Search within the classpath first
            try (InputStream is = TextureFileExporter.class.getResourceAsStream(texturePath)) {
                if (is != null) {
                    Files.copy(is, destFile, StandardCopyOption.REPLACE_EXISTING);
                    return cleanName;
                }
            }

            //If it was not found on the classpath, it tries it as a regular file on the disk
            Path sourceFile = Path.of(texturePath);
            if (Files.isRegularFile(sourceFile)) {
                Files.copy(sourceFile, destFile, StandardCopyOption.REPLACE_EXISTING);
                return cleanName;
            }
        } catch (IOException e) {
            System.err.println("Αδυναμία αντιγραφής υφής για το MTL: " + e.getMessage());
        }

        return null;
    }
}