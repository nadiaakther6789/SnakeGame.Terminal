import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class HistoryFile {
    private static final String FILE = "history.txt";

    void add(User user, Level level, Score score, int stars) throws IOException {
        if (user instanceof GuestUser) return;

        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(user.getName() + "," + LocalDate.now() + "," + level.getNumber() + ","
            + (score.isWon() ? "WIN" : "LOSS") + "," + score.getPoints() + ","
            + score.getMoves() + "," + stars + "\n");
        }
    }

    List<String[]> recent(User user, int count) throws IOException {
        List<String[]> mine = new ArrayList<>();
        File file = new File(FILE);
        if (!file.exists()) return mine;

        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String[] d = s.nextLine().split(",", -1);
                if (d.length == 7 && d[0].equals(user.getName())) mine.add(d);
            }
        }
        return mine.subList(Math.max(0, mine.size() - count), mine.size());
    }
}
