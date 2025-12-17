import java.util.ArrayList;
import java.util.List;

public class NormalCalculator {

    public static List<Vector3> calculateVertexNormals(Model model) {
        List<Vector3> vertices = model.getVertices();
        List<Vector3> vertexNormals = new ArrayList<>();

        List<Vector3> accumulatedNormals = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            accumulatedNormals.add(new Vector3(0, 0, 0));
        }
        List<Integer> faceCount = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            faceCount.add(0);
        }

        for (Polygon polygon : model.getPolygons()) {
            Vector3 faceNormal = calculateFaceNormal(polygon, vertices);

            for (int vertexIndex : polygon.getVertexIndices()) {
                Vector3 currentAccumulated = accumulatedNormals.get(vertexIndex);
                accumulatedNormals.set(vertexIndex, currentAccumulated.add(faceNormal));
                faceCount.set(vertexIndex, faceCount.get(vertexIndex) + 1);
            }
        }

        for (int i = 0; i < vertices.size(); i++) {
            int count = faceCount.get(i);
            if (count > 0) {
                Vector3 accumulated = accumulatedNormals.get(i);
                Vector3 average = new Vector3(
                        accumulated.x / count,
                        accumulated.y / count,
                        accumulated.z / count
                );
                vertexNormals.add(average.normalize());
            } else {
                // Если вершина не используется в полигонах
                vertexNormals.add(new Vector3(0, 0, 0));
            }
        }

        return vertexNormals;
    }

    public static Vector3 calculateFaceNormal(Polygon polygon, List<Vector3> vertices) {
        List<Integer> vertexIndices = polygon.getVertexIndices();

        if (vertexIndices.size() < 3) {
            return new Vector3(0, 0, 0);
        }


        Vector3 v0 = vertices.get(vertexIndices.get(0));
        Vector3 v1 = vertices.get(vertexIndices.get(1));
        Vector3 v2 = vertices.get(vertexIndices.get(2));

        Vector3 edge1 = v1.subtract(v0);
        Vector3 edge2 = v2.subtract(v0);

        Vector3 normal = edge1.cross(edge2);

        return normal.normalize();
    }

    public static List<Vector3> calculateFaceNormals(Model model) {
        List<Vector3> faceNormals = new ArrayList<>();
        List<Vector3> vertices = model.getVertices();

        for (Polygon polygon : model.getPolygons()) {
            faceNormals.add(calculateFaceNormal(polygon, vertices));
        }

        return faceNormals;
    }
}