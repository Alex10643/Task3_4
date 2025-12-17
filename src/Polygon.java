import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private List<Integer> vertexIndices;

    public Polygon() {
        vertexIndices = new ArrayList<>();
    }

    public void addVertex(int vertexIndex) {
        vertexIndices.add(vertexIndex);
    }

    public List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    public int getVertexCount() {
        return vertexIndices.size();
    }
}