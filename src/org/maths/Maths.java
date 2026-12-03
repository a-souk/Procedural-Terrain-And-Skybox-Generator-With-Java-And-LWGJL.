package org.maths;

import org.camera.Camera;

/**
* Helper class for 3D transformations, used to create transformation,
* projection, and view matrices in column-major order for OpenGL. 
*/
public class Maths {
	
	//Creates a complete transformation matrix by combining Translation, Rotation, and Scale.
    public static Matrix4f createTransformationMatrix(Vector3f translation, float rx, float ry, float rz, float scale) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        //Translation
        matrix = Matrix4f.multiply(matrix, translation(translation));
        //Rotation
        matrix = Matrix4f.multiply(matrix, rotateX(rx));
        matrix = Matrix4f.multiply(matrix, rotateY(ry));
        matrix = Matrix4f.multiply(matrix, rotateZ(rz));
        //Scale
        matrix = Matrix4f.multiply(matrix, scale(scale));
        return matrix;
    }
    
    //Creates a translation matrix in three dimensions.
    public static Matrix4f translation(Vector3f v) {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        m.m[12] = v.x;
        m.m[13] = v.y;
        m.m[14] = v.z;
        return m;
    }

    //Creates a uniform scale matrix for X, Y, and Z.
    public static Matrix4f scale(float s) {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        m.m[0] = s;
        m.m[5] = s;
        m.m[10] = s;
        return m;
    }

    //Creates a rotation matrix around the X-axis (angle in degrees).
    public static Matrix4f rotateX(float angle) {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        float r = (float) Math.toRadians(angle);
        float cos = (float) Math.cos(r);
        float sin = (float) Math.sin(r);
        m.m[5] = cos;
        m.m[6] = sin;
        m.m[9] = -sin;
        m.m[10] = cos;
        return m;
    }

    //Creates a rotation matrix around the Y-axis (angle in degrees).
    public static Matrix4f rotateY(float angle) {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        float r = (float) Math.toRadians(angle);
        float cos = (float) Math.cos(r);
        float sin = (float) Math.sin(r);
        m.m[0] = cos;
        m.m[2] = -sin;
        m.m[8] = sin;
        m.m[10] = cos;
        return m;
    }

    //Creates a rotation matrix around the Z-axis (angle in degrees).
    public static Matrix4f rotateZ(float angle) {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        float r = (float) Math.toRadians(angle);
        float cos = (float) Math.cos(r);
        float sin = (float) Math.sin(r);
        m.m[0] = cos;
        m.m[1] = sin;
        m.m[4] = -sin;
        m.m[5] = cos;
        return m;
    }
    
    //Creates the perspective projection matrix
    //with an FOV of 70 degrees, a near plane of 0.1, and a far plane of 1000.
    public static Matrix4f createProjectionMatrix(float width, float height) {
        float aspectRatio = width / height;
        float y_scale = (float) ((1f / Math.tan(Math.toRadians(70f / 2f))));
        float x_scale = y_scale / aspectRatio;
        float frustum_length = 1000f - 0.1f;
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        matrix.m[0] = x_scale;
        matrix.m[5] = y_scale;
        matrix.m[10] = -((1000f + 0.1f) / frustum_length);
        matrix.m[11] = -1;
        matrix.m[14] = -((2 * 1000f * 0.1f) / frustum_length);
        matrix.m[15] = 0;
        return matrix;
    }
    
    
    //Creates the camera matrix (view matrix) by applying the camera's rotations and a translation to its inverse position.  
    public static Matrix4f createViewMatrix(Camera camera) {
        Matrix4f viewMatrix = new Matrix4f();
        viewMatrix.setIdentity();

        //Pitch rotation (around the X-axis)
        viewMatrix = Matrix4f.multiply(viewMatrix, rotateX(camera.getPitch()));
        
        //Yaw rotation (around the Y-axis)
        viewMatrix = Matrix4f.multiply(viewMatrix, rotateY(camera.getYaw()));
        
        //Roll rotation (around the Z-axis)
        viewMatrix = Matrix4f.multiply(viewMatrix, rotateY(camera.getRoll()));

        //Displacement in the opposite direction
        Vector3f cameraPos = camera.getPosition();
        Vector3f negativePos = new Vector3f(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        
        viewMatrix = Matrix4f.multiply(viewMatrix, translation(negativePos));

        return viewMatrix;
    }
}
