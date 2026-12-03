package org.file.manager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;


//This class loads text files (specifically shaders) from the classpath or the application's JAR file as a String.
public class TextLoader {
	public static String loadResource(String filePath) throws Exception {
        try (InputStream in = TextLoader.class.getResourceAsStream(filePath)) {
            if (in == null) {
                throw new Exception("Resource not found: " + filePath);
            } 
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            	StringBuilder sb = new StringBuilder();
            	String line;
            	while ((line = reader.readLine()) != null) {
            	    sb.append(line);
            	    sb.append("\n");
            	}
            	return sb.toString();
            }
        } catch (Exception e) {
            throw new Exception("Error reading resource file: " + filePath + "\n" + e.getMessage());
        }
    }
}
