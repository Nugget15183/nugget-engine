package engine.utils;

import engine.math.Vector3f;

public class MathUtil {
    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static int lerp(int a, int b, int t) {
        return a + (b - a) * t;
    }

    public static Vector3f lookAt(Vector3f from, Vector3f to) {
        Vector3f direction = new Vector3f(0,0,0);
        Vector3f.subtract(to, from);
        direction = Vector3f.normalize(direction);

        float yaw = (float) Math.atan2(direction.x, direction.z);

        float horizontalDistance = (float) Math.sqrt(direction.x * direction.x + direction.z * direction.z);
        float pitch = (float) -Math.atan2(direction.y, horizontalDistance);

        float roll = 0.0f;

        return new Vector3f(pitch, yaw, roll);
    }
}
