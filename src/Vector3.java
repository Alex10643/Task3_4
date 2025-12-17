public class Vector3 {
    public float x;
    public float y;
    public float z;

    public Vector3(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public Vector3 normalize() {
        float len = length();
        if (len == 0) {
            return new Vector3(0, 0, 0);
        }
        return new Vector3(x / len, y / len, z / len);
    }

    public Vector3 subtract(Vector3 other) {
        return new Vector3(x - other.x, y - other.y, z - other.z);
    }

    public Vector3 cross(Vector3 other) {
        float crossX = y * other.z - z * other.y;
        float crossY = z * other.x - x * other.z;
        float crossZ = x * other.y - y * other.x;
        return new Vector3(crossX, crossY, crossZ);
    }

    public Vector3 add(Vector3 other) {
        return new Vector3(x + other.x, y + other.y, z + other.z);
    }

    @Override
    public String toString() {
        return String.format("%.6f %.6f %.6f", x, y, z);
    }
}