package engine.gui.text;

public class Glyph {
    public float u0, v0, u1, v1; // texture coords
    public float width;
    public float height;
    public float advance;

    public Glyph(float u0, float v0, float u1, float v1, float width, float height, float advance) {
        this.u0 = u0;
        this.v0 = v0;
        this.u1 = u1;
        this.v1 = v1;
        this.width = width;
        this.height = height;
        this.advance = advance;
    }
}
