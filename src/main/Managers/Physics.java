package main.Managers;

import engine.graphics.DebugRenderer;
import engine.maths.Vector3f;
import engine.maths.Vector4f;
import engine.objects.*;

import java.util.ArrayList;

public class Physics {
    public static ArrayList<AABB> aabbs = new ArrayList<AABB>();
    public static ArrayList<GameObject> objects = new ArrayList<GameObject>();

    private Camera camera;
    private DebugRenderer renderer;

    private static final float GRAVITY = -9.81f;
    private static final float COLLISION_OFFSET = 0.001f;
    private static final float MIN_BOUNCE_VELOCITY = 0.1f;

    public static void setBoundingBox(GameObject gameObject) {
        AABB box = new AABB(gameObject.getMesh(), gameObject);
        aabbs.add(box);
    }

    public void init(Camera camera) {
        this.camera = camera;
    }

    public void tick(float deltaTime) {
        for (AABB box : aabbs) {
            GameObject obj = box.getGameObject();

            if (obj.settings.anchored) continue;

            if(!obj.settings.ignoresGravity) {
                obj.settings.velocity.setY(
                        obj.settings.velocity.getY() + GRAVITY * deltaTime
                );
            }
        }

        for (GameObject obj : MeshManager.gameObjects) {
            if (!obj.settings.hasBoundingBox) {
                Vector3f movement = new Vector3f(
                        obj.settings.velocity.getX() * deltaTime,
                        obj.settings.velocity.getY() * deltaTime,
                        obj.settings.velocity.getZ() * deltaTime
                );

                Vector3f pos = obj.getPosition();

                Vector3f targetPos = new Vector3f(
                        pos.getX() + movement.getX(),
                        pos.getY() + movement.getY(),
                        pos.getZ() + movement.getZ()
                );

                obj.settings.position = Vector3f.lerp(pos, targetPos, 0.01f);
            }
        }

        for (AABB box : aabbs) {
            GameObject obj = box.getGameObject();

            Vector3f movement = new Vector3f(
                    obj.settings.velocity.getX() * deltaTime,
                    obj.settings.velocity.getY() * deltaTime,
                    obj.settings.velocity.getZ() * deltaTime
            );

            SweepResult result = sweepAABB(box, movement);

            if (result.hit) {
                float safeTime = Math.max(0, result.time - COLLISION_OFFSET);

                Vector3f pos = obj.getPosition();
                pos.setX(pos.getX() + movement.getX() * safeTime);
                pos.setY(pos.getY() + movement.getY() * safeTime);
                pos.setZ(pos.getZ() + movement.getZ() * safeTime);

                pos.setX(pos.getX() - result.normal.getX() * COLLISION_OFFSET);
                pos.setY(pos.getY() - result.normal.getY() * COLLISION_OFFSET);
                pos.setZ(pos.getZ() - result.normal.getZ() * COLLISION_OFFSET);

                float combinedRestitution = obj.settings.restitution;
                if (result.hitObject != null && result.hitObject.settings != null) {
                    combinedRestitution = (combinedRestitution + result.hitObject.settings.restitution) / 2.0f;
                }

                float velocityAlongNormal =
                        obj.settings.velocity.getX() * result.normal.getX() +
                                obj.settings.velocity.getY() * result.normal.getY() +
                                obj.settings.velocity.getZ() * result.normal.getZ();

                if (velocityAlongNormal < 0) {
                    obj.settings.velocity.setX(obj.settings.velocity.getX() - result.normal.getX() * velocityAlongNormal);
                    obj.settings.velocity.setY(obj.settings.velocity.getY() - result.normal.getY() * velocityAlongNormal);
                    obj.settings.velocity.setZ(obj.settings.velocity.getZ() - result.normal.getZ() * velocityAlongNormal);

                    obj.settings.velocity.setX(obj.settings.velocity.getX() - result.normal.getX() * velocityAlongNormal * combinedRestitution);
                    obj.settings.velocity.setY(obj.settings.velocity.getY() - result.normal.getY() * velocityAlongNormal * combinedRestitution);
                    obj.settings.velocity.setZ(obj.settings.velocity.getZ() - result.normal.getZ() * velocityAlongNormal * combinedRestitution);
                }

                float speed = (float) Math.sqrt(
                        obj.settings.velocity.getX() * obj.settings.velocity.getX() +
                                obj.settings.velocity.getY() * obj.settings.velocity.getY() +
                                obj.settings.velocity.getZ() * obj.settings.velocity.getZ()
                );

                if (speed < MIN_BOUNCE_VELOCITY) {
                    obj.settings.velocity.setX(0);
                    obj.settings.velocity.setY(0);
                    obj.settings.velocity.setZ(0);
                }
            } else {
                Vector3f pos = obj.getPosition();
                pos.setX(pos.getX() + movement.getX());
                pos.setY(pos.getY() + movement.getY());
                pos.setZ(pos.getZ() + movement.getZ());
            }
        }

        for (int i = 0; i < aabbs.size(); i++) {
            AABB boxA = aabbs.get(i);
            GameObject objA = boxA.getGameObject();

            if (objA.settings.anchored) continue;

            for (int j = 0; j < aabbs.size(); j++) {
                if (i == j) continue;

                AABB boxB = aabbs.get(j);

                Vector3f penetration = checkAABBCollision(boxA, boxB);

                if (penetration != null) {
                    Vector3f pos = objA.getPosition();
                    pos.setX(pos.getX() + penetration.getX());
                    pos.setY(pos.getY() + penetration.getY());
                    pos.setZ(pos.getZ() + penetration.getZ());

                    float penetrationLength = (float) Math.sqrt(
                            penetration.getX() * penetration.getX() +
                                    penetration.getY() * penetration.getY() +
                                    penetration.getZ() * penetration.getZ()
                    );

                    if (penetrationLength > 0.0001f) {
                        pos.setX(pos.getX() + (penetration.getX() / penetrationLength) * COLLISION_OFFSET);
                        pos.setY(pos.getY() + (penetration.getY() / penetrationLength) * COLLISION_OFFSET);
                        pos.setZ(pos.getZ() + (penetration.getZ() / penetrationLength) * COLLISION_OFFSET);
                    }
                }
            }
        }

        for (AABB box : aabbs) {
            GameObject obj = box.getGameObject();

            for (Weld weld : obj.welds) {
                weld.p2.settings.position = Vector3f.add(weld.p1.getPosition(), weld.offset);
            }
        }

        for (GameObject obj : objects) {
            obj.tick(deltaTime);
        }
    }

    private Vector3f checkAABBCollision(AABB a, AABB b) {
        Vector3f[] boundsA = a.getWorldCorners();
        Vector3f[] boundsB = b.getWorldCorners();

        Vector3f minA = boundsA[0];
        Vector3f maxA = boundsA[1];
        Vector3f minB = boundsB[0];
        Vector3f maxB = boundsB[1];

        boolean overlapX = minA.getX() <= maxB.getX() && maxA.getX() >= minB.getX();
        boolean overlapY = minA.getY() <= maxB.getY() && maxA.getY() >= minB.getY();
        boolean overlapZ = minA.getZ() <= maxB.getZ() && maxA.getZ() >= minB.getZ();

        if (!overlapX || !overlapY || !overlapZ) {
            return null;
        }

        float overlapXAmount = Math.min(maxA.getX() - minB.getX(), maxB.getX() - minA.getX());
        float overlapYAmount = Math.min(maxA.getY() - minB.getY(), maxB.getY() - minA.getY());
        float overlapZAmount = Math.min(maxA.getZ() - minB.getZ(), maxB.getZ() - minA.getZ());

        float minOverlap = Math.min(Math.min(overlapXAmount, overlapYAmount), overlapZAmount);

        Vector3f penetration = new Vector3f(0, 0, 0);

        if (minOverlap == overlapXAmount) {
            penetration.setX(minA.getX() < minB.getX() ? -overlapXAmount : overlapXAmount);
        } else if (minOverlap == overlapYAmount) {
            penetration.setY(minA.getY() < minB.getY() ? -overlapYAmount : overlapYAmount);
        } else {
            penetration.setZ(minA.getZ() < minB.getZ() ? -overlapZAmount : overlapZAmount);
        }

        return penetration;
    }

    private float rayAABBIntersection(Vector3f origin, Vector3f direction, AABB box) {
        Vector3f[] bounds = box.getWorldCorners();
        Vector3f min = bounds[0];
        Vector3f max = bounds[1];

        float tMin = Float.NEGATIVE_INFINITY;
        float tMax = Float.POSITIVE_INFINITY;

        if (Math.abs(direction.getX()) > 0.0001f) {
            float t1 = (min.getX() - origin.getX()) / direction.getX();
            float t2 = (max.getX() - origin.getX()) / direction.getX();

            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getX() < min.getX() || origin.getX() > max.getX()) {
                return -1;
            }
        }

        if (Math.abs(direction.getY()) > 0.0001f) {
            float t1 = (min.getY() - origin.getY()) / direction.getY();
            float t2 = (max.getY() - origin.getY()) / direction.getY();

            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getY() < min.getY() || origin.getY() > max.getY()) {
                return -1;
            }
        }

        if (Math.abs(direction.getZ()) > 0.0001f) {
            float t1 = (min.getZ() - origin.getZ()) / direction.getZ();
            float t2 = (max.getZ() - origin.getZ()) / direction.getZ();

            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getZ() < min.getZ() || origin.getZ() > max.getZ()) {
                return -1;
            }
        }

        if (tMax < tMin || tMax < 0) {
            return -1;
        }

        return tMin > 0 ? tMin : tMax;
    }

    public void render(DebugRenderer cRenderer) {
        if (renderer == null) {
            renderer = cRenderer;
        }

        Vector4f color = new Vector4f(1, 0, 0, 1);

        for (AABB box : aabbs) {
            Vector3f[] bounds = box.getWorldCorners();
            Vector3f min = bounds[0];
            Vector3f max = bounds[1];

            Vector3f[] corners = new Vector3f[8];
            corners[0] = new Vector3f(min.getX(), min.getY(), min.getZ());
            corners[1] = new Vector3f(max.getX(), min.getY(), min.getZ());
            corners[2] = new Vector3f(max.getX(), max.getY(), min.getZ());
            corners[3] = new Vector3f(min.getX(), max.getY(), min.getZ());
            corners[4] = new Vector3f(min.getX(), min.getY(), max.getZ());
            corners[5] = new Vector3f(max.getX(), min.getY(), max.getZ());
            corners[6] = new Vector3f(max.getX(), max.getY(), max.getZ());
            corners[7] = new Vector3f(min.getX(), max.getY(), max.getZ());

            renderer.drawLine(corners[0], corners[1], color);
            renderer.drawLine(corners[1], corners[2], color);
            renderer.drawLine(corners[2], corners[3], color);
            renderer.drawLine(corners[3], corners[0], color);
            renderer.drawLine(corners[4], corners[5], color);
            renderer.drawLine(corners[5], corners[6], color);
            renderer.drawLine(corners[6], corners[7], color);
            renderer.drawLine(corners[7], corners[4], color);
            renderer.drawLine(corners[0], corners[4], color);
            renderer.drawLine(corners[1], corners[5], color);
            renderer.drawLine(corners[2], corners[6], color);
            renderer.drawLine(corners[3], corners[7], color);
        }

        renderer.render(camera);
    }

    public GameObject Raycast(Vector3f start, Vector3f direction) {
        GameObject closestHit = null;
        float closestDistance = Float.MAX_VALUE;

        float length = (float) Math.sqrt(
                direction.getX() * direction.getX() +
                        direction.getY() * direction.getY() +
                        direction.getZ() * direction.getZ()
        );

        Vector3f normalizedDir = new Vector3f(
                direction.getX() / length,
                direction.getY() / length,
                direction.getZ() / length
        );

        for (AABB box : aabbs) {
            float distance = rayAABBIntersection(start, normalizedDir, box);

            if (distance > 0 && distance < closestDistance) {
                closestDistance = distance;
                closestHit = box.getGameObject();
            }
        }

        return closestHit;
    }

    private class SweepResult {
        boolean hit;
        float time;
        Vector3f normal;
        GameObject hitObject;

        SweepResult() {
            this.hit = false;
            this.time = 1.0f;
            this.normal = new Vector3f(0, 0, 0);
            this.hitObject = null;
        }
    }

    private SweepResult sweepAABB(AABB movingBox, Vector3f movement) {
        SweepResult closestHit = new SweepResult();

        Vector3f[] boundsA = movingBox.getWorldCorners();
        Vector3f minA = boundsA[0];
        Vector3f maxA = boundsA[1];

        for (AABB targetBox : aabbs) {
            if (targetBox == movingBox) continue;

            Vector3f[] boundsB = targetBox.getWorldCorners();
            Vector3f minB = boundsB[0];
            Vector3f maxB = boundsB[1];

            Vector3f minkowskiMin = new Vector3f(
                    minB.getX() - maxA.getX(),
                    minB.getY() - maxA.getY(),
                    minB.getZ() - maxA.getZ()
            );
            Vector3f minkowskiMax = new Vector3f(
                    maxB.getX() - minA.getX(),
                    maxB.getY() - minA.getY(),
                    maxB.getZ() - minA.getZ()
            );

            Vector3f origin = new Vector3f(0, 0, 0);
            float hitTime = rayAABBIntersectionTime(origin, movement, minkowskiMin, minkowskiMax);

            if (hitTime >= 0 && hitTime < closestHit.time) {
                closestHit.hit = true;
                closestHit.time = hitTime;
                closestHit.hitObject = targetBox.getGameObject();

                // Calculate collision normal
                Vector3f hitPoint = new Vector3f(
                        movement.getX() * hitTime,
                        movement.getY() * hitTime,
                        movement.getZ() * hitTime
                );
                closestHit.normal = calculateCollisionNormal(hitPoint, minkowskiMin, minkowskiMax);
            }
        }

        return closestHit;
    }

    private float rayAABBIntersectionTime(Vector3f origin, Vector3f direction, Vector3f min, Vector3f max) {
        float tMin = Float.NEGATIVE_INFINITY;
        float tMax = Float.POSITIVE_INFINITY;

        if (Math.abs(direction.getX()) > 0.0001f) {
            float t1 = (min.getX() - origin.getX()) / direction.getX();
            float t2 = (max.getX() - origin.getX()) / direction.getX();
            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getX() < min.getX() || origin.getX() > max.getX()) {
                return -1;
            }
        }

        if (Math.abs(direction.getY()) > 0.0001f) {
            float t1 = (min.getY() - origin.getY()) / direction.getY();
            float t2 = (max.getY() - origin.getY()) / direction.getY();
            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getY() < min.getY() || origin.getY() > max.getY()) {
                return -1;
            }
        }

        if (Math.abs(direction.getZ()) > 0.0001f) {
            float t1 = (min.getZ() - origin.getZ()) / direction.getZ();
            float t2 = (max.getZ() - origin.getZ()) / direction.getZ();
            tMin = Math.max(tMin, Math.min(t1, t2));
            tMax = Math.min(tMax, Math.max(t1, t2));
        } else {
            if (origin.getZ() < min.getZ() || origin.getZ() > max.getZ()) {
                return -1;
            }
        }

        if (tMax < tMin || tMax < 0) {
            return -1;
        }

        return tMin > 0 ? tMin : tMax;
    }

    private Vector3f calculateCollisionNormal(Vector3f hitPoint, Vector3f min, Vector3f max) {
        Vector3f normal = new Vector3f(0, 1, 0);

        float distToMinX = Math.abs(hitPoint.getX() - min.getX());
        float distToMaxX = Math.abs(hitPoint.getX() - max.getX());
        float distToMinY = Math.abs(hitPoint.getY() - min.getY());
        float distToMaxY = Math.abs(hitPoint.getY() - max.getY());
        float distToMinZ = Math.abs(hitPoint.getZ() - min.getZ());
        float distToMaxZ = Math.abs(hitPoint.getZ() - max.getZ());

        float minDist = Math.min(Math.min(Math.min(distToMinX, distToMaxX),
                        Math.min(distToMinY, distToMaxY)),
                Math.min(distToMinZ, distToMaxZ));

        if (minDist == distToMinX) normal = new Vector3f(-1, 0, 0);
        else if (minDist == distToMaxX) normal = new Vector3f(1, 0, 0);
        else if (minDist == distToMinY) normal = new Vector3f(0, -1, 0);
        else if (minDist == distToMaxY) normal = new Vector3f(0, 1, 0);
        else if (minDist == distToMinZ) normal = new Vector3f(0, 0, -1);
        else if (minDist == distToMaxZ) normal = new Vector3f(0, 0, 1);

        return normal;
    }

    public void weld(GameObject p1, GameObject p2) {
        Weld weld = new Weld(p1, p2);
        p1.welds.add(weld);
    }

    public void weld(GameObject p1, GameObject p2, Vector3f offset) {
        Weld weld = new Weld(p1, p2, offset);
        p1.welds.add(weld);
    }
}

