package main;

import engine.graphics.DebugRenderer;
import engine.gui.GuiRenderer;
import engine.math.Vector2f;
import main.Managers.EventListenerManager;
import main.Managers.MeshManager;
import main.Managers.Physics;
import main.presets.testmap;
import org.lwjgl.glfw.GLFW;

import engine.graphics.Renderer;
import engine.graphics.Shader;
import engine.io.Input;
import engine.io.Window;
import engine.math.Vector3f;
import engine.objects.Camera;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class Main implements Runnable {
    public Thread game;
    public static Window window;
    public Renderer renderer;
    public Shader shader;
    public Shader uiShader;
    public GuiRenderer guiRenderer;

    public static final int WIDTH = 1280, HEIGHT = 760;

    float lastTime = System.nanoTime() / 1_000_000_000.0f;
    public static boolean looking = true;
    public static boolean doDebugRendering = false;
    public boolean hasLoaded = false;
    public static boolean simulating = false;

    public MeshManager meshManager = new MeshManager();
    public EventListenerManager eventListenerManager = new EventListenerManager();
    public DebugRenderer debugRenderer = new DebugRenderer();
    public Physics PhysicsManager = new Physics();

    private static final Vector3f spawnPos = new Vector3f(8, 50, 0);

    public static Camera camera = new Camera(spawnPos, new Vector3f(0, 0, 0));

    public void start() {
        game = new Thread(this, "game");
        game.start();
    }

    private boolean isOpenGLReady() {
        try {
            GL11.glGetString(GL11.GL_VERSION);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void init() {
        window = new Window(WIDTH, HEIGHT, "Game");
        window.setBackgroundColor(0.5f, 0.7f, 1.0f);
        window.create();

        shader = new Shader("/shaders/mainVertex.glsl", "/shaders/mainFragment.glsl");
        uiShader = new Shader("/shaders/guiVertex.glsl", "/shaders/guiFragment.glsl");

        renderer = new Renderer(window, shader);
        guiRenderer = new GuiRenderer(window, uiShader);

        shader.create();
        uiShader.create();

        renderer.init();
        debugRenderer.init(window);
        PhysicsManager.init(camera);
    }

    public void run() {
        init();
        while (!window.shouldClose()) {
            if(!hasLoaded && isOpenGLReady()){
                hasLoaded = true;
                onLoad();
            }
            update();
            render();
            if (Input.isKeyDown(GLFW.GLFW_KEY_F11)) window.setFullscreen(!window.isFullscreen());
        }
        close();
    }

    private void update() {
        float currentTime = System.nanoTime() / 1_000_000_000.0f;
        float deltaTime = currentTime - lastTime;
        lastTime = currentTime;

        window.update();


        camera.update(looking, PhysicsManager);
        camera.setFirstMouse(!looking);

        guiRenderer.tick(deltaTime);

        eventListenerManager.tick();
        window.mouseState(looking);

        if(simulating) {
            PhysicsManager.tick(deltaTime);
        }
    }

    private void render() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_BACK);
        GL11.glDepthMask(true);

        MeshManager.render(renderer, camera);

        if (doDebugRendering) {
            PhysicsManager.render(debugRenderer);
        }

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        guiRenderer.render();

        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);

        debugRenderer.clear();
        window.swapBuffers();

        MeshManager.processPendingDestructions();
    }

    private void close() {
        window.destroy();
        shader.destroy();
        debugRenderer.destroy();
        renderer.cleanup(); // Make sure to call renderer cleanup
        MeshManager.clear();
    }

    private void onLoad() {
        testmap.load();

        simulating = true;
    }

    public static void onKeyPress(int key, int scancode,int action, int mods) {
        if(key == GLFW.GLFW_KEY_ESCAPE) {
            looking = !looking;
        } else if (key == GLFW.GLFW_KEY_F3) {
            doDebugRendering = !doDebugRendering;
        }
    }

    public static void onMousePress(int key,int action, int mods) {
        if(key == GLFW.GLFW_MOUSE_BUTTON_LEFT && action == GLFW.GLFW_PRESS) {

        }
    }

    public static void onMouseMove() {

    }

    public static void main(String[] args) {
        new Main().start();
    }

    public Physics getPhysicsManager() {
        return PhysicsManager;
    }

    public MeshManager getMeshManager() {
        return meshManager;
    }

    public boolean isHasLoaded() {
        return hasLoaded;
    }

    public static boolean isLooking() {
        return looking;
    }

    public Camera getCamera() {
        return camera;
    }

    public Renderer getRenderer() {
        return renderer;
    }
}