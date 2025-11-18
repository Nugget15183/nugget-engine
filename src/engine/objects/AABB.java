package engine.objects;

import engine.graphics.Mesh;
import engine.graphics.Vertex;
import engine.maths.Vector3f;

public class AABB {
    public Vector3f min;
    public Vector3f max;

    public GameObject getGameObject() {
        return gameObject;
    }

    private GameObject gameObject;

    public AABB(Vector3f min, Vector3f max) {
        this.min = min;
        this.max = max;
    }

    public AABB(Mesh mesh, GameObject gameObject) {
        this.gameObject = gameObject;

        float minx = Float.POSITIVE_INFINITY;
        float miny = Float.POSITIVE_INFINITY;
        float minz = Float.POSITIVE_INFINITY;

        float maxx = Float.NEGATIVE_INFINITY;
        float maxy = Float.NEGATIVE_INFINITY;
        float maxz = Float.NEGATIVE_INFINITY;

        Vertex[] vertices = mesh.getVertices();

        for (Vertex vert : vertices) {
            float x = vert.getPosition().getX();
            float y = vert.getPosition().getY();
            float z = vert.getPosition().getZ();

            minx = Math.min(minx, x);
            miny = Math.min(miny, y);
            minz = Math.min(minz, z);

            maxx = Math.max(maxx, x);
            maxy = Math.max(maxy, y);
            maxz = Math.max(maxz, z);
        }

        float MIN_THICKNESS = 0.01f;

        float sizeX = maxx - minx;
        float sizeY = maxy - miny;
        float sizeZ = maxz - minz;

        if (sizeX < MIN_THICKNESS) {
            float center = (minx + maxx) / 2.0f;
            minx = center - MIN_THICKNESS / 2.0f;
            maxx = center + MIN_THICKNESS / 2.0f;
        }

        if (sizeY < MIN_THICKNESS) {
            float center = (miny + maxy) / 2.0f;
            miny = center - MIN_THICKNESS / 2.0f;
            maxy = center + MIN_THICKNESS / 2.0f;
        }

        if (sizeZ < MIN_THICKNESS) {
            float center = (minz + maxz) / 2.0f;
            minz = center - MIN_THICKNESS / 2.0f;
            maxz = center + MIN_THICKNESS / 2.0f;
        }

        min = new Vector3f(minx, miny, minz);
        max = new Vector3f(maxx, maxy, maxz);
    }

    public Vector3f getWorldMin() {
        if (gameObject == null) return min;

        Vector3f transformed = transformPoint(min);
        return transformed;
    }

    public Vector3f getWorldMax() {
        if (gameObject == null) return max;

        Vector3f transformed = transformPoint(max);
        return transformed;
    }

    public Vector3f[] getWorldCorners() {
        if (gameObject == null) {
            return new Vector3f[] {min, max};
        }

        Vector3f[] corners = new Vector3f[8];
        corners[0] = new Vector3f(min.getX(), min.getY(), min.getZ());
        corners[1] = new Vector3f(max.getX(), min.getY(), min.getZ());
        corners[2] = new Vector3f(max.getX(), max.getY(), min.getZ());
        corners[3] = new Vector3f(min.getX(), max.getY(), min.getZ());
        corners[4] = new Vector3f(min.getX(), min.getY(), max.getZ());
        corners[5] = new Vector3f(max.getX(), min.getY(), max.getZ());
        corners[6] = new Vector3f(max.getX(), max.getY(), max.getZ());
        corners[7] = new Vector3f(min.getX(), max.getY(), max.getZ());

        for (int i = 0; i < 8; i++) {
            corners[i] = transformPoint(corners[i]);
        }

        float minx = Float.POSITIVE_INFINITY;
        float miny = Float.POSITIVE_INFINITY;
        float minz = Float.POSITIVE_INFINITY;
        float maxx = Float.NEGATIVE_INFINITY;
        float maxy = Float.NEGATIVE_INFINITY;
        float maxz = Float.NEGATIVE_INFINITY;

        for (Vector3f corner : corners) {
            minx = Math.min(minx, corner.getX());
            miny = Math.min(miny, corner.getY());
            minz = Math.min(minz, corner.getZ());
            maxx = Math.max(maxx, corner.getX());
            maxy = Math.max(maxy, corner.getY());
            maxz = Math.max(maxz, corner.getZ());
        }

        return new Vector3f[] {
                new Vector3f(minx, miny, minz),
                new Vector3f(maxx, maxy, maxz)
        };
    }

    private Vector3f transformPoint(Vector3f point) {
        Vector3f scale = gameObject.getScale();
        Vector3f rotation = gameObject.getRotation();
        Vector3f position = gameObject.getPosition();

        // CORRECT ORDER: Scale -> Rotate -> Translate

        // 1. Scale first
        Vector3f transformed = new Vector3f(
                point.getX() * scale.getX(),
                point.getY() * scale.getY(),
                point.getZ() * scale.getZ()
        );

        // 2. Rotate second
        float radX = (float) Math.toRadians(rotation.getX());
        float radY = (float) Math.toRadians(rotation.getY());
        float radZ = (float) Math.toRadians(rotation.getZ());

        transformed = rotateVector(transformed, radX, radY, radZ);

        // 3. Translate last
        transformed = Vector3f.add(transformed, position);

        return transformed;
    }

    private Vector3f rotateVector(Vector3f vector, float radX, float radY, float radZ) {
        float cosX = (float) Math.cos(radX);
        float sinX = (float) Math.sin(radX);
        float cosY = (float) Math.cos(radY);
        float sinY = (float) Math.sin(radY);
        float cosZ = (float) Math.cos(radZ);
        float sinZ = (float) Math.sin(radZ);

        float x = vector.getX();
        float y = vector.getY();
        float z = vector.getZ();

        float y1 = y * cosX - z * sinX;
        float z1 = y * sinX + z * cosX;

        float x2 = x * cosY + z1 * sinY;
        float z2 = -x * sinY + z1 * cosY;

        float x3 = x2 * cosZ - y1 * sinZ;
        float y3 = x2 * sinZ + y1 * cosZ;

        return new Vector3f(x3, y3, z2);
    }

    public Vector3f getMax() {
        return max;
    }

    public Vector3f getMin() {
        return min;
    }
}