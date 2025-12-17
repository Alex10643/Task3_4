import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class Vector3Test {

    @Test
    public void testLength() {
        Vector3 v = new Vector3(3, 4, 0);
        assertEquals(5.0, v.length(), 0.001);
    }

    @Test
    public void testNormalize() {
        Vector3 v = new Vector3(3, 0, 0);
        Vector3 normalized = v.normalize();

        assertEquals(1.0, normalized.x, 0.001);
        assertEquals(0.0, normalized.y, 0.001);
        assertEquals(0.0, normalized.z, 0.001);
        assertEquals(1.0, normalized.length(), 0.001);
    }

    @Test
    public void testNormalize_ZeroVector() {
        Vector3 zero = new Vector3(0, 0, 0);
        Vector3 normalized = zero.normalize();

        // Нормализация нулевого вектора должна вернуть нулевой вектор
        assertEquals(0, normalized.x, 0.001);
        assertEquals(0, normalized.y, 0.001);
        assertEquals(0, normalized.z, 0.001);
    }

    @Test
    public void testCrossProduct() {
        Vector3 v1 = new Vector3(1, 0, 0);
        Vector3 v2 = new Vector3(0, 1, 0);
        Vector3 cross = v1.cross(v2);

        // (1,0,0) × (0,1,0) = (0,0,1)
        assertEquals(0, cross.x, 0.001);
        assertEquals(0, cross.y, 0.001);
        assertEquals(1, cross.z, 0.001);
    }

    @Test
    public void testCrossProduct_Orthogonal() {
        Vector3 v1 = new Vector3(2, 3, 4);
        Vector3 v2 = new Vector3(5, 6, 7);
        Vector3 cross = v1.cross(v2);

        // Векторное произведение должно быть перпендикулярно обоим векторам
        float dot1 = v1.x * cross.x + v1.y * cross.y + v1.z * cross.z;
        float dot2 = v2.x * cross.x + v2.y * cross.y + v2.z * cross.z;

        assertEquals(0, dot1, 0.001);
        assertEquals(0, dot2, 0.001);
    }

    @Test
    public void testSubtract() {
        Vector3 v1 = new Vector3(5, 4, 3);
        Vector3 v2 = new Vector3(1, 2, 3);
        Vector3 result = v1.subtract(v2);

        assertEquals(4, result.x, 0.001);
        assertEquals(2, result.y, 0.001);
        assertEquals(0, result.z, 0.001);
    }

    @Test
    public void testAdd() {
        Vector3 v1 = new Vector3(1, 2, 3);
        Vector3 v2 = new Vector3(4, 5, 6);
        Vector3 result = v1.add(v2);

        assertEquals(5, result.x, 0.001);
        assertEquals(7, result.y, 0.001);
        assertEquals(9, result.z, 0.001);
    }
}