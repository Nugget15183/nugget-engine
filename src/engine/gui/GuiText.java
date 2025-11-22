package engine.gui;

import engine.graphics.Material;
import engine.gui.text.FontAtlas;
import engine.math.Vector2f;

import java.util.ArrayList;

public class GuiText extends GuiItem {

    private ArrayList<GuiItem> glyphs = new ArrayList<>();
    private FontAtlas atlas;
    private String text;
    private float glyphSpacing = 0f;

    public GuiText(Vector2f pos, float glyphSize, FontAtlas atlas, String text) {
        super(pos, new Vector2f(0,0), null);
        this.atlas = atlas;
        this.text = text;

        buildGlyphs(glyphSize);
    }

    private void buildGlyphs(float glyphSize) {
        glyphs.clear();

        float xCursor = position.getX();

        for (char c : text.toCharArray()) {
            Material m = atlas.createGlyphMaterial(c);

            Vector2f glyphPos = new Vector2f(xCursor, position.getY());
            Vector2f glyphSizeVec = new Vector2f(glyphSize, glyphSize);

            GuiItem glyphItem = new GuiItem(glyphPos, glyphSizeVec, m);
            glyphs.add(glyphItem);
            GuiRenderer.guiItems.add(glyphItem);

            xCursor += glyphSize + glyphSpacing;
        }
    }

    @Override
    public void render() {

    }

    @Override
    public void tick(float dt) {
        for (GuiItem g : glyphs) {
            g.tick(dt);
        }
    }
}
