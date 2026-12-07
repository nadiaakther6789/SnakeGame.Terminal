class LevelSelect {

    /** @return the chosen level number, or 0 for Back */
    static int choose(Progress progress) {
        while (true) {
            System.out.println("\n===== SELECT LEVEL =====");
            for (int i = 1; i <= Level.COUNT; i++) {
                Level lv = Level.of(i);
                String status = progress.isUnlocked(i) ? StarRating.show(progress.getStars(i)) : "[LOCKED]";
                System.out.printf("Level %d  %-9s %s%n", i, status, lv.describe());
            }
            System.out.println("0. Back");

            String c = Console.ask("Choice: ").trim();
            if (Console.isBack(c)) return 0;
            try {
                int n = Integer.parseInt(c);
                if (n >= 1 && n <= Level.COUNT) {
                    if (progress.isUnlocked(n)) return n;
                    System.out.println("Locked! Clear Level " + (n - 1) + " first.");
                    continue;
                }
            } catch (NumberFormatException e) {
                
            }
            System.out.println("Choose 0-" + Level.COUNT + ".");
        }
    }
}
