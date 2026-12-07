import java.util.ArrayList;

class GameOver {
    static final int AGAIN = 1;
    static final int MENU = 2;
    static final int QUIT = 3;
    static final int NEXT = 4;

    /** @return AGAIN, MENU, QUIT or NEXT */
    int show(User user, Level level, Score score, int stars, boolean hasNext) {
        System.out.println();
        System.out.println(score.isWon() ? "===== LEVEL COMPLETE =====" : "===== GAME OVER =====");
        System.out.println(score.getReason());
        System.out.println("Final score: " + score.getPoints() + "   Moves used: " + score.getMoves());
        if (score.isWon()) {
            System.out.println("Stars: " + StarRating.show(stars));
            if (level.getNumber() == Level.COUNT && !score.isPartialClear()) {
                System.out.println("You cleared ALL levels - Snake Quest champion!");
            }
        }
        if (user instanceof GuestUser) {
            System.out.println("(Guest scores and progress are not saved.)");
        }
        System.out.println();

        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Integer> codes = new ArrayList<>();
        if (hasNext) { labels.add("Next Level"); codes.add(NEXT); }
        labels.add(score.isWon() ? "Replay Level" : "Play Again"); codes.add(AGAIN);
        labels.add("Back to Main Menu"); codes.add(MENU);
        labels.add("Quit"); codes.add(QUIT);

        for (int i = 0; i < labels.size(); i++) {
            System.out.println((i + 1) + ". " + labels.get(i));
        }

        while (true) {
            String input = Console.ask("Choice: ").trim();
            try {
                int n = Integer.parseInt(input);
                if (n >= 1 && n <= labels.size()) return codes.get(n - 1);
            } catch (NumberFormatException e) {
               
            }
            System.out.println("Choose 1-" + labels.size() + ".");
        }
    }
}
