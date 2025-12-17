// NormalCalculatorTest.java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class NormalCalculatorTest {

    private Model testModel;
    private List<Vector3> vertices;

    @BeforeEach
    public void setUp() {
        testModel = new Model();
        vertices = new ArrayList<>();
    }

    @Test
    public void testCalculateFaceNormal_Triangle() {
        // Создаем треугольник в плоскости XY
        vertices.add(new Vector3(0, 0, 0));   // v0
        vertices.add(new Vector3(1, 0, 0));   // v1
        vertices.add(new Vector3(0, 1, 0));   // v2

        Polygon triangle = new Polygon();
        triangle.addVertex(0);
        triangle.addVertex(1);
        triangle.addVertex(2);

        Vector3 normal = NormalCalculator.calculateFaceNormal(triangle, vertices);

        // Ожидаем нормаль (0, 0, 1) - перпендикулярна плоскости XY
        assertEquals(0, normal.x, 0.001);
        assertEquals(0, normal.y, 0.001);
        assertEquals(1, normal.z, 0.001);
        assertEquals(1.0, normal.length(), 0.001); // Нормаль должна быть нормализована
    }

    @Test
    public void testCalculateFaceNormal_DegenerateTriangle() {
        // Вырожденный треугольник (все точки на одной линии)
        vertices.add(new Vector3(0, 0, 0));
        vertices.add(new Vector3(1, 0, 0));
        vertices.add(new Vector3(2, 0, 0)); // На той же линии

        Polygon degenerate = new Polygon();
        degenerate.addVertex(0);
        degenerate.addVertex(1);
        degenerate.addVertex(2);

        Vector3 normal = NormalCalculator.calculateFaceNormal(degenerate, vertices);

        // Для вырожденного треугольника нормаль должна быть (0, 0, 0)
        assertEquals(0, normal.x, 0.001);
        assertEquals(0, normal.y, 0.001);
        assertEquals(0, normal.z, 0.001);
    }

    @Test
    public void testCalculateFaceNormal_TooFewVertices() {
        // Полигон с менее чем 3 вершинами
        vertices.add(new Vector3(0, 0, 0));
        vertices.add(new Vector3(1, 0, 0));

        Polygon line = new Polygon();
        line.addVertex(0);
        line.addVertex(1);

        Vector3 normal = NormalCalculator.calculateFaceNormal(line, vertices);

        assertEquals(0, normal.x, 0.001);
        assertEquals(0, normal.y, 0.001);
        assertEquals(0, normal.z, 0.001);
    }

    @Test
    public void testCalculateFaceNormals_Model() {
        // Создаем простую модель с одним треугольником
        Model model = new Model();
        model.addVertex(new Vector3(0, 0, 0));
        model.addVertex(new Vector3(1, 0, 0));
        model.addVertex(new Vector3(0, 1, 0));

        Polygon triangle = new Polygon();
        triangle.addVertex(0);
        triangle.addVertex(1);
        triangle.addVertex(2);
        model.addPolygon(triangle);

        List<Vector3> faceNormals = NormalCalculator.calculateFaceNormals(model);

        assertEquals(1, faceNormals.size());
        assertEquals(0, faceNormals.get(0).x, 0.001);
        assertEquals(0, faceNormals.get(0).y, 0.001);
        assertEquals(1, faceNormals.get(0).z, 0.001);
    }

    @Test
    public void testCalculateVertexNormals_SingleTriangle() {
        // Модель с одним треугольником
        Model model = new Model();
        model.addVertex(new Vector3(0, 0, 0));
        model.addVertex(new Vector3(1, 0, 0));
        model.addVertex(new Vector3(0, 1, 0));

        Polygon triangle = new Polygon();
        triangle.addVertex(0);
        triangle.addVertex(1);
        triangle.addVertex(2);
        model.addPolygon(triangle);

        List<Vector3> vertexNormals = NormalCalculator.calculateVertexNormals(model);

        assertEquals(3, vertexNormals.size());
        // Все вершины одного треугольника имеют одинаковую нормаль
        for (Vector3 normal : vertexNormals) {
            assertEquals(0, normal.x, 0.001);
            assertEquals(0, normal.y, 0.001);
            assertEquals(1, normal.z, 0.001);
            assertEquals(1.0, normal.length(), 0.001);
        }
    }

    @Test
    public void testCalculateVertexNormals_EmptyModel() {
        Model emptyModel = new Model();

        List<Vector3> vertexNormals = NormalCalculator.calculateVertexNormals(emptyModel);

        assertTrue(vertexNormals.isEmpty());
    }

    @Test
    public void testCalculateVertexNormals_UnusedVertices() {
        // Вершины, которые не используются в полигонах
        Model model = new Model();
        model.addVertex(new Vector3(0, 0, 0));  // Используется
        model.addVertex(new Vector3(1, 0, 0));  // Используется
        model.addVertex(new Vector3(0, 1, 0));  // Используется
        model.addVertex(new Vector3(5, 5, 5));  // НЕ используется

        Polygon triangle = new Polygon();
        triangle.addVertex(0);
        triangle.addVertex(1);
        triangle.addVertex(2);
        model.addPolygon(triangle);

        List<Vector3> vertexNormals = NormalCalculator.calculateVertexNormals(model);

        assertEquals(4, vertexNormals.size());
        // Вершины 0,1,2 используются - нормали должны быть нормализованы
        assertEquals(1.0, vertexNormals.get(0).length(), 0.001);
        assertEquals(1.0, vertexNormals.get(1).length(), 0.001);
        assertEquals(1.0, vertexNormals.get(2).length(), 0.001);
        // Вершина 3 не используется - ее нормаль должна быть (0,0,0)
        assertEquals(0.0, vertexNormals.get(3).length(), 0.001);
    }

    @Test
    public void testCalculateVertexNormals_MultipleTrianglesSharingVertex() {
        // Два треугольника, разделяющие одну вершину
        Model model = new Model();

        // Вершины
        model.addVertex(new Vector3(0, 0, 0));  // v0 - общая вершина
        model.addVertex(new Vector3(1, 0, 0));  // v1
        model.addVertex(new Vector3(0, 1, 0));  // v2
        model.addVertex(new Vector3(-1, 0, 0)); // v3

        // Первый треугольник (v0, v1, v2)
        Polygon triangle1 = new Polygon();
        triangle1.addVertex(0);
        triangle1.addVertex(1);
        triangle1.addVertex(2);
        model.addPolygon(triangle1);

        // Второй треугольник (v0, v2, v3)
        Polygon triangle2 = new Polygon();
        triangle2.addVertex(0);
        triangle2.addVertex(2);
        triangle2.addVertex(3);
        model.addPolygon(triangle2);

        List<Vector3> vertexNormals = NormalCalculator.calculateVertexNormals(model);

        assertEquals(4, vertexNormals.size());
        // Все нормали должны быть нормализованы
        for (int i = 0; i < 4; i++) {
            assertEquals(1.0, vertexNormals.get(i).length(), 0.001);
        }
    }
}