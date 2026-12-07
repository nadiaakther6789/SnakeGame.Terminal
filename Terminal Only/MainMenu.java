import java.io.IOException;
import java.util.List;
import java.util.Map;

class MainMenu {
    private final User user;
    private Progress progress;
    private final ScoreFile scoreFile = new ScoreFile();
    private final HistoryFile historyFile = new HistoryFile();

    MainMenu(User user) {
        this.user = user;
    }

    /** @return true if the player chose Quit, false to go back to the login screen */
    boolean run() {
        try {
            progress = Progress.load(user);
        } catch (IOException e) {
            System.out.println("Could not load progress: " + e.getMessage());
            progress = new Progress();
        }

        boolean guest = user instanceof GuestUser;
        while (true) {
            System.out.println();
            System.out.println("+==========================+");
            System.out.println("|        MAIN MENU         |");
            System.out.println("+==========================+");
            System.out.println("|  1. Play                 |");
            System.out.println("|  2. Leaderboard          |");
            System.out.println("|  3. My Progress          |");
            System.out.println("|  4. How to Play          |");
            System.out.println(guest ? "|  5. Back to Login|"
                                     : "|  5. Logout               |");
            System.out.println("|  6. Quit                 |");
            System.out.println("+==========================+");
            System.out.println("Player: " + user.getName());

            switch (Console.ask("Choice: ").trim()) {
                case "1":
                    int n = LevelSelect.choose(progress);
                    if (n != 0 && new Game(user, Level.of(n), progress).start() == GameOver.QUIT) {
                        return true;
                    }
                    break;
                case "2": showLeaderboard(); break;
                case "3": showProgress(); break;
                case "4": showHelp(); break;
                case "5":
                case "0": return false;
                case "6": return true;
                default: System.out.println("Choose 1-6.");
            }
        }
    }

    private void showLeaderboard() {
        System.out.println("\n===== LEADERBOARD (Top 5) =====");
        try {
            List<Map.Entry<String, Integer>> top = scoreFile.top(5);
            if (top.isEmpty()) System.out.println("No scores yet - be the first!");
            int rank = 1;
            for (Map.Entry<String, Integer> e : top) {
                System.out.printf("%d. %-15s %5d%s%n", rank++, e.getKey(), e.getValue(),
                        e.getKey().equals(user.getName()) ? "  <- you" : "");
            }
        } catch (IOException e) {
            System.out.println("Could not read scores: " + e.getMessage());
        }
        Console.waitEnter();
    }

    private void showProgress() {
        System.out.println("\n===== MY PROGRESS: " + user.getName() + " =====");
        System.out.println("Stars: " + progress.totalStars() + "/" + (Level.COUNT * 3));
        for (int i = 1; i <= Level.COUNT; i++) {
            System.out.printf("Level %d  %s%n", i,
                    progress.isUnlocked(i) ? StarRating.show(progress.getStars(i)) : "[LOCKED]");
        }
        if (user instanceof GuestUser) {
            System.out.println("\nGuest progress is not saved. Register to keep your stars and history!");
        } else {
            try {
                System.out.println("Best score: " + scoreFile.bestFor(user));
                List<String[]> recent = historyFile.recent(user, 10);
                System.out.println("\nRecent games:");
                if (recent.isEmpty()) System.out.println("  none yet");
                else System.out.printf("  %-11s %-3s %-5s %-6s %-6s %s%n", "Date", "Lv", "Res", "Score", "Moves", "Stars");
                for (String[] d : recent) {
                    System.out.printf("  %-11s %-3s %-5s %-6s %-6s %s%n", d[1], d[2], d[3], d[4], d[5],
                            StarRating.show(Integer.parseInt(d[6])));
                }
            } catch (IOException | NumberFormatException e) {
                System.out.println("Could not read history: " + e.getMessage());
            }
        }
        Console.waitEnter();
    }

    private void showHelp() {
        System.out.println("\n===== HOW TO PLAY =====");
        System.out.println("Type a key and press Enter. Each key is one step.");
        System.out.println("  W A S D  move (up to 5 at once, e.g. 'ddw')");
        System.out.println("  Enter    keep going straight");
        System.out.println("  P        pause menu     B  back to menu     Q  quit");
        System.out.println("\nGoal: eat the apples (*) to clear a level. +10 per apple, +50 bonus on clear.");
        System.out.println("Avoid walls (#), rocks (|), and your own tail.");
        System.out.println("Stars: fewer moves per apple = more stars. Clear a level to unlock the next.");
        System.out.println("\nPower-ups (appear after eating apples, vanish after 30 moves):");
        System.out.println("  S  Shield         survive one crash");
        System.out.println("\nLevels:");
        for (int i = 1; i <= Level.COUNT; i++) {
            Level lv = Level.of(i);
            System.out.printf("  %d. %s%n", i, lv.describe());
        }
        Console.waitEnter();
    }
}
