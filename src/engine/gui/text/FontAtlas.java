package engine.gui.text;

import engine.graphics.Material;
import engine.math.Vector2f;

import java.util.ArrayList;

public class FontAtlas {
    private final Material fontMaterial;

    private final int cols;
    private final int rows;
    private final String texturePath;

    public float spacing = -0.015f;
    public Vector2f glyphSize = new Vector2f(0.025f, 0.05f);

    public ArrayList<Character> chars = new ArrayList<Character>();

    public FontAtlas(Material material, String texturePath, int cols, int rows) {
        this.fontMaterial = material;
        this.texturePath = texturePath;
        this.cols = cols;
        this.rows = rows;
    }

    public Material createGlyphMaterial(char c) {
        chars.add(c);

        int ascii = (int)c;

        int index = ascii - 32;
        if (index < 0) index = 0;

        int rowOffset = 2;

        int x = index % cols;
        int y = (index / cols) + rowOffset;

        float cellW = 1.0f / cols;
        float cellH = 1.0f / rows;

        float u0 = x * cellW;
        float u1 = u0 + cellW;

        float v1 = 1.0f - (y * cellH);
        float v0 = 1.0f - ((y + 1) * cellH);

        Material glyphMaterial = new Material(texturePath);
        glyphMaterial.create();
        glyphMaterial.uv0 = new Vector2f(u0, v0);
        glyphMaterial.uv1 = new Vector2f(u1, v1);

        return glyphMaterial;
    }
}