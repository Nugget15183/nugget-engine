package engine.gui;

import engine.graphics.Material;
import engine.math.Vector2f;

public class GuiItem {
    public Vector2f position;
    public Vector2f size;
    private Material material;

    private boolean isTransparent = false;

    public void setTransparent(boolean transparent) {
        this.isTransparent = transparent;
    }

    public boolean isTransparent() {
        return isTransparent;
    }

    public boolean hoveringLast = false;

    public int getZ() {
        return z;
    }

    public int z = 0;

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

    public void onHover() {}

    public void onMouseDown() {}

    public void onMouseUp() {}

    public void onHoverEnd() {}

    public void render() {}

    public void onSelect() {

    }

    public void onDeselect() {

    }
}