package main;

import engine.graphics.DebugRenderer;
import main.Managers.EventListenerManager;
import main.Managers.MeshManager;
import main.Managers.Physics;
import main.presets.testmap;
import org.lwjgl.glfw.GLFW;

import engine.graphics.Renderer;
import engine.graphics.Shader;
import engine.io.Input;
import engine.io.Window;
import engine.maths.Vector3f;
import engine.objects.Camera;
import org.lwjgl.opengl.GL11;

public class Main implements Runnable {
    public Thread game;
    public Window window;
    public Renderer renderer;
    public Shader shader;

    public final int WIDTH = 1280, HEIGHT = 760;

    float lastTime = System.nanoTime() / 1_000_000_000.0f;
    public static boolean looking = true;
    public static boolean doDebugRendering = false;
    public boolean hasLoaded = false;

    public MeshManager meshManager = new MeshManager();
    public EventListenerManager eventListenerManager = new EventListenerManager();
    public DebugRenderer debugRenderer = new DebugRenderer();

    public Physics PhysicsManager = new Physics();

    private final Vector3f spawnPos = new Vector3f(8, 50, 0);

    public Camera camera = new Camera(spawnPos, new Vector3f(0, 0, 0));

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
        shader = new Shader("/shaders/mainVertex.glsl", "/shaders/mainFragment.glsl");

        renderer = new Renderer(window, shader);
        window.setBackgroundColor(0.5f, 0.7f, 1.0f);
        window.create();
        shader.create();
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

        eventListenerManager.tick();
        window.mouseState(looking);
        PhysicsManager.tick(deltaTime);
    }

    private void render() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

        MeshManager.render(renderer, camera);

        if (doDebugRendering) {
            PhysicsManager.render(debugRenderer);
        }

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
    }

    public static void onKeyPress(int key, int scancode,int action, int mods) {
        if(key == GLFW.GLFW_KEY_ESCAPE) {
            looking = !looking;
        } else if (key == GLFW.GLFW_KEY_F3) {
            doDebugRendering = !doDebugRendering;
        }
    }

    public static void onMousePress(int key,int action, int mods) {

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