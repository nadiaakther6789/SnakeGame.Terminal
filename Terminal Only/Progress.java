import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

class Progress {
    private static final String FILE = "progress.txt";
    private final int[] stars = new int[Level.COUNT];

    static Progress load(User user) throws IOException {
        Progress p = new Progress();
        File file = new File(FILE);
        if (user instanceof GuestUser || !file.exists()) return p;

        for (String line : Files.readAllLines(file.toPath())) {
            String[] d = line.split(",", -1);
            if (d.length == Level.COUNT + 1 && d[0].equals(user.getName())) {
                try {
                    for (int i = 0; i < Level.COUNT; i++) p.stars[i] = Integer.parseInt(d[i + 1]);
                } catch (NumberFormatException e) {
                    p = new Progress();
                }
            }
        }
        return p;
    }

    int getStars(int level) {
        if (level < 1 || level > Level.COUNT) return 0;
        return stars[level - 1];
    }

    boolean isUnlocked(int level) {
        if (level < 1 || level > Level.COUNT) return false;
        return level == 1 || stars[level - 2] > 0;
    }

    int totalStars() {
        int t = 0;
        for (int s : stars) t += s;
        return t;
    }

    void record(int level, int s) {
        if (level < 1 || level > Level.COUNT) return;
        if (s > stars[level - 1]) stars[level - 1] = s;
    }

    void save(User user) throws IOException {
        if (user instanceof GuestUser) return;

        File file = new File(FILE);
        List<String> lines = new ArrayList<>();
        if (file.exists()) {
            for (String line : Files.readAllLines(file.toPath())) {
                if (!line.startsWith(user.getName() + ",")) lines.add(line);
            }
        }
        StringBuilder sb = new StringBuilder(user.getName());
        for (int s : stars) sb.append(',').append(s);
        lines.add(sb.toString());
        Files.write(file.toPath(), lines);
    }
}
