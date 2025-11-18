package engine.objects;

import main.Managers.Physics;
import org.lwjgl.glfw.GLFW;

import engine.io.Input;
import engine.maths.Vector3f;

public class Camera {
    private Vector3f position, rotation;
    private float moveSpeed = 0.05f, mouseSensitivity = 0.15f, distance = 2.0f, horizontalAngle = 0, verticalAngle = 0;
    private double oldMouseX = 0, oldMouseY = 0, newMouseX, newMouseY;
    private boolean firstMouse = true;
    private int lookmode = 0;

    public Camera(Vector3f position, Vector3f rotation) {
        this.position = position;
        this.rotation = rotation;
    }

    public void setFirstMouse(boolean firstMouse) {
        this.firstMouse = firstMouse;
    }

    public void update(boolean looking, Physics physics) {
        newMouseX = Input.getMouseX();
        newMouseY = Input.getMouseY();

        if (firstMouse && looking) {
            oldMouseX = newMouseX;
            oldMouseY = newMouseY;
            firstMouse = false;
        }

        float x = (float) Math.sin(Math.toRadians(rotation.getY())) * moveSpeed;
        float z = (float) Math.cos(Math.toRadians(rotation.getY())) * moveSpeed;

        if (Input.isKeyDown(GLFW.GLFW_KEY_A)) position = Vector3f.add(position, new Vector3f(-z, 0, x));
        if (Input.isKeyDown(GLFW.GLFW_KEY_D)) position = Vector3f.add(position, new Vector3f(z, 0, -x));
        if (Input.isKeyDown(GLFW.GLFW_KEY_W)) position = Vector3f.add(position, new Vector3f(-x, 0, -z));
        if (Input.isKeyDown(GLFW.GLFW_KEY_S)) position = Vector3f.add(position, new Vector3f(x, 0, z));
        if (Input.isKeyDown(GLFW.GLFW_KEY_SPACE)) position = Vector3f.add(position, new Vector3f(0, moveSpeed, 0));
        if (Input.isKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT)) position = Vector3f.add(position, new Vector3f(0, -moveSpeed, 0));

        if (Input.isKeyDown(GLFW.GLFW_KEY_F5)) {
            lookmode += 1;
            if (lookmode >= 2) {
                lookmode = 0;
            }
        }

        float dx = (float) (newMouseX - oldMouseX);
        float dy = (float) (newMouseY - oldMouseY);

        if(looking) {
            float cameraup = -dy * mouseSensitivity;
            float newPitch = rotation.getX() + cameraup;
            float newYaw = rotation.getY() + (-dx * mouseSensitivity);

            newPitch = Math.max(-90f, Math.min(90f, newPitch));

            rotation = new Vector3f(newPitch, newYaw, rotation.getZ());
        }

        oldMouseX = newMouseX;
        oldMouseY = newMouseY;

        //physics.Raycast(new Vector3f(position.getX(), position.getY(), position.getZ()), getForward());
    }

    public Vector3f getForward() {
        float pitch = (float) Math.toRadians(rotation.getX());
        float yaw = (float) Math.toRadians(rotation.getY());

        float x = (float) (Math.cos(pitch) * Math.sin(yaw));
        float y = (float) (Math.sin(pitch));
        float z = (float) (Math.cos(pitch) * Math.cos(yaw));

        return new Vector3f(-x, y, -z);
    }

    public void update(GameObject object) {
        newMouseX = Input.getMouseX();
        newMouseY = Input.getMouseY();

        float dx = (float) (newMouseX - oldMouseX);
        float dy = (float) (newMouseY - oldMouseY);

        if (Input.isButtonDown(GLFW.GLFW_MOUSE_BUTTON_LEFT)) {
            verticalAngle -= dy * mouseSensitivity;
            horizontalAngle += dx * mouseSensitivity;
        }
        if (Input.isButtonDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
            if (distance > 0) {
                distance += dy * mouseSensitivity / 4;
            } else {
                distance = 0.1f;
            }
        }
    }

    public Vector3f getPosition() {
        return position;
    }

    public Vector3f getRotation() {
        return rotation;
    }


}