import java.util.List;

class GameBackground {

    void draw(int width, int height, Snake snake, Food food, PowerUp powerUp,
              List<Obstacle> obstacles, Score score, User user, Level level,
              String message, boolean dead) {
        char[][] board = new char[height][width];

        for (char[] row : board) {
            java.util.Arrays.fill(row, ' ');
        }

        for (int x = 0; x < width; x++) {
            board[0][x] = '#';
            board[height - 1][x] = '#';
        }

        for (int y = 0; y < height; y++) {
            board[y][0] = '#';
            board[y][width - 1] = '#';
        }

        for (Obstacle o : obstacles) put(board, o);
        put(board, food);
        if (powerUp != null) put(board, powerUp);

        for (int i = snake.getBody().size() - 1; i >= 0; i--) {
            Position p = snake.getBody().get(i);
            if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                board[p.y][p.x] = (i == 0) ? (dead ? 'X' : 'O') : 'o';
            }
        }
        Console.clear();
        for (char[] row : board) {
            StringBuilder line = new StringBuilder();
            for (char c : row) {
                line.append(c).append(c == '#' ? '#' : ' ');
            }
            System.out.println(line);
        }
        String movesText = score.hasMoveLimit() ? String.valueOf(score.getMovesLeft()) : "unlimited";
        System.out.println("Player: " + user.getName() + "   Level " + level.getNumber() + ": " );
        System.out.println("Score: " + score.getPoints() + "   Apples: " + score.getApples()+ "/" + level.getApplesNeeded() + "   Moves left: " + movesText);

        String active = "";
        if (score.hasShield()) active += "[Shield ON] ";
        if (!active.isEmpty()) System.out.println("Active: " + active);

        if (powerUp != null) {
        System.out.println("On board: " + powerUp.getSymbol() + " = " + powerUp.getName()+ " (gone in " + powerUp.getLifeLeft() + " moves)");
        }
        if (!message.isEmpty()) System.out.println(">> " + message);

        System.out.println("Controls: W A S D = move | Enter = straight");
        System.out.println("    P = pause | B = back to menu | Q = quit   ");
        System.out.println("Food: *   Snake: Ooo   Rock: |   Power-up: S = Shield");
    }

    private static void put(char[][] board, GameObject o) {
        if (o == null) return;
        Position p = o.getPosition();
        board[p.y][p.x] = o.getSymbol();
    }
}
