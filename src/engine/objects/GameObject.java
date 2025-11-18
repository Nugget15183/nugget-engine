package engine.objects;

import engine.graphics.Mesh;
import engine.maths.Vector3f;
import engine.objects.settings.ObjectSettings;

import java.util.ArrayList;

public class GameObject {
	private final Mesh mesh;

    public ArrayList<Weld> welds = new ArrayList<Weld>();
    public ObjectSettings settings;
	
	public GameObject(ObjectSettings settings, Mesh mesh) {
		this.mesh = mesh;
        this.settings = settings;
	}

	public Vector3f getPosition() {
		return settings.position;
	}

	public Vector3f getRotation() {
		return settings.rotation;
	}

	public Vector3f getScale() {
		return settings.scale;
	}

	public Mesh getMesh() {
		return mesh;
	}

    public void destroy() {
        mesh.destroy();
        welds = null;
        settings = null;
    }

    public void tick(float deltatime) {

    }
}