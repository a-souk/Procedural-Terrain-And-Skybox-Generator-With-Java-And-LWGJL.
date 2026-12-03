package org.maths;

//This class represents a 4x4 matrix for 3D transformations.
public class Matrix4f {
	public float[] m = new float[16];

    public Matrix4f() {
        setIdentity();
    }

    // Creates the "Identity Matrix"
    public void setIdentity() {
        for (int i = 0; i < 16; i++) m[i] = 0;
        m[0] = 1; m[5] = 1; m[10] = 1; m[15] = 1;
    }
    
    //Multiplies two 4x4 matrices (left * right) and returns a new matrix containing the result, without modifying the original matrices.
    public static Matrix4f multiply(Matrix4f left, Matrix4f right) {
        Matrix4f result = new Matrix4f();
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                result.m[row + col * 4] = 
                left.m[row + 0 * 4] * right.m[0 + col * 4] +
                left.m[row + 1 * 4] * right.m[1 + col * 4] +
                left.m[row + 2 * 4] * right.m[2 + col * 4] +
                left.m[row + 3 * 4] * right.m[3 + col * 4];
            }
        }
        return result;
    }
}
