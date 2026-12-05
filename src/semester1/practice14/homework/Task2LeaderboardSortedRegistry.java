package semester1.practice14.homework;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

class LeaderboardRegistry {

    private final Map<String, Integer> playerScores = new HashMap<>();
    private final NavigableMap<Integer, String> rankedPlayers = new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {
        if (nickname == null || nickname.isEmpty()) {
            throw new IllegalArgumentException("Нікнейм не може бути порожнім");
        }
        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore);
            System.out.println("  ⬆️ Оновлено рахунок гравця '" + nickname + "': " + oldScore + " -> " + newScore
                    + " (старий ключ " + oldScore + " видалено з TreeMap)");
        }
        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public String getTopPlayers(int limit) {
        String result = "[";
        int count = 0;
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (count == limit) {
                break;
            }
            if (count > 0) {
                result = result + ", ";
            }
            result = result + entry.getValue() + "=" + entry.getKey();
            count++;
        }
        return result + "]";
    }

    public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {
        return new TreeMap<>(rankedPlayers.subMap(maxScore, true, minScore, true));
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }

    public NavigableMap<Integer, String> getRankedSnapshot() {
        return new TreeMap<>(rankedPlayers);
    }

    public int size() {
        return playerScores.size();
    }
}

public class Task2LeaderboardSortedRegistry {

    private static String pad(String text, int width) {
        while (text.length() < width) {
            text = text + " ";
        }
        return text;
    }

    public static void main(String[] args) {
        System.out.println("================ РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ (HASHMAP + TREEMAP) ================");
        LeaderboardRegistry registry = new LeaderboardRegistry();

        System.out.println("[1. РЕЄСТРАЦІЯ 6 ГРАВЦІВ ТА ОНОВЛЕННЯ РАХУНКУ]:");
        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);
        System.out.println("  Додано 6 гравців у HashMap (O(1)) та TreeMap з reverseOrder (O(log n)).");
        registry.registerOrUpdatePlayer("ByteNinja", 2220);

        System.out.println();
        System.out.println("[2. МИТТЄВИЙ ПОШУК БАЛІВ ЗА НІКНЕЙМОМ (HASHMAP, O(1))]:");
        System.out.println("  Бали гравця 'NovaStar':    " + registry.getScore("NovaStar"));
        System.out.println("  Бали гравця 'GhostPlayer': " + registry.getScore("GhostPlayer") + " (гравця не знайдено)");

        System.out.println();
        System.out.println("[3. ВІДСОРТОВАНИЙ РЕЙТИНГ ТА НАВІГАЦІЯ (TREEMAP, O(log n))]:");
        NavigableMap<Integer, String> ranked = registry.getRankedSnapshot();
        System.out.println("  Повний рейтинг за спаданням (" + ranked.size() + " гравців):");
        int place = 1;
        for (Map.Entry<Integer, String> e : ranked.entrySet()) {
            System.out.println("    #" + place + " | " + pad(e.getValue(), 10) + " — " + e.getKey() + " балів");
            place++;
        }
        Map.Entry<Integer, String> first = ranked.firstEntry();
        Map.Entry<Integer, String> last = ranked.lastEntry();
        System.out.println("  🏆 Лідер турніру (firstEntry):    " + first.getValue() + " (" + first.getKey() + ")");
        System.out.println("  📉 Останнє місце (lastEntry):     " + last.getValue() + " (" + last.getKey() + ")");
        System.out.println("  🎯 ТОП-3 гравців:                 " + registry.getTopPlayers(3));
        Map<Integer, String> range = registry.getPlayersInScoreRange(2300, 1800);
        System.out.println("  📊 Діапазон балів [2300 .. 1800] (subMap): " + range + " (" + range.size() + " гравці)");

        System.out.println();
        System.out.println("[4. ПЕРЕВІРКА NULL-КЛЮЧА В TREEMAP ТА ЗАХИСНОЇ КОПІЇ]:");
        try {
            ranked.put(null, "Test");
        } catch (NullPointerException e) {
            System.out.println("  ⚡ Спроба treeMap.put(null, \"Test\") перехоплена -> NullPointerException!");
        }
        System.out.println("  🛡️ Спроба злому через getScoresSnapshot().put(\"HACKER\", 99999)...");
        Map<String, Integer> snapshot = registry.getScoresSnapshot();
        snapshot.put("HACKER", 99999);
        System.out.println("  Чи з'явився 'HACKER' у реєстрі? getScore(\"HACKER\") = " + registry.getScore("HACKER")
                + " | Реальний розмір реєстру: " + registry.size() + " (Захисна копія працює!)");
        System.out.println("================================================================================");
    }
}