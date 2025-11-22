package main.events;

import main.Managers.EventListenerManager;

public class EventListener {
    public Runnable callback;
    public EventListener(Runnable callback) {
        this.callback = callback;
    }

    public void tick() {

    }

    public void destroy() {
        EventListenerManager.listeners.remove(this);
    }
}
