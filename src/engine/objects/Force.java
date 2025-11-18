package engine.objects;

import engine.graphics.Mesh;
import engine.maths.Vector3f;
import engine.objects.settings.ObjectSettings;


public class Force extends GameObject {
    public Vector3f Force = null;
    private boolean applied = false;

    public Force(ObjectSettings settings, Mesh mesh, Vector3f Force) {
        super(settings, mesh);
        this.Force = Force;
    }

    @Override
    public void tick(float deltatime) {
        if (applied) {
            this.settings.velocity = Vector3f.add(Vector3f.subtract(this.settings.velocity, Force), Force);
        } else {
            this.settings.velocity = Force;
            applied = true;
        }
    }
}
