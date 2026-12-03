package org.export.obj;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MtlExporter {
	//Composes and writes the .mtl file to disk using UTF-8 encoding, including material definitions only for those textures that have been defined.
	public static void writeMtl(Path mtlPath, String lowFile, String midFile, String highFile, String pathFile) throws IOException {
        String nl = System.lineSeparator();

        // Composes the material blocks using simple string concatenation
        String content = materialBlock("LowMaterial", lowFile, nl) + materialBlock("MidMaterial", midFile, nl) 
        				+ materialBlock("HighMaterial", highFile, nl) + materialBlock("PathMaterial", pathFile, nl);
        
        Files.writeString(mtlPath, content, StandardCharsets.UTF_8);
    }

	//Creates a material definition block in the .mtl template for the given texture. Returns an empty String if no texture filename exists.
    private static String materialBlock(String materialName, String textureFileName, String nl) {
        if (textureFileName == null || textureFileName.isBlank()) {
            return "";
        }

        // Ensures a leading forward slash (/) in the path name for compatibility with .mtl
        String cleanFile = textureFileName.replace('\\', '/');

        return "newmtl " + materialName + nl
                + "Ka 0.2000 0.2000 0.2000" + nl
                + "Kd 1.0000 1.0000 1.0000" + nl
                + "Ks 0.0000 0.0000 0.0000" + nl
                + "Ns 10.0000" + nl
                + "d 1.0000" + nl
                + "illum 1" + nl
                + "map_Kd " + cleanFile + nl + nl;
    }

}
