import java.util.HashMap;
import java.util.Map;

public class BoyerMooreSearch {

    // Таблица смещений для плохого символа
    private Map<Character, Integer> badCharShift;
    // Таблица смещений для хорошего суффикса
    private int[] goodSuffixShift;
    private int comparisons; // счетчик сравнений/итераций
    private String pattern;
    private int m; // длина паттерна

    public BoyerMooreSearch(String pattern) {
        this.pattern = pattern;
        this.m = pattern.length();
        this.badCharShift = new HashMap<>();
        this.comparisons = 0;
        preprocessBadCharacter();
        preprocessGoodSuffix();
    }

    /**
     * Предварительная обработка: создание таблицы смещений для плохих символов
     * Сложность: O(m + |Σ|) где m - длина паттерна, Σ - алфавит
     */
    private void preprocessBadCharacter() {
        // По умолчанию все символы смещаются на длину паттерна
        for (int i = 0; i < m - 1; i++) {
            badCharShift.put(pattern.charAt(i), m - 1 - i);
        }
    }

    /**
     * Предварительная обработка для эвристики хорошего суффикса
     * Сложность: O(m)
     */
    private void preprocessGoodSuffix() {
        goodSuffixShift = new int[m];
        int[] borderPos = new int[m + 1];

        // Инициализация
        for (int i = 0; i < m; i++) {
            goodSuffixShift[i] = m;
        }

        // Случай 1: суффикс встречается в паттерне
        int i = m;
        int j = m + 1;
        borderPos[i] = j;

        while (i > 0) {
            while (j <= m && pattern.charAt(i - 1) != pattern.charAt(j - 1)) {
                if (goodSuffixShift[j - 1] == m) {
                    goodSuffixShift[j - 1] = j - i;
                }
                j = borderPos[j];
            }
            i--;
            j--;
            borderPos[i] = j;
        }

        // Случай 2: префикс паттерна является суффиксом
        j = borderPos[0];
        for (i = 0; i < m; i++) {
            if (goodSuffixShift[i] == m) {
                goodSuffixShift[i] = j;
            }
            if (i == j) {
                j = borderPos[j];
            }
        }
    }

    /**
     * Поиск подстроки в тексте (полная версия с двумя эвристиками)
     * @param text текст для поиска
     * @return позиция первого вхождения или -1 если не найдено
     */
    public int search(String text) {
        comparisons = 0; // сброс счетчика
        int n = text.length();

        if (m == 0) return 0;
        if (n < m) return -1;

        int shift = 0; // смещение паттерна относительно текста

        while (shift <= n - m) {
            int j = m - 1; // индекс в паттерне (начинаем с конца)

            // Сравниваем символы справа налево
            while (j >= 0 && pattern.charAt(j) == text.charAt(shift + j)) {
                comparisons++;
                j--;
            }

            if (j < 0) {
                // Паттерн найден
                comparisons++; // учет последнего сравнения
                return shift;
            } else {
                comparisons++; // учет сравнения, на котором произошло несовпадение

                // Эвристика плохого символа
                char badChar = text.charAt(shift + j);
                int badCharShiftValue = badCharShift.getOrDefault(badChar, m);
                int shiftByBadChar = badCharShiftValue - (m - 1 - j);

                // Эвристика хорошего суффикса
                int shiftByGoodSuffix = goodSuffixShift[j];

                // Используем максимальное смещение из двух эвристик
                shift += Math.max(1, Math.max(shiftByBadChar, shiftByGoodSuffix));
            }
        }

        return -1; // паттерн не найден
    }

    public int getComparisons() {
        return comparisons;
    }
}