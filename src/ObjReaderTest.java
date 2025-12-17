import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class ObjReaderTest {

    @TempDir
    Path tempDir;

    @Test
    public void testReadObjFile_ValidCube() throws IOException {
        // Создаем временный OBJ файл
        String objContent = """
            # Простой куб
            v -1.0 -1.0 -1.0
            v  1.0 -1.0 -1.0
            v  1.0  1.0 -1.0
            v -1.0  1.0 -1.0
            
            f 1 2 3
            f 1 3 4
            """;

        File tempFile = tempDir.resolve("test.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        // Читаем файл
        Model model = ObjReader.readObjFile(tempFile.getAbsolutePath());

        // Проверяем результаты
        assertEquals(4, model.getVertexCount());
        assertEquals(2, model.getPolygonCount());

        // Проверяем первую вершину
        Vector3 firstVertex = model.getVertices().get(0);
        assertEquals(-1.0, firstVertex.x, 0.001);
        assertEquals(-1.0, firstVertex.y, 0.001);
        assertEquals(-1.0, firstVertex.z, 0.001);

        // Проверяем первый полигон
        Polygon firstPolygon = model.getPolygons().get(0);
        assertEquals(3, firstPolygon.getVertexCount());
        assertEquals(0, firstPolygon.getVertexIndices().get(0)); // OBJ индекс 1 -> массив индекс 0
        assertEquals(1, firstPolygon.getVertexIndices().get(1));
        assertEquals(2, firstPolygon.getVertexIndices().get(2));
    }

    @Test
    public void testReadObjFile_WithCommentsAndEmptyLines() throws IOException {
        String objContent = """
            # Комментарий 1
            
            # Вершины
            v 0 0 0
            
            # Ещё комментарий
            
            v 1 0 0
            v 0 1 0
            
            # Полигоны
            
            f 1 2 3
            """;

        File tempFile = tempDir.resolve("test2.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        Model model = ObjReader.readObjFile(tempFile.getAbsolutePath());

        assertEquals(3, model.getVertexCount());
        assertEquals(1, model.getPolygonCount());
    }

    @Test
    public void testReadObjFile_InvalidVertexFormat() throws IOException {
        String objContent = "v 1.0 2.0"; // Не хватает z-координаты

        File tempFile = tempDir.resolve("invalid.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        assertThrows(IllegalArgumentException.class, () -> {
            ObjReader.readObjFile(tempFile.getAbsolutePath());
        });
    }

    @Test
    public void testReadObjFile_InvalidFaceFormat() throws IOException {
        String objContent = """
            v 0 0 0
            v 1 0 0
            f 1    # Не хватает вершин для полигона
            """;

        File tempFile = tempDir.resolve("invalid_face.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        assertThrows(IllegalArgumentException.class, () -> {
            ObjReader.readObjFile(tempFile.getAbsolutePath());
        });
    }

    @Test
    public void testReadObjFile_InvalidNumberFormat() throws IOException {
        String objContent = "v 1.0 abc 3.0"; // Некорректное число

        File tempFile = tempDir.resolve("invalid_number.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        assertThrows(IllegalArgumentException.class, () -> {
            ObjReader.readObjFile(tempFile.getAbsolutePath());
        });
    }

    @Test
    public void testReadObjFile_ComplexFaceIndices() throws IOException {
        // OBJ поддерживает форматы: v, v/vt, v/vt/vn, v//vn
        String objContent = """
            v 0 0 0
            v 1 0 0
            v 0 1 0
            f 1//1 2//2 3//3
            """;

        File tempFile = tempDir.resolve("complex.obj").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(objContent);
        }

        Model model = ObjReader.readObjFile(tempFile.getAbsolutePath());

        assertEquals(3, model.getVertexCount());
        assertEquals(1, model.getPolygonCount());

        // Должны быть проигнорированы нормали после //
        Polygon polygon = model.getPolygons().get(0);
        assertEquals(3, polygon.getVertexCount());
        assertEquals(0, polygon.getVertexIndices().get(0));
        assertEquals(1, polygon.getVertexIndices().get(1));
        assertEquals(2, polygon.getVertexIndices().get(2));
    }
}