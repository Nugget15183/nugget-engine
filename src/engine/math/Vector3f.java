package engine.math;

import engine.utils.MathUtil;

public class Vector3f {
	public float x, y, z;
	
	public Vector3f(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}
	
	public void set(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

    public void add(Vector3f vector) {
        x += vector.x;
        y += vector.y;
        z += vector.z;
    }

    public void subtract(Vector3f vector) {
        x -= vector.x;
        y -= vector.y;
        z -= vector.z;
    }

    public void mul(float t) {
        x *= t;
        y *= t;
        z *= t;
    }

    public void mul(Vector3f vector) {
        x *= vector.x;
        y *= vector.y;
        z *= vector.z;
    }

	public static Vector3f add(Vector3f vector1, Vector3f vector2) {
		return new Vector3f(vector1.x + vector2.x, vector1.y + vector2.y, vector1.z + vector2.z);
	}
	
	public static Vector3f subtract(Vector3f vector1, Vector3f vector2) {
		return new Vector3f(vector1.x - vector2.x, vector1.y - vector2.y, vector1.z - vector2.z);
	}
	
	public static Vector3f multiply(Vector3f vector1, Vector3f vector2) {
		return new Vector3f(vector1.x * vector2.x, vector1.y * vector2.y, vector1.z * vector2.z);
	}

	public static Vector3f multiply(Vector3f vector1, float t) {
		return new Vector3f(vector1.x * t, vector1.y * t, vector1.z * t);
	}

	public static Vector3f divide(Vector3f vector1, Vector3f vector2) {
		return new Vector3f(vector1.x / vector2.x, vector1.y / vector2.y, vector1.z / vector2.z);
	}
	
	public static float length(Vector3f vector) {
		return (float) Math.sqrt(vector.x * vector.x + vector.y * vector.y + vector.z * vector.z);
	}
	
	public static Vector3f normalize(Vector3f vector) {
		float len = Vector3f.length(vector);
		return Vector3f.divide(vector, new Vector3f(len, len, len));
	}
	
	public static float dot(Vector3f vector1, Vector3f vector2) {
		return vector1.x * vector2.x + vector1.y * vector2.y + vector1.z * vector2.z;
	}

	public static float Magnitude(Vector3f vector) {
		return (float) Math.sqrt(vector.x * vector.x + vector.y * vector.y + vector.z * vector.z);
	}

    public static Vector3f lerp(Vector3f vector1, Vector3f vector2, float t) {
        Vector3f ret = new Vector3f(
                MathUtil.lerp(vector1.x, vector2.x, t),
                MathUtil.lerp(vector1.y, vector2.y, t),
                MathUtil.lerp(vector1.z, vector2.z, t)
        );

        return ret;
    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Float.floatToIntBits(x);
		result = prime * result + Float.floatToIntBits(y);
		result = prime * result + Float.floatToIntBits(z);
		return result;
	}

	public static Vector3f cross( Vector3f vector1, Vector3f vector2 ){
		return new Vector3f(
				vector1.y * vector2.z - vector1.z * vector2.y,
				vector1.z * vector2.x - vector1.x * vector2.z,
				vector1.x * vector2.y - vector1.y * vector2.x );
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Vector3f other = (Vector3f) obj;
		if (Float.floatToIntBits(x) != Float.floatToIntBits(other.x))
			return false;
		if (Float.floatToIntBits(y) != Float.floatToIntBits(other.y))
			return false;
		if (Float.floatToIntBits(z) != Float.floatToIntBits(other.z))
			return false;
		return true;
	}

	public float getX() {
		return x;
	}

	public void setX(float x) {
		this.x = x;
	}

	public float getY() {
		return y;
	}

	public void setY(float y) {
		this.y = y;
	}

	public float getZ() {
		return z;
	}

	public void setZ(float z) {
		this.z = z;
	}
}