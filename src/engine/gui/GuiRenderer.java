package engine.gui;

import engine.graphics.Shader;
import engine.io.Window;
import engine.math.Vector2f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;

import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class GuiRenderer {
    private Shader shader;
    private Window window;
    private int vaoId, vboId, eboId;

    public static ArrayList<GuiItem> guiItems = new ArrayList<>();

    public GuiRenderer(Window window, Shader shader) {
        this.shader = shader;
        this.window = window;
        setupQuadMesh();
    }

    private void setupQuadMesh() {
        float[] vertices = {
                0f, 1f, 0f, 1f,
                0f, 0f, 0f, 0f,
                1f, 0f, 1f, 0f,
                1f, 1f, 1f, 1f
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

        shader.bind();

        glBindVertexArray(vaoId);

        for(GuiItem item : guiItems) {
            shader.setUniform("guiPosition", item.getPosition());
            shader.setUniform("guiSize", item.getSize());

            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, item.getMaterial().getTextureID());
            shader.setUniform("textureSampler", 0);

            glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);
        }

        glBindTexture(GL_TEXTURE_2D, 0);
        glBindVertexArray(0);
        shader.unbind();
    }

    public void tick(float deltatime) {
        for(GuiItem item : guiItems) {
            item.tick(deltatime);
        }
    }

    public void destroy() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
        glDeleteBuffers(eboId);
    }
}