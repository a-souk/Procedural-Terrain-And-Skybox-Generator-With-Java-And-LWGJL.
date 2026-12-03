package org.export.obj;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import system.terrain.TerrainGenerate;

/**
* Responsible for creating and writing the Wavefront geometry file (.obj)
* from the terrain generator data (vertices, UV coordinates, normal
* vectors, and triangles). 
*/
public class ObjExporter {

	/**
	* Writes the full content of an .obj file to the specified path. 
	* If an active material/MTL exists, it links the .mtl file and specifies the initial material.
	*/
    public static void writeObj(Path objPath, String mtlFileName, String defaultMaterial, TerrainGenerate generator) throws IOException {
        float[] vertices = generator.getVertices();
        float[] textureCoords = generator.getTextureCoords();
        float[] normals = generator.getNormals();
        int[] indices = generator.getIndices();

        try (BufferedWriter writer = Files.newBufferedWriter(objPath, StandardCharsets.UTF_8)) {

            if (mtlFileName != null && defaultMaterial != null) {
                writer.write("mtllib " + mtlFileName + "\n");
            }

            //Vertices
            for (int i = 0; i < vertices.length; i += 3) {
                writer.write("v " + vertices[i] + " " + vertices[i + 1] + " " + vertices[i + 2] + "\n");
            }

            //Texture coordinates 
            for (int i = 0; i < textureCoords.length; i += 2) {
                writer.write("vt " + textureCoords[i] + " " + textureCoords[i + 1] + "\n");
            }

            //Normal vectors
            for (int i = 0; i < normals.length; i += 3) {
                writer.write("vn " + normals[i] + " " + normals[i + 1] + " " + normals[i + 2] + "\n");
            }

            if (defaultMaterial != null) {
                writer.write("usemtl " + defaultMaterial + "\n");
            }

            //Faces
            for (int i = 0; i < indices.length; i += 3) {
                int i1 = indices[i] + 1;
                int i2 = indices[i + 1] + 1;
                int i3 = indices[i + 2] + 1;
                writer.write("f " + i1 + "/" + i1 + "/" + i1 + " "
                        + i2 + "/" + i2 + "/" + i2 + " "
                        + i3 + "/" + i3 + "/" + i3 + "\n");
            }
        }
    }
}
