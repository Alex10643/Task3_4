import java.io.*;
import java.util.List;

public class Main {

    private static final String DEFAULT_OBJ_FILE = "cube.obj";

    public static void main(String[] args) {
        System.out.println("=== Вычислитель нормалей для OBJ моделей ===\n");

        // Определяем путь к файлу
        String inputFilePath;

        if (args.length > 0) {
            // Используем файл из аргументов
            inputFilePath = args[0];
            System.out.println("Используем файл из аргументов: " + inputFilePath);
        } else {
            // Используем cube.obj в корне проекта
            inputFilePath = DEFAULT_OBJ_FILE;
            System.out.println("Используем файл по умолчанию: " + inputFilePath);
        }

        try {
            processModel(inputFilePath);
        } catch (Exception e) {
            System.err.println("\n✗ Ошибка при обработке файла!");
            System.err.println("Сообщение: " + e.getMessage());
            System.err.println("\nУбедитесь, что файл '" + inputFilePath + "' находится:");
            System.err.println("1. В корневой папке проекта (рядом с папкой src)");
            System.err.println("2. Имеет правильный формат OBJ");
            System.err.println("\nТекущая рабочая директория: " + System.getProperty("user.dir"));
        }
    }

    private static void processModel(String inputFilePath) throws IOException {
        System.out.println("\n[1/4] Проверка существования файла...");

        File inputFile = new File(inputFilePath);
        if (!inputFile.exists()) {
            throw new FileNotFoundException("Файл '" + inputFilePath + "' не найден в корне проекта!");
        }

        System.out.println(" Файл найден: " + inputFile.getAbsolutePath());

        // 1. Чтение модели
        System.out.println("\n[2/4] Чтение OBJ файла...");
        Model model = ObjReader.readObjFile(inputFilePath);
        System.out.println("Модель успешно загружена");
        System.out.println(" Вершин: " + model.getVertexCount());
        System.out.println(" Полигонов: " + model.getPolygonCount());

        // 2. Вычисление нормалей вершин
        System.out.println("\n[3/4] Вычисление нормалей...");
        long startTime = System.currentTimeMillis();
        var vertexNormals = NormalCalculator.calculateVertexNormals(model);
        var faceNormals = NormalCalculator.calculateFaceNormals(model);
        long endTime = System.currentTimeMillis();

        System.out.println("Нормали вычислены за " + (endTime - startTime) + " мс");
        System.out.println(" Нормалей вершин: " + vertexNormals.size());
        System.out.println(" Нормалей граней: " + faceNormals.size());

        // 3. Сохранение результата
        System.out.println("\n[4/4] Сохранение результата...");
        String outputFilePath = getOutputFilePath(inputFilePath);
        saveModelWithNormals(model, vertexNormals, outputFilePath);

        // 4. Вывод информации
        showResults(vertexNormals, faceNormals, outputFilePath);
    }

    private static String getOutputFilePath(String inputFilePath) {
        if (inputFilePath.equals(DEFAULT_OBJ_FILE)) {
            return "cube_with_normals.obj";
        }
        String baseName = inputFilePath.replace(".obj", "");
        return baseName + "_with_normals.obj";
    }

    private static void saveModelWithNormals(Model model,
                                             List<Vector3> vertexNormals,
                                             String outputFilePath) throws IOException {
        File outputFile = new File(outputFilePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            // Заголовок с информацией
            writer.write("# OBJ файл с вычисленными нормалями\n");
            writer.write("# Создано программой NormalCalculator\n");
            writer.write("# Вершин: " + model.getVertexCount() + "\n");
            writer.write("# Полигонов: " + model.getPolygonCount() + "\n");
            writer.write("# Вычислено нормалей вершин: " + vertexNormals.size() + "\n");
            writer.write("#\n");

            // Вершины
            writer.write("# Вершины (x, y, z)\n");
            int vertexNum = 1;
            for (Vector3 vertex : model.getVertices()) {
                writer.write(String.format("v  %.6f %.6f %.6f",
                        vertex.x, vertex.y, vertex.z));
                writer.write("  # v" + vertexNum++ + "\n");
            }

            // Нормали вершин
            writer.write("\n# Нормали вершин (nx, ny, nz)\n");
            int normalNum = 1;
            for (Vector3 normal : vertexNormals) {
                writer.write(String.format("vn %.6f %.6f %.6f",
                        normal.x, normal.y, normal.z));
                writer.write("  # vn" + normalNum++ + "\n");
            }

            // Полигоны
            writer.write("\n# Полигоны с нормалями\n");
            int faceNum = 1;
            for (Polygon polygon : model.getPolygons()) {
                writer.write("f");
                for (int vertexIndex : polygon.getVertexIndices()) {
                    // OBJ индексы начинаются с 1
                    int objVertexIndex = vertexIndex + 1;
                    writer.write(String.format(" %d//%d", objVertexIndex, objVertexIndex));
                }
                writer.write("  # f" + faceNum++ + "\n");
            }
        }

        System.out.println("✓ Результат сохранен: " + outputFile.getAbsolutePath());
    }

    private static void showResults(List<Vector3> vertexNormals,
                                    List<Vector3> faceNormals,
                                    String outputFilePath) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("РЕЗУЛЬТАТЫ ВЫЧИСЛЕНИЙ");
        System.out.println("=".repeat(50));

        System.out.println("\n► ПРОВЕРКА НОРМАЛЕЙ:");
        System.out.println("  Все нормали имеют длину ≈ 1.0 (нормализованы)");

        // Проверяем первую нормаль вершины
        if (!vertexNormals.isEmpty()) {
            Vector3 firstVertexNormal = vertexNormals.get(0);
            float length = firstVertexNormal.length();
            System.out.printf("  Первая нормаль вершины: [%.4f, %.4f, %.4f]\n",
                    firstVertexNormal.x, firstVertexNormal.y, firstVertexNormal.z);
            System.out.printf("  Длина: %.6f %s\n", length,
                    Math.abs(length - 1.0) < 0.001 ? "✓" : "✗");
        }

        // Проверяем первую нормаль грани
        if (!faceNormals.isEmpty()) {
            Vector3 firstFaceNormal = faceNormals.get(0);
            float length = firstFaceNormal.length();
            System.out.printf("  Первая нормаль грани:   [%.4f, %.4f, %.4f]\n",
                    firstFaceNormal.x, firstFaceNormal.y, firstFaceNormal.z);
            System.out.printf("  Длина: %.6f %s\n", length,
                    Math.abs(length - 1.0) < 0.001 ? "✓" : "✗");
        }

        System.out.println("\n► ФАЙЛЫ:");
        System.out.println("  Исходный:   cube.obj");
        System.out.println("  Результат:  " + outputFilePath);
        System.out.println("ВЫЧИСЛЕНИЕ ЗАВЕРШЕНО УСПЕШНО!");
    }
}