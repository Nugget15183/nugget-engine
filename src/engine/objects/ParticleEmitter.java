package engine.objects;

import engine.graphics.Material;
import engine.graphics.Mesh;
import engine.maths.Random;
import engine.maths.Vector3f;
import engine.objects.settings.ObjectSettings;
import engine.objects.settings.ParticleEmitterSettings;
import main.Managers.MeshManager;
import main.Managers.Physics;

import java.util.ArrayList;

public class ParticleEmitter extends GameObject {
    private ArrayList<GameObject> particles = new ArrayList<>();

    public ParticleEmitterSettings settings = null;
    private float timeSinceLastEmit = 0;

    public ParticleEmitter(ParticleEmitterSettings settings, Mesh mesh) {
        super(settings, mesh);

        this.settings = settings;

        Physics.objects.add(this);
    }

    @Override
    public void tick(float deltaTime) {
        ArrayList<GameObject> toRemove = new ArrayList<>();

        if (settings.emitting && settings.rate > 0) {
            timeSinceLastEmit += deltaTime;
            float emitInterval = 1.0f / settings.rate;

            while (timeSinceLastEmit >= emitInterval) {
                emitCount(1);
                timeSinceLastEmit -= emitInterval;
            }
        }

        for (GameObject obj : particles) {
            if (obj.settings.isParticle) {
                obj.settings.currentLifetime += deltaTime;

                if (obj.settings.currentLifetime >= obj.settings.maxLifetime) {
                    toRemove.add(obj);
                }
            }
        }

        for (GameObject obj : toRemove) {
            MeshManager.destroy(obj);
            particles.remove(obj);
        }
    }

    public void start() {
        settings.emitting = true;
    }

    public void stop() {
        settings.emitting = false;
    }

    public void emitCount(int amt) {
        if (settings != null) {
            for (int i = 0; i < amt; i++) {
                Vector3f spawnPosition = new Vector3f(
                        this.settings.position.getX(),
                        this.settings.position.getY(),
                        this.settings.position.getZ()
                );

                ObjectSettings psettings = new ObjectSettings(
                        settings.size,
                        new Vector3f(Random.RandInt(-180, 180), Random.RandInt(-180, 180), Random.RandInt(-180, 180)),
                        spawnPosition,
                        settings.material,
                        true,
                        true,
                        false,
                        0,
                        0
                );

                float theta = Random.RandfRange(0, settings.maxAngle);
                float phi = Random.RandfRange(0, 360);

                float rad = (float) Math.toRadians(theta);
                float phiRad = (float) Math.toRadians(phi);

                Vector3f localDirection = new Vector3f(
                        (float) (Math.sin(rad) * Math.cos(phiRad)),
                        (float) Math.cos(rad),
                        (float) (Math.sin(rad) * Math.sin(phiRad))
                );

                Vector3f worldDirection = alignToDirection(localDirection, settings.emitDirection);

                worldDirection = new Vector3f(
                        worldDirection.getX() * settings.velocity,
                        worldDirection.getY() * settings.velocity,
                        worldDirection.getZ() * settings.velocity
                );

                psettings.velocity = worldDirection;

                GameObject obj = MeshManager.instantiateMesh(settings.meshFilePath, psettings, GameObject.class);

                obj.settings.maxLifetime = settings.lifetime;
                obj.settings.isParticle = true;

                particles.add(obj);
            }
        }
    }

    private Vector3f normalizeVector(Vector3f v) {
        float length = (float) Math.sqrt(v.getX() * v.getX() + v.getY() * v.getY() + v.getZ() * v.getZ());
        if (length < 0.0001f) return new Vector3f(0, 1, 0); // Default to up if zero vector
        return new Vector3f(v.getX() / length, v.getY() / length, v.getZ() / length);
    }

    private Vector3f alignToDirection(Vector3f localDir, Vector3f targetDir) {
        Vector3f up = new Vector3f(0, 1, 0);

        float dot = targetDir.getY();
        if (Math.abs(dot - 1.0f) < 0.0001f) {
            return localDir;
        }

        if (Math.abs(dot + 1.0f) < 0.0001f) {
            return new Vector3f(localDir.getX(), -localDir.getY(), localDir.getZ());
        }

        Vector3f axis = new Vector3f(
                up.getY() * targetDir.getZ() - up.getZ() * targetDir.getY(),
                up.getZ() * targetDir.getX() - up.getX() * targetDir.getZ(),
                up.getX() * targetDir.getY() - up.getY() * targetDir.getX()
        );

        float axisLen = (float) Math.sqrt(axis.getX() * axis.getX() + axis.getY() * axis.getY() + axis.getZ() * axis.getZ());
        if (axisLen > 0.0001f) {
            axis = new Vector3f(axis.getX() / axisLen, axis.getY() / axisLen, axis.getZ() / axisLen);
        }

        float angle = (float) Math.acos(dot);

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);

        float dotAxisLocal = axis.getX() * localDir.getX() + axis.getY() * localDir.getY() + axis.getZ() * localDir.getZ();

        Vector3f rotated = new Vector3f(
                localDir.getX() * cos +
                        (axis.getY() * localDir.getZ() - axis.getZ() * localDir.getY()) * sin +
                        axis.getX() * dotAxisLocal * (1 - cos),

                localDir.getY() * cos +
                        (axis.getZ() * localDir.getX() - axis.getX() * localDir.getZ()) * sin +
                        axis.getY() * dotAxisLocal * (1 - cos),

                localDir.getZ() * cos +
                        (axis.getX() * localDir.getY() - axis.getY() * localDir.getX()) * sin +
                        axis.getZ() * dotAxisLocal * (1 - cos)
        );

        return rotated;
    }
}