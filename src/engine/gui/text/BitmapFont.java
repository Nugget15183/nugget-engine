package engine.gui.text;

import engine.graphics.Material;

import java.util.HashMap;

public class BitmapFont {
    public Material fontTexture;
    private HashMap<Character, Glyph> glyphs = new HashMap<>();

    public BitmapFont(Material fontTexture) {
        this.fontTexture = fontTexture;
    }

    public void addGlyph(char c, Glyph g) {
        glyphs.put(c, g);
    }

    public Glyph getGlyph(char c) {
        return glyphs.getOrDefault(c, glyphs.get('?'));
    }
}

