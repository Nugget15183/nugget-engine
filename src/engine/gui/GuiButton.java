package engine.gui;

import engine.graphics.Material;
import engine.math.Vector2f;
import engine.utils.MathUtil;

public class GuiButton extends GuiItem{
    private boolean hovering = false;
    private Vector2f originalSize = null;

    private boolean mousedown = false;
    private boolean setOrigSize = false;
    private boolean shrunk = false;

    private boolean growOnHover = false;
    private boolean shrinkOnClick = false;

    private Vector2f growSize = null;

    public GuiButton(Vector2f position, Vector2f size, Material material) {
        super(position, size, material);
    }

    public GuiButton(Vector2f position, Vector2f size, Material material, Vector2f growSize, boolean growOnHover, boolean shrinkOnClick) {
        super(position, size, material);
        this.growSize = growSize;
        this.shrinkOnClick = shrinkOnClick;
        this.growOnHover = growOnHover;
    }

    @Override
    public void tick(float dt) {
        if (!setOrigSize) {
            originalSize = new Vector2f(size.getX(), size.getY());
            setOrigSize = true;
        }

        Vector2f oldSize = new Vector2f(size.getX(), size.getY());
        Vector2f oldPos  = new Vector2f(position.getX(), position.getY());

        if (growSize != null) {
            if (shrunk) {
                size.setX(MathUtil.lerp(size.getX(), originalSize.getX(), 0.1f));
                size.setY(MathUtil.lerp(size.getY(), originalSize.getY(), 0.1f));
            } else {
                if (hovering) {
                    size.setX(MathUtil.lerp(size.getX(), growSize.getX(), 0.1f));
                    size.setY(MathUtil.lerp(size.getY(), growSize.getY(), 0.1f));
                } else {
                    size.setX(MathUtil.lerp(size.getX(), originalSize.getX(), 0.1f));
                    size.setY(MathUtil.lerp(size.getY(), originalSize.getY(), 0.1f));
                }
            }
        }

        float centerX = oldPos.getX() + oldSize.getX() * 0.5f;
        float centerY = oldPos.getY() + oldSize.getY() * 0.5f;

        position.setX(centerX - size.getX() * 0.5f);
        position.setY(centerY - size.getY() * 0.5f);
    }


    @Override
    public void onMouseDown() {
        mousedown = true;

        if(shrinkOnClick) {
            shrunk = true;
        }
    }

    @Override
    public void onMouseUp() {
        mousedown = false;
        shrunk = false;
    }

    @Override
    public void onHover() {
        if(growOnHover) {
            hovering = true;
        }
    }

    @Override
    public void onHoverEnd() {
        hovering = false;
    }
}
