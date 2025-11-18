package engine.graphics;

import engine.io.Window;
import engine.maths.Matrix4f;
import engine.maths.Vector3f;
import engine.maths.Vector4f;
import engine.objects.Camera;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public class DebugRenderer {
    private int vao, vbo;
    private Shader debugShader;
    private List<DebugLine> lines = new ArrayList<>();
    private Window window;

    public static class DebugLine {
        Vector3f start;
        Vector3f end;
        Vector4f color;

        public DebugLine(Vector3f start, Vector3f end, Vector4f color) {
            this.start = start;
            this.end = end;
            this.color = color;
        }
    }

    public void init(Window window) {
        debugShader = new Shader("/shaders/debugVertex.glsl", "/shaders/debugFragment.glsl");
        debugShader.create();

        vao = GL30.glGenVertexArrays();
        vbo = GL15.glGenBuffers();

        this.window = window;
    }

    public void drawLine(Vector3f start, Vector3f end, Vector4f color) {
        lines.add(new DebugLine(start, end, color));
    }

    public void drawLine(Vector3f start, Vector3f end) {
        drawLine(start, end, new Vector4f(1, 1, 1, 1));
    }

    public void render(Camera camera) {
        if (lines.isEmpty()) return;

        debugShader.bind();
        debugShader.setUniform("view", Matrix4f.view(camera.getPosition(), camera.getRotation()));
        debugShader.setUniform("projection", window.getProjectionMatrix());

        FloatBuffer buffer = MemoryUtil.memAllocFloat(lines.size() * 14); // 7 floats per vertex * 2 vertices

        for (DebugLine line : lines) {
            buffer.put(line.start.getX());
            buffer.put(line.start.getY());
            buffer.put(line.start.getZ());
            buffer.put(line.color.getX());
            buffer.put(line.color.getY());
            buffer.put(line.color.getZ());
            buffer.put(line.color.getW());

            buffer.put(line.end.getX());
            buffer.put(line.end.getY());
            buffer.put(line.end.getZ());
            buffer.put(line.color.getX());
            buffer.put(line.color.getY());
            buffer.put(line.color.getZ());
            buffer.put(line.color.getW());
        }
        buffer.flip();

        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_DYNAMIC_DRAW);

        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 7 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0);

        GL20.glVertexAttribPointer(1, 4, GL11.GL_FLOAT, false, 7 * Float.BYTES, 3 * Float.BYTES);
        GL20.glEnableVertexAttribArray(1);

        GL11.glLineWidth(2.0f);
        GL11.glDrawArrays(GL11.GL_LINES, 0, lines.size() * 2);

        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL30.glBindVertexArray(0);

        MemoryUtil.memFree(buffer);
        debugShader.unbind();
    }

    public void clear() {
        lines.clear();
    }

    public void destroy() {
        GL15.glDeleteBuffers(vbo);
        GL30.glDeleteVertexArrays(vao);
        debugShader.destroy();
    }

    /*
        debugRenderer.drawLine(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 1, 1),
                new Vector4f(1, 0, 0, 1)
        );

        debugRenderer.render(camera);
     */
}