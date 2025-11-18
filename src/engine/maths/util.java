package engine.maths;

public class util {
    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static int lerp(int a, int b, int t) {
        return a + (b - a) * t;
    }
}
