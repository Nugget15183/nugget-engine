package engine.gui;

import engine.graphics.Material;
import engine.math.Vector2f;

public class GuiItem {
    private Vector2f position;
    private Vector2f size;
    private Material material;

    public GuiItem(Vector2f position, Vector2f size, Material material) {
        this.position = position;
        this.size = size;
        this.material = material;
    }

    public Vector2f getPosition() { return position; }
    public Vector2f getSize() { return size; }
    public Material getMaterial() { return material; }

    public void tick(float deltatime) {

    }

    public void onHover() { }
    public void onClick() { }
    public void onMouseDown() { }
    public void onMouseUp() { }
}