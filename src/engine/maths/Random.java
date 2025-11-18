package engine.maths;

public class Random {
    private static java.util.Random random = new java.util.Random();

    public static int RandInt(int min, int max) {
        random.setSeed(System.nanoTime());
        return random.nextInt(max - min + 1) + min;
    }

    public static float RandfRange(float min, float max) {
        random.setSeed(System.nanoTime());
        return min + random.nextFloat() * (max - min);
    }
}
