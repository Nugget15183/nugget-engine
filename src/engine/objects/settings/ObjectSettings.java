package engine.objects.settings;

import engine.graphics.Material;
import engine.maths.Vector3f;

public class ObjectSettings {
    public Vector3f scale = null;
    public Vector3f rotation = null;
    public Vector3f position = null;
    public Material material = null;
    public boolean anchored = false;
    public boolean hasBoundingBox = false;
    public Vector3f velocity = new Vector3f(0, 0, 0);
    public float mass = 1.0f;
    public float restitution = 0.5f;
    public boolean ignoresGravity = false;

    public boolean isParticle = false;
    public float currentLifetime = 0;
    public float maxLifetime = 0;

    public ObjectSettings(Vector3f scale, Vector3f rotation, Vector3f position, Material material, boolean anchored, boolean ignoresGravity,boolean hasBoundingBox, float mass, float bouncieness) {
        this.scale = scale;
        this.rotation = rotation;
        this.position = position;
        this.material = material;
        this.anchored = anchored;
        this.hasBoundingBox = hasBoundingBox;
        this.mass = mass;
        this.restitution = bouncieness;
        this.ignoresGravity = ignoresGravity;
    }
}
