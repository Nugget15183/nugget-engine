package engine.gui;

import engine.graphics.Shader;
import engine.io.Input;
import engine.io.Window;
import engine.math.Vector2f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;

import engine.math.Vector4f;
import main.Main;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class GuiRenderer {
    private Shader shader;
    private Window window;
    private int vaoId, vboId, eboId;
    private boolean lastMouseState = false;
    private GuiItem selectedItem = null;

    public static ArrayList<GuiItem> guiItems = new ArrayList<>();

    public GuiRenderer(Window window, Shader shader) {
        this.shader = shader;
        this.window = window;
        setupQuadMesh();
    }

    private void setupQuadMesh() {
        float[] vertices = {
                0f, 1f,   0f, 0f,
                0f, 0f,   0f, 1f,
                1f, 0f,   1f, 1f,
                1f, 1f,   1f, 0f
        };


        int[] indices = { 0, 1, 2, 2, 3, 0 };

        FloatBuffer vb = MemoryUtil.memAllocFloat(vertices.length);
        vb.put(vertices).flip();

        IntBuffer ib = MemoryUtil.memAllocInt(indices.length);
        ib.put(indices).flip();

        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vb, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * Float.BYTES, 2 * Float.BYTES);
        glEnableVertexAttribArray(1);

        eboId = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, ib, GL_STATIC_DRAW);

        glBindBuffer(GL_ARRAY_BUFFER, 0);

        glBindVertexArray(0);

        MemoryUtil.memFree(vb);
        MemoryUtil.memFree(ib);
    }

    public void render() {
        if (guiItems.isEmpty()) {
            System.out.println("No GUI items to render!");
            return;
        }

        ArrayList<GuiItem> items = new ArrayList<>(guiItems);
        items.sort((a, b) -> Float.compare(a.getZ(), b.getZ()));

        shader.bind();
        glBindVertexArray(vaoId);

        for (GuiItem item : items) {
            if (item.getMaterial() != null) {
                shader.setUniform("guiPosition", item.getPosition());
                shader.setUniform("guiSize", item.getSize());

                shader.setUniform("tint", item.getMaterial().getTint());

                glActiveTexture(GL_TEXTURE0);
                glBindTexture(GL_TEXTURE_2D, item.getMaterial().getTextureID());
                shader.setUniform("textureSampler", 0);

                float u0, v0, u1, v1;
                if (item.getMaterial().uv0 != null && item.getMaterial().uv1 != null) {
                    u0 = item.getMaterial().uv0.getX();
                    v0 = item.getMaterial().uv0.getY();
                    u1 = item.getMaterial().uv1.getX();
                    v1 = item.getMaterial().uv1.getY();
                } else {
                    u0 = 0f; v0 = 0f;
                    u1 = 1f; v1 = 1f;
                }

                float[] vertices = {
                        0f, 1f,   u0, v0,
                        0f, 0f,   u0, v1,
                        1f, 0f,   u1, v1,
                        1f, 1f,   u1, v0
                };


                FloatBuffer vb = MemoryUtil.memAllocFloat(vertices.length);
                vb.put(vertices).flip();

                glBindBuffer(GL_ARRAY_BUFFER, vboId);
                glBufferSubData(GL_ARRAY_BUFFER, 0, vb);

                int err = glGetError();
                if (err != GL_NO_ERROR) System.out.println("GL error after BufferSubData: " + err);

                glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);

                MemoryUtil.memFree(vb);
            }

            item.render();
        }

        glBindTexture(GL_TEXTURE_2D, 0);
        glBindVertexArray(0);
        shader.unbind();
    }

    public void tick(float deltatime) {
        float aspect = (float) window.getWidth() / (float) window.getHeight();

        float mx = (float) Input.mouseX / Main.WIDTH;
        float my = (float) Input.mouseY / Main.HEIGHT;

        mx /= aspect;

        Vector2f mousePos = new Vector2f(mx, my);

        ArrayList<GuiItem> itemsCopy = new ArrayList<>(guiItems);

        for(GuiItem item : itemsCopy) {
            Vector2f min = item.getPosition();
            Vector2f max = Vector2f.add(item.getPosition(), item.getSize());

            if(mousePos.getX() >= min.getX() && mousePos.getX() <= max.getX() && mousePos.getY() >= min.getY() && mousePos.getY() <= max.getY()) {
                if(!item.hoveringLast) {
                    item.onHover();
                    item.hoveringLast = true;
                }

                if(Input.isButtonDown(0) && !lastMouseState) {
                    item.onMouseDown();
                    lastMouseState = true;

                    if(selectedItem != null && selectedItem != item) {
                        selectedItem.onDeselect();
                    }
                    selectedItem = item;
                    item.onSelect();
                } else if (!Input.isButtonDown(0) && lastMouseState) {
                    item.onMouseUp();
                    lastMouseState = false;
                }
            } else if(item.hoveringLast) {
                item.onHoverEnd();
                item.hoveringLast = false;
            } else if (Input.isButtonDown(0) && !lastMouseState) {
                if(selectedItem != null) {
                    selectedItem.onDeselect();
                    selectedItem = null;
                }
            }

            item.tick(deltatime);
        }

        if(Input.isKeyDown(GLFW.GLFW_KEY_ESCAPE)) {
            if(selectedItem != null) {
                selectedItem.onDeselect();
                selectedItem = null;
            }
        }
    }

    public void destroy() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
        glDeleteBuffers(eboId);
    }
}