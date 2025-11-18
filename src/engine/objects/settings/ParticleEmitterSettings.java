package engine.objects.settings;

import engine.graphics.Material;
import engine.maths.Vector3f;

public class ParticleEmitterSettings extends ObjectSettings{
    public Material material;
    public String meshFilePath;
    public int rate;
    public Vector3f size;
    public float lifetime;
    public int maxAngle = 45;
    public float velocity = 0;
    public Vector3f emitDirection = new Vector3f(0, 1, 0);

    public boolean emitting = false;

    public ParticleEmitterSettings(Vector3f scale, Vector3f rotation, Vector3f position, Material material, boolean anchored, boolean ignoresGravity,
                                   boolean hasBoundingBox, float mass, float bouncieness, Material emitMaterial, String particleMeshFilePath, int rate,
                                   Vector3f particleSize, float lifetime, int maxAngle, float emitVelocity, Vector3f emitDirection
    )
    {
        super(scale, rotation, position, material, anchored, ignoresGravity, hasBoundingBox, mass, bouncieness);

        this.material = emitMaterial;
        this.meshFilePath = particleMeshFilePath;
        this.rate = rate;
        this.size = particleSize;
        this.lifetime = lifetime;
        this.maxAngle = maxAngle;
        this.velocity = emitVelocity;
        this.emitDirection = emitDirection;
    }
}
