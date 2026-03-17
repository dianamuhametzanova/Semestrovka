import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class TestDataGenerator {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final Random RANDOM = new Random();

    /**
     * Генерирует несколько файлов с тестовыми данными разного размера
     */
    public void generateTestFiles() {
        // Генерируем 50-100 файлов с размерами от 100 до 10000 символов
        int numFiles = RANDOM.nextInt(50, 101);

        for (int i = 0; i < numFiles; i++) {
            int textLength = RANDOM.nextInt(100, 10001);
            int patternLength = RANDOM.nextInt(3, 20); // паттерн короче текста

            String text = generateString(textLength);
            String pattern = generateString(patternLength);

            // С вероятностью 30% паттерн гарантированно будет в тексте
            if (RANDOM.nextDouble() < 0.3) {
                int insertPos = RANDOM.nextInt(textLength - patternLength);
                pattern = text.substring(insertPos, insertPos + patternLength);
            }

            saveToFile(text, pattern, i);
        }
    }

    /**
     * Генерирует одну строку заданной длины
     */
    public String generateString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * Сохраняет текст и паттерн в файл
     */
    private void saveToFile(String text, String pattern, int fileIndex) {
        String filename = String.format("test_data_%d.txt", fileIndex);

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filename)))) {
            writer.println(pattern); // первая строка - паттерн
            writer.println(text);    // вторая строка - текст
            writer.println(text.length()); // третья строка - длина для удобства
        } catch (IOException e) {
            System.err.println("Ошибка при записи файла " + filename + ": " + e.getMessage());
        }
    }

    /**
     * Создает CSV файл с информацией о всех тестовых наборах
     */
    public void generateTestInfo() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("test_info.csv"))) {
            writer.println("file_index,text_length,pattern_length,pattern_in_text");

            for (int i = 0; i < 75; i++) {
                String filename = String.format("test_data_%d.txt", i);
                // Здесь можно добавить логику для анализа файлов
                writer.println(i + ",unknown,unknown,unknown");
            }
        } catch (IOException e) {
            System.err.println("Ошибка при создании info файла: " + e.getMessage());
        }
    }
}