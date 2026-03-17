import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class AlgorithmTester {

    private static class TestResult {
        int textLength;
        int patternLength;
        long timeNanos;
        int comparisons;
        int position;
        boolean found;

        public TestResult(int textLength, int patternLength, long timeNanos,
                          int comparisons, int position, boolean found) {
            this.textLength = textLength;
            this.patternLength = patternLength;
            this.timeNanos = timeNanos;
            this.comparisons = comparisons;
            this.position = position;
            this.found = found;
        }
    }

    /**
     * Запускает тестирование на всех сгенерированных файлах
     */
    public void runTests() {
        List<TestResult> results = new ArrayList<>();

        System.out.println("Тестирование полного алгоритма Бойера-Мура...");
        for (int i = 0; i < 100; i++) {
            TestData data = readTestFile(String.format("test_data_%d.txt", i));
            if (data != null) {
                TestResult result = testBoyerMoore(data.text, data.pattern);
                results.add(result);
                System.out.printf("Файл %d: длина текста=%d, время=%d нс, сравнений=%d%n",
                        i, result.textLength, result.timeNanos, result.comparisons);
            }
        }

        // Сохраняем результаты в CSV
        saveResultsToCSV(results, "boyer_moore_full_results.csv");
    }

    /**
     * Тестирует полный алгоритм Бойера-Мура
     */
    private TestResult testBoyerMoore(String text, String pattern) {
        BoyerMooreSearch searcher = new BoyerMooreSearch(pattern);

        // Измеряем время только алгоритма (без учета чтения файла)
        long startTime = System.nanoTime();
        int position = searcher.search(text);
        long endTime = System.nanoTime();

        return new TestResult(
                text.length(),
                pattern.length(),
                endTime - startTime,
                searcher.getComparisons(),
                position,
                position != -1
        );
    }

    /**
     * Читает тестовые данные из файла
     */
    private TestData readTestFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String pattern = reader.readLine();
            String text = reader.readLine();
            return new TestData(text, pattern);
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла " + filename + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Сохраняет результаты в CSV файл
     */
    private void saveResultsToCSV(List<TestResult> results, String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            writer.println("text_length,pattern_length,time_nanos,comparisons,found,position");

            for (TestResult result : results) {
                writer.printf("%d,%d,%d,%d,%b,%d%n",
                        result.textLength,
                        result.patternLength,
                        result.timeNanos,
                        result.comparisons,
                        result.found,
                        result.position
                );
            }

            System.out.println("Результаты сохранены в файл: " + filename);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении результатов: " + e.getMessage());
        }
    }

    /**
     * Вспомогательный класс для хранения тестовых данных
     */
    private static class TestData {
        String text;
        String pattern;

        TestData(String text, String pattern) {
            this.text = text;
            this.pattern = pattern;
        }
    }

    public static void main(String[] args) {
        // Сначала генерируем тестовые данные
        TestDataGenerator generator = new TestDataGenerator();
        generator.generateTestFiles();

        // Затем запускаем тестирование
        AlgorithmTester tester = new AlgorithmTester();
        tester.runTests();
    }
}