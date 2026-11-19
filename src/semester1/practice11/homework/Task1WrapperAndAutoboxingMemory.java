package semester1.practice11.homework;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Task1WrapperAndAutoboxingMemory {

    public static void main(String[] args) {
        System.out.println("================ ДОСЛІДЖЕННЯ WRAPPER CLASSES ТА INTEGER CACHE ================");
        System.out.println("[1. ЕКСПЕРИМЕНТ: INTEGER CACHE [-128..127] (== проти .equals())]:");
        inspectIntegerCache(new int[]{-128, -50, 0, 127, 128, 500, 2026});
        System.out.println();

        System.out.println("[2. AUTOBOXING / UNBOXING ПІД КАПОТОМ ТА ЗАХИСТ ВІД NULL]:");
        demonstrateAutoboxingUnderTheHood();
        System.out.println();

        System.out.println("[3. ПАРСИНГ РЯДКІВ (Integer.parseInt) ТА ЕКСТРЕМУМИ (MAX_VALUE / MIN_VALUE)]:");
        System.out.println("  Початкові межі пошуку: min = " + Integer.MAX_VALUE
                + " (MAX_VALUE), max = " + Integer.MIN_VALUE + " (MIN_VALUE)");
        String[] rawPackets = {"  145 ", "-30", "ERR_404", "980", "", null, "2147483647", "-85"};
        List<Integer> validData = parseTelemetryStream(rawPackets);
        System.out.println("  Успішно розпізнаний список Integer: " + validData);
        printExtremesAndStats(validData);
        System.out.println("==============================================================================");
    }

    private static String padLeft(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = " " + result;
        }
        return result;
    }

    private static String padRight(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = result + " ";
        }
        return result;
    }

    public static void inspectIntegerCache(int[] testValues) {
        for (int val : testValues) {
            Integer first = Integer.valueOf(val);
            Integer second = Integer.valueOf(val);

            boolean sameReference = (first == second);
            boolean sameValue = first.equals(second);

            String source = "Новий об'єкт у Heap!";
            if (sameReference) {
                source = "IntegerCache";
            }

            System.out.println("  Значення: " + padLeft(String.valueOf(val), 5)
                    + " | (a == b): " + padRight(String.valueOf(sameReference), 5)
                    + " | a.equals(b): " + padRight(String.valueOf(sameValue), 5)
                    + " | Джерело: " + source);
        }
    }

    public static void demonstrateAutoboxingUnderTheHood() {
        Integer explicitInt = Integer.valueOf(42);
        int explicitIntBack = explicitInt.intValue();
        System.out.println("  Явне пакування: Integer.valueOf(42) -> " + explicitInt
                + " | Розпакування: .intValue() -> " + explicitIntBack);

        Integer implicitInt = 42;
        int implicitIntBack = implicitInt;
        System.out.println("  Неявне пакування: Integer implicit = 42 -> " + implicitInt
                + " | Розпакування: int back = implicit -> " + implicitIntBack
                + " | Те саме, що явний виклик: " + implicitInt.equals(explicitInt));

        Double explicitDouble = Double.valueOf(3.14);
        double explicitDoubleBack = explicitDouble.doubleValue();
        System.out.println("  Явне пакування: Double.valueOf(3.14) -> " + explicitDouble
                + " | Розпакування: .doubleValue() -> " + explicitDoubleBack);

        Boolean explicitBoolean = Boolean.valueOf(true);
        boolean explicitBooleanBack = explicitBoolean.booleanValue();
        System.out.println("  Явне пакування: Boolean.valueOf(true) -> " + explicitBoolean
                + " | Розпакування: .booleanValue() -> " + explicitBooleanBack);

        List<Integer> sensors = new ArrayList<>(Arrays.asList(45, null, -12, 88, null, 102));
        System.out.println("  Вхідний список із датчиків (з null): " + sensors);

        int sum = 0;
        String nullIndexes = "";
        for (int i = 0; i < sensors.size(); i++) {
            Integer value = sensors.get(i);
            if (value == null) {
                if (nullIndexes.isEmpty()) {
                    nullIndexes = String.valueOf(i);
                } else {
                    nullIndexes = nullIndexes + " та " + i;
                }
                continue;
            }
            sum += value.intValue();
        }
        System.out.println("  ⚠️ Пропущено null-елемент на індексі " + nullIndexes
                + " (запобігання NullPointerException при intValue()!)");
        System.out.println("  Сума валідних розпакованих елементів: " + sum);
    }

    public static List<Integer> parseTelemetryStream(String[] rawPackets) {
        List<Integer> result = new ArrayList<>();
        for (String packet : rawPackets) {
            if (packet == null || packet.trim().isEmpty()) {
                System.out.println("  ❌ Порожній або null-пакет відхилено");
                continue;
            }
            String cleaned = packet.trim();
            try {
                int number = Integer.parseInt(cleaned);
                result.add(number);
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Пакет '" + cleaned + "' відхилено (NumberFormatException)");
            }
        }
        return result;
    }

    public static void printExtremesAndStats(List<Integer> validData) {
        if (validData.isEmpty()) {
            System.out.println("  Список порожній, екстремуми не знайдено");
            return;
        }

        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        long sum = 0;
        for (Integer value : validData) {
            int number = value.intValue();
            if (number < min) {
                min = number;
            }
            if (number > max) {
                max = number;
            }
            sum += number;
        }
        System.out.println("  Знайдений мінімум: " + min + " | Знайдений максимум: " + max);

        int valueToRemove = -30;
        List<Integer> copyByValue = new ArrayList<>(validData);
        copyByValue.remove(Integer.valueOf(valueToRemove));
        System.out.println("  Після remove(Integer.valueOf(" + valueToRemove + ")) (за значенням): " + copyByValue);

        List<Integer> copyByIndex = new ArrayList<>(validData);
        copyByIndex.remove(0);
        System.out.println("  Для порівняння remove(0) (за індексом) видалив перший елемент: " + copyByIndex);

        System.out.println("  Сума елементів (long, щоб не було переповнення int): " + sum);
    }
}
