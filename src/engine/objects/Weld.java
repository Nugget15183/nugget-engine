package engine.objects;

import engine.maths.Vector3f;

public class Weld {
    public GameObject p1 = null;
    public GameObject p2 = null;
    public Vector3f offset = null;

    public Weld(GameObject p1, GameObject p2) {
        this.p1 = p1;
        this.p2 = p2;

        Vector3f pos1 = p1.getPosition();
        Vector3f pos2 = p2.getPosition();

        this.offset = new Vector3f(pos2.getX() - pos1.getX(), pos2.getY() - pos1.getY(), pos2.getZ() - pos1.getZ());
    }

    public Weld(GameObject p1, GameObject p2, Vector3f offset) {
        this.p1 = p1;
        this.p2 = p2;
        this.offset = offset;
    }
}
