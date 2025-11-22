package engine.utils;

import engine.graphics.Material;
import engine.gui.text.BitmapFont;
import engine.gui.text.Glyph;

public class GuiUtil {
    public static BitmapFont createAscii16(Material mat) {
        BitmapFont font = new BitmapFont(mat);

        float cell = 1.0f / 16.0f;

        for (int i = 0; i < 256; i++) {
            int x = i % 16;
            int y = i / 16;

            float u0 = x * cell;
            float v0 = y * cell;
            float u1 = u0 + cell;
            float v1 = v0 + cell;

            Glyph g = new Glyph(u0, v0, u1, v1, 0.015f, 0.03f, 0.016f);
            font.addGlyph((char)i, g);
        }

        return font;
    }

}
