package main.events;

import engine.io.Input;
import org.lwjgl.glfw.GLFW;

public class KeypressListener extends EventListener{
    private int key = -1;
    private boolean[] keyStates;

    public KeypressListener(Runnable callback) {
        super(callback);

        keyStates = Input.keys.clone();
    }

    public KeypressListener(Runnable callback, int key) {
        super(callback);
        this.key = key;

        keyStates = Input.keys.clone();
    }

    @Override
    public void tick() {
        if(key == -1) {
            for(int i = 0; i < keyStates.length; i++) {
                if(Input.keys[i] != keyStates[i]) {
                    if(Input.keys[i]) {
                        callback.run();
                    }
                    keyStates[i] = Input.keys[i];
                }

            }
        } else {
            if(Input.keys[key] != keyStates[key]) {
                if(Input.keys[key]) {
                    callback.run();
                }
                keyStates[key] = Input.keys[key];
            }
        }
    }
}
