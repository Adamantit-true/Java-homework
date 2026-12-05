package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

public class Task1TaskPriorityBoard {

    private static final EnumMap<Priority, ArrayList<String>> board = new EnumMap<>(Priority.class);

    private static String pad(String text, int width) {
        while (text.length() < width) {
            text = text + " ";
        }
        return text;
    }

    public static void addTask(Priority priority, String task) {
        ArrayList<String> list = board.get(priority);
        if (list == null) {
            list = new ArrayList<>();
            board.put(priority, list);
        }
        list.add(task);
    }

    public static int getTasksCount(Priority priority) {
        return board.getOrDefault(priority, new ArrayList<>()).size();
    }

    public static int removeCompletedTasks(EnumMap<Priority, ArrayList<String>> board) {
        int removed = 0;
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            ArrayList<String> tasks = entry.getValue();
            Iterator<String> it = tasks.iterator();
            while (it.hasNext()) {
                String task = it.next();
                if (task.contains("[DONE]")) {
                    it.remove();
                    removed++;
                    System.out.println("  🗑️ " + pad("[" + entry.getKey() + "]", 10)
                            + " Видалено через Iterator.remove(): " + task);
                }
            }
        }
        return removed;
    }

    public static void printBoard() {
        for (Priority p : board.keySet()) {
            System.out.println("  " + pad("[" + p + "]", 10) + " (" + getTasksCount(p) + " шт.): " + board.get(p));
        }
    }

    public static int getTotalCount() {
        int total = 0;
        for (Priority p : Priority.values()) {
            total = total + getTasksCount(p);
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println("================ ДОШКА ПРІОРИТЕТІВ ЗАДАЧ (ENUMMAP + ITERATOR) ================");

        addTask(Priority.LOW, "Оновити README проєкту");
        addTask(Priority.LOW, "Очистити старі логи [DONE]");
        addTask(Priority.MEDIUM, "Додати unit-тести для сервісу");
        addTask(Priority.MEDIUM, "Налаштувати GitHub Actions [DONE]");
        addTask(Priority.HIGH, "Оптимізувати SQL-запит");
        addTask(Priority.HIGH, "Виправити баг авторизації [DONE]");
        addTask(Priority.CRITICAL, "Усунути витік пам'яті на проді");
        addTask(Priority.CRITICAL, "Відновити резервну копію БД [DONE]");

        System.out.println("[1. ПОЧАТКОВИЙ СТАН ДОШКИ (ПОРЯДОК ENUM: LOW -> CRITICAL)]:");
        printBoard();
        System.out.println("  Загальна кількість задач на дошці: " + getTotalCount());

        System.out.println();
        System.out.println("[2. ПЕРЕВІРКА ЗАБОРОНИ NULL-КЛЮЧА В ENUMMAP]:");
        try {
            System.out.println("  ❌ Спроба виконати board.put(null, ...):");
            board.put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            System.out.println("  ⚡ Перехоплено NullPointerException! EnumMap не дозволяє null-ключі (індексація за enum.ordinal()).");
        }

        System.out.println();
        System.out.println("[3. БЕЗПЕЧНЕ ОЧИЩЕННЯ ВИКОНАНИХ ЗАДАЧ ([DONE]) ЧЕРЕЗ ITERATOR.REMOVE()]:");
        int removed = removeCompletedTasks(board);
        System.out.println("  Всього очищено виконаних задач: " + removed);

        System.out.println();
        System.out.println("[4. АКТУАЛЬНИЙ СТАН ДОШКИ ПІСЛЯ ОЧИЩЕННЯ]:");
        printBoard();
        System.out.println("  Залишилося активних задач: " + getTotalCount());
        System.out.println("===============================================================================");
    }
}