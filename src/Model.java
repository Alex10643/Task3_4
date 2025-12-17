import java.util.ArrayList;
import java.util.List;

public class Model {
    private List<Vector3> vertices;
    private List<Vector3> normals;
    private List<Polygon> polygons;

    public Model() {
        vertices = new ArrayList<>();
        normals = new ArrayList<>();
        polygons = new ArrayList<>();
    }

    public void addVertex(Vector3 vertex) {
        vertices.add(vertex);
    }

    public void addNormal(Vector3 normal) {
        normals.add(normal);
    }

    public void addPolygon(Polygon polygon) {
        polygons.add(polygon);
    }

    public List<Vector3> getVertices() {
        return vertices;
    }

    public List<Vector3> getNormals() {
        return normals;
    }

    public List<Polygon> getPolygons() {
        return polygons;
    }

    public void setNormals(List<Vector3> normals) {
        this.normals = normals;
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getPolygonCount() {
        return polygons.size();
    }
}