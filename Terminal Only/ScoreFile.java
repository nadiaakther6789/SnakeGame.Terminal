import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class ScoreFile {
    private static final String FILE = "scores.txt";

    void saveScore(User user, int score) throws IOException {
        if (user instanceof GuestUser) return;

        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(user.getName() + "," + score + "\n");
        }
    }
    List<Map.Entry<String, Integer>> top(int n) throws IOException {
        HashMap<String, Integer> best = new HashMap<>();
        File file = new File(FILE);
        if (file.exists()) {
            try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String[] d = s.nextLine().split(",", -1);
                if (d.length != 2) continue;
                try {
                   best.merge(d[0], Integer.parseInt(d[1].trim()), Math::max);
                    } catch (NumberFormatException e) { 
                 }
                }
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(best.entrySet());
        list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return list.subList(0, Math.min(n, list.size()));
    }

    int bestFor(User user) throws IOException {
        for (Map.Entry<String, Integer> e : top(Integer.MAX_VALUE)) {
            if (e.getKey().equals(user.getName())) return e.getValue();
        }
        return 0;
    }
}
