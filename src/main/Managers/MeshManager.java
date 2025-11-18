package main.Managers;

import engine.graphics.Material;
import engine.graphics.Mesh;
import engine.graphics.Renderer;
import engine.io.ModelLoader;
import engine.objects.Camera;
import engine.objects.GameObject;
import engine.objects.settings.ObjectSettings;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MeshManager {
    public static ArrayList<GameObject> gameObjects = new ArrayList<>();
    private static HashSet<GameObject> pendingDestruction = new HashSet<>();

    public static void destroy(GameObject obj) {
        if (obj != null) {
            pendingDestruction.add(obj);
        }
    }

    public static void processPendingDestructions() {
        if (pendingDestruction.isEmpty()) {
            return;
        }

        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, 0);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL13.glBindTexture(GL11.GL_TEXTURE_2D, 0);

        for (GameObject obj : pendingDestruction) {
            gameObjects.remove(obj);
            obj.destroy();
        }

        pendingDestruction.clear();
    }

    public static <T extends GameObject> T instantiateMesh(String filePath, ObjectSettings settings, Class<T> gameObjectClass) {
        Mesh mesh = ModelLoader.loadModel(filePath, settings.material);
        return updateGameObjects(mesh, settings, gameObjectClass);
    }

    private static <T extends GameObject> T updateGameObjects(Mesh mesh, ObjectSettings settings, Class<T> gameObjectClass) {
        try {
            T gameObject;

            Class<?> settingsClass = settings.getClass();

            gameObject = gameObjectClass.getDeclaredConstructor(settingsClass, Mesh.class)
                    .newInstance(settings, mesh);

            gameObjects.add(gameObject);
            mesh.create();

            if (settings.hasBoundingBox) {
                Physics.setBoundingBox(gameObject);
            }

            return gameObject;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to instantiate " + gameObjectClass.getSimpleName() +
                    " with settings type " + settings.getClass().getSimpleName(), e);
        }
    }

    public static void render(Renderer renderer, Camera camera) {
        List<GameObject> objectsToRender = new ArrayList<>();

        for(GameObject gameObject : gameObjects) {
            if(gameObject != null && !pendingDestruction.contains(gameObject)) {
                objectsToRender.add(gameObject);
            }
        }

        if (!objectsToRender.isEmpty()) {
            renderer.renderScene(objectsToRender, camera);
        }
    }

    public static void clear() {
        gameObjects.clear();
        pendingDestruction.clear();
    }
}