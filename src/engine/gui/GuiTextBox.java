package engine.gui;

import engine.graphics.Material;
import engine.gui.text.FontAtlas;
import engine.io.Input;
import engine.math.Vector2f;
import main.Main;
import org.lwjgl.glfw.GLFW;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GuiTextBox extends GuiItem {
    private ArrayList<GuiItem> glyphs = new ArrayList<>();
    private final FontAtlas atlas;
    public String text;
    private boolean firstLoad = true;

    public boolean typing = false;

    private long ltit = 0;
    private float blinkInterval = 0.5f;

    private String lastRenderedText = "";
    private String previewText = "";

    private boolean[] keyStates = new boolean[GLFW.GLFW_KEY_LAST];

    private char getCharFromKey(int key, boolean shiftPressed) {
        if (key >= 65 && key <= 90) {
            if (shiftPressed) {
                return (char) key;
            } else {
                return (char) (key + 32);
            }
        }

        if (!shiftPressed) {
            if (key >= 48 && key <= 57) {
                return (char) key;
            }
        } else {
            switch (key) {
                case 32: return ' ';   // Space
                case 48: return ')';  // 0
                case 49: return '!';  // 1
                case 50: return '@';  // 2
                case 51: return '#';  // 3
                case 52: return '$';  // 4
                case 53: return '%';  // 5
                case 54: return '^';  // 6
                case 55: return '&';  // 7
                case 56: return '*';  // 8
                case 57: return '(';  // 9
            }
        }

        if (!shiftPressed) {
            switch (key) {
                case 32: return ' ';   // Space
                case 39: return '\'';  // Apostrophe
                case 44: return ',';   // Comma
                case 45: return '-';   // Minus
                case 46: return '.';   // Period
                case 47: return '/';   // Slash
                case 59: return ';';   // Semicolon
                case 61: return '=';   // Equals
                case 91: return '[';   // Left bracket
                case 92: return '\\';  // Backslash
                case 93: return ']';   // Right bracket
                case 96: return '`';   // Grave accent
            }
        } else {
            switch (key) {
                case 39: return '"';   // Quote
                case 44: return '<';   // Less than
                case 45: return '_';   // Underscore
                case 46: return '>';   // Greater than
                case 47: return '?';   // Question mark
                case 59: return ':';   // Colon
                case 61: return '+';   // Plus
                case 91: return '{';   // Left brace
                case 92: return '|';   // Pipe
                case 93: return '}';   // Right brace
                case 96: return '~';   // Tilde
            }
        }

        return '\0';
    }

    public GuiTextBox(Vector2f position, Vector2f size, Material material, float glyphSize, FontAtlas atlas, String text) {
        super(position, size, material);

        this.atlas = atlas;
        this.previewText = text;
        this.text = "";

        buildGlyphs(glyphSize, previewText);
    }

    public GuiTextBox(Vector2f position, Vector2f size, Material material, float glyphSize, FontAtlas atlas) {
        super(position, size, material);

        this.atlas = atlas;
        this.previewText = "";
        this.text = "";

        buildGlyphs(glyphSize, previewText);
    }

    private void buildGlyphs(float glyphSize, String text) {
        ArrayList<GuiItem> itemsToRemove = new ArrayList<>(glyphs);

        glyphs.clear();

        float maxX = position.getX() + size.getX();
        float xCursor = position.getX();
        float yCursor = position.getY();

        ArrayList<GuiItem> itemsToAdd = new ArrayList<>();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            Material m = atlas.createGlyphMaterial(c);
            if(text.equals(previewText)) {
                m.setTint(1, 1, 1, 0.5f);
            }

            float t = glyphSize;

            if (firstLoad) {
                t = 1.0f;
                firstLoad = false;
            }

            Vector2f origSize = new Vector2f(
                    atlas.glyphSize.getX() / t,
                    atlas.glyphSize.getY() / t
            );

            Vector2f dim = new Vector2f(
                    origSize.getX() * t,
                    origSize.getY() * t
            );

            if (c == ' ') {
                if (xCursor + dim.getX() > maxX) {
                    xCursor = position.getX();
                    yCursor += dim.getY();
                }
                xCursor += dim.getX() + atlas.spacing;
                continue;
            }

            float wordWidth = dim.getX();
            int j = i + 1;
            while (j < text.length() && text.charAt(j) != ' ') {
                Vector2f d2 = new Vector2f(
                        atlas.glyphSize.getX() * glyphSize,
                        atlas.glyphSize.getY() * glyphSize
                );

                wordWidth += d2.getX() + atlas.spacing;
                j++;
            }

            if (xCursor + wordWidth > maxX && xCursor > position.getX()) {
                xCursor = position.getX();
                yCursor += dim.getY();
            }

            Vector2f pos = new Vector2f(Math.abs(xCursor), yCursor);
            GuiItem g = new GuiItem(pos, dim, m);
            g.z = this.z + 1;

            glyphs.add(g);
            itemsToAdd.add(g);

            xCursor += dim.getX() + atlas.spacing;
        }

        GuiRenderer.guiItems.removeAll(itemsToRemove);
        GuiRenderer.guiItems.addAll(itemsToAdd);
    }

    @Override
    public void tick(float deltatime) {
        if(typing) {
            boolean shift = Input.isKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || Input.isKeyDown(GLFW.GLFW_KEY_RIGHT_SHIFT);

            for(int i = 0; i < keyStates.length; i++) {
                if(Input.isKeyDown(i) != keyStates[i]) {
                    if(Input.isKeyDown(i)) {
                        char c = getCharFromKey(i, shift);
                        if(c != '\0') {
                            text += c;
                            ltit = System.currentTimeMillis();
                        } else if(i == GLFW.GLFW_KEY_BACKSPACE && !text.isEmpty()) {
                            text = text.substring(0, text.length() - 1);
                            ltit = System.currentTimeMillis();
                        }
                    }
                    keyStates[i] = Input.isKeyDown(i);
                }
            }

            long currentTime = System.currentTimeMillis();
            boolean showCursor = ((currentTime / (long)(blinkInterval * 1000)) % 2) == 0;
            String textToRender = text + (showCursor ? "|" : "");

            if (!textToRender.equals(lastRenderedText)) {
                buildGlyphs(1.0f, textToRender);
                lastRenderedText = textToRender;
            }
        } else {
            String textToRender = text.isEmpty() ? previewText : text;
            if (!textToRender.equals(lastRenderedText)) {
                buildGlyphs(1.0f, textToRender);
                lastRenderedText = textToRender;
            }
        }
    }

    @Override
    public void onHover() {
        GLFW.glfwSetCursor(Main.window.getWindow(), Main.window.textCursor);
    }

    @Override
    public void onHoverEnd() {
        GLFW.glfwSetCursor(Main.window.getWindow(), Main.window.defaultCursor);
    }

    @Override
    public void onSelect() {
        typing = true;
        System.out.println("selected");
    }

    @Override
    public void onDeselect() {
        typing = false;
        System.out.println("deselected");
    }
}
