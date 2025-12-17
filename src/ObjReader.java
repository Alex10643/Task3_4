// ObjReader.java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ObjReader {

    public static Model readObjFile(String filePath) throws IOException {
        Model model = new Model();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] tokens = line.split("\\s+");
                if (tokens.length == 0) continue;

                switch (tokens[0]) {
                    case "v":
                        parseVertex(tokens, model);
                        break;
                    case "f":
                        parseFace(tokens, model);
                        break;
                    case "vn":
                        break;
                }
            }
        }

        return model;
    }

    private static void parseVertex(String[] tokens, Model model) {
        if (tokens.length < 4) {
            throw new IllegalArgumentException("Неверный формат вершины: " + String.join(" ", tokens));
        }

        try {
            float x = Float.parseFloat(tokens[1]);
            float y = Float.parseFloat(tokens[2]);
            float z = Float.parseFloat(tokens[3]);
            model.addVertex(new Vector3(x, y, z));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Неверные координаты вершины: " + String.join(" ", tokens));
        }
    }

    private static void parseFace(String[] tokens, Model model) {
        if (tokens.length < 4) {
            throw new IllegalArgumentException("Неверный формат грани: " + String.join(" ", tokens));
        }

        Polygon polygon = new Polygon();

        for (int i = 1; i < tokens.length; i++) {
            String vertexToken = tokens[i];

            String[] indices = vertexToken.split("/");

            try {
                int vertexIndex = Integer.parseInt(indices[0]);

                polygon.addVertex(vertexIndex - 1);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Неверный индекс вершины: " + vertexToken);
            }
        }

        model.addPolygon(polygon);
    }
}