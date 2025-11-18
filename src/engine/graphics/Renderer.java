package engine.graphics;

import engine.maths.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

import engine.io.Window;
import engine.maths.Matrix4f;
import engine.objects.Camera;
import engine.objects.GameObject;

import java.util.List;

public class Renderer {
    private Shader shader;
    private Window window;

    private Vector3f lightDirection = new Vector3f(-0.5f, -1.0f, -0.3f);

    public Renderer(Window window, Shader shader) {
        this.shader = shader;
        this.window = window;
    }

    public void init() {
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_BACK);
        GL11.glFrontFace(GL11.GL_CCW);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public void renderMesh(GameObject object, Camera camera) {
        GL30.glBindVertexArray(object.getMesh().getVAO());
        GL30.glEnableVertexAttribArray(0);
        GL30.glEnableVertexAttribArray(1);
        GL30.glEnableVertexAttribArray(2);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, object.getMesh().getIBO());

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL13.glBindTexture(GL11.GL_TEXTURE_2D, object.getMesh().getMaterial().getTextureID());

        shader.bind();
        shader.setUniform("tex", 0);
        shader.setUniform("lightDirection", lightDirection);
        shader.setUniform("lightColor", new Vector3f(1.0f, 1.0f, 1.0f));
        shader.setUniform("cameraPosition", camera.getPosition());
        shader.setUniform("model", Matrix4f.transform(object.getPosition(),
                object.getRotation(), object.getScale()));
        shader.setUniform("view", Matrix4f.view(camera.getPosition(), camera.getRotation()));
        shader.setUniform("projection", window.getProjectionMatrix());

        GL11.glDrawElements(GL11.GL_TRIANGLES, object.getMesh().getIndices().length,
                GL11.GL_UNSIGNED_INT, 0);

        shader.unbind();

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL13.glBindTexture(GL11.GL_TEXTURE_2D, 0);

        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, 0);
        GL30.glDisableVertexAttribArray(0);
        GL30.glDisableVertexAttribArray(1);
        GL30.glDisableVertexAttribArray(2);
        GL30.glBindVertexArray(0);
    }

    public void setCullFace(int cullFace) {
        GL11.glCullFace(cullFace);
    }

    public void cleanup() {

    }

    public void renderScene(List<GameObject> objects, Camera camera) {
        if (objects.isEmpty()) {
            return;
        }

        for(GameObject object : objects) {
            renderMesh(object, camera);
        }
    }

    public void setLightDirection(Vector3f direction) {
        this.lightDirection = direction;
    }

    public Vector3f getLightDirection() {
        return lightDirection;
    }
}