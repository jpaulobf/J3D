package j3d.physics;

import j3d.core.GameObject;
import j3d.core.GameObject.WorldBounds;

/**
 * PhysicsEngine class responsible for handling collision detection and
 * physics-related calculations in the game.
 */
public class PhysicsEngine {

    /**
     * Checks if a position (usually the camera) collides with this object.
     * The check is done using AABB (Axis-Aligned Bounding Box).
     * 
     * @param x          Entity X position
     * @param z          Entity Z position
     * @param entityMinY Entity base Y position (feet)
     * @param entityMaxY Entity top Y position (head)
     * @param radius     Entity radius (used to define player box)
     * @return true if there is a collision
     */
    public boolean checkCollision(double x, double z, double entityMinY, double entityMaxY, double radius,
            GameObject object) {
        if (!object.hasCollision)
            return false;

        // 1. Define player AABB (entity)
        double playerMinX = x - radius;
        double playerMaxX = x + radius;
        double playerMinZ = z - radius;
        double playerMaxZ = z + radius;

        // 2. Define object AABB in world space
        WorldBounds bounds = object.getWorldBounds();

        // 3. Check overlap with a small epsilon (Skin) to prevent snagging on edges
        // This allows the player to "rub" against walls without getting stuck.
        double eps = 0.01;
        boolean overlapX = (playerMinX < bounds.maxX() - eps && playerMaxX > bounds.minX() + eps);
        boolean overlapY = (entityMinY < bounds.maxY() - eps && entityMaxY > bounds.minY() + eps);
        boolean overlapZ = (playerMinZ < bounds.maxZ() - eps && playerMaxZ > bounds.minZ() + eps);

        return overlapX && overlapY && overlapZ;
    }

    /**
     * Checks AABB (Axis-Aligned Bounding Box) collision between two GameObjects.
     */
    public boolean checkObjectCollision(GameObject a, GameObject b) {
        if (!a.hasCollision || !b.hasCollision)
            return false;

        WorldBounds aBounds = a.getWorldBounds();
        WorldBounds bBounds = b.getWorldBounds();

        return (aBounds.minX() < bBounds.maxX() && aBounds.maxX() > bBounds.minX()) &&
                (aBounds.minY() < bBounds.maxY() && aBounds.maxY() > bBounds.minY()) &&
                (aBounds.minZ() < bBounds.maxZ() && aBounds.maxZ() > bBounds.minZ());
    }
}