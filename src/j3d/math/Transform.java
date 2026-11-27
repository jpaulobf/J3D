package j3d.math;

/**
 * Transform class representing position, rotation, and scale of an object in 3D
 * space.
 */
public class Transform {

    // Position (x, y, z) and rotation (rotX, rotY, rotZ) in radians
    public double x = 0, y = 0, z = 0, rotX = 0, rotY = 0, rotZ = 0;

    // Scale properties initialized to 1.0 (original size)
    public double scaleX = 1.0, scaleY = 1.0, scaleZ = 1.0;

    /**
     * Calculates the model matrix for this transform, combining scale,
     * rotation, and translation.
     * Rotation matrix is built using Euler Angles, a mathematical concept
     * formalized by Leonhard Euler in the 18th century.
     * 
     * @return Matrix4
     */
    public Matrix4 getModelMatrix() {
        double cx = Math.cos(rotX), sx = Math.sin(rotX), cy = Math.cos(rotY), sy = Math.sin(rotY), cz = Math.cos(rotZ),
                sz = Math.sin(rotZ);

        // Scaling the rotation columns and setting the translation gives T * R * S.
        Matrix4 model = new Matrix4();
        model.m[0][0] = cy * cz * scaleX;
        model.m[0][1] = -cy * sz * scaleY;
        model.m[0][2] = sy * scaleZ;
        model.m[1][0] = (sx * sy * cz + cx * sz) * scaleX;
        model.m[1][1] = (-sx * sy * sz + cx * cz) * scaleY;
        model.m[1][2] = -sx * cy * scaleZ;
        model.m[2][0] = (-cx * sy * cz + sx * sz) * scaleX;
        model.m[2][1] = (cx * sy * sz + sx * cz) * scaleY;
        model.m[2][2] = cx * cy * scaleZ;
        model.m[0][3] = x;
        model.m[1][3] = y;
        model.m[2][3] = z;
        return model;
    }

    /**
     * Convenience method to change scale of all axes uniformly.
     * 
     * @param scale The new size (e.g., 2.0 to double size, 0.5 to halve)
     */
    public void setScale(double scale) {
        this.scaleX = scale;
        this.scaleY = scale;
        this.scaleZ = scale;
    }
}