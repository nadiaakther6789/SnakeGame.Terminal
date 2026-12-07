import java.util.ArrayList;
import java.util.Random;

class Game {
    private static final int W = 30;
    private static final int H = 15;
    private static final int MAX_STEPS = 5;        
    private static final int POWERUP_CHANCE = 35;  
    private static final int LEVEL_TIME_LIMIT_SECONDS = 120;

    private User user;
    private Level level;
    private Progress progress;
    private Random random = new Random();
    private GameBackground background = new GameBackground();
    private ScoreFile scoreFile = new ScoreFile();
    private HistoryFile historyFile = new HistoryFile();
    private GameOver gameOver = new GameOver();

    // state of the round being played
    private Snake snake;
    private SnakeMovement movement;
    private Score score;
    private Food food;
    private PowerUp powerUp;
    private ArrayList<Obstacle> obstacles;
    private String message = "";
    private long levelStartTime;

    Game(User user, Level level, Progress progress) {
        this.user = user;
        this.level = level;
        this.progress = progress;
    }

    /** @return GameOver.MENU or GameOver.QUIT */
    int start() {
        while (true) {
            Score result = playLevel();
            if (result.getExitCode() != 0) return result.getExitCode();   

            int stars = 0;
            if (result.isWon()) {
                stars = result.getAwardedStars() > 0 ? result.getAwardedStars() : StarRating.rate(level, 
                result.getMoves(), result.getApples());
                progress.record(level.getNumber(), stars);
            }
            save(result, stars);

            boolean hasNext = result.isWon() && level.getNumber() < Level.COUNT;
            int choice = gameOver.show(user, level, result, stars, hasNext);
            if (choice == GameOver.NEXT) {
                level = Level.of(level.getNumber() + 1);
            } else if (choice != GameOver.AGAIN) {
                return choice;
            }
        }
    }

    private void save(Score result, int stars) {
        try {
            scoreFile.saveScore(user, result.getPoints());
            progress.save(user);
            historyFile.add(user, level, result, stars);
        } catch (Exception e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private Score playLevel() {
        snake = new Snake(W / 2, H / 2);
        movement = new SnakeMovement();
        score = new Score(level.getMoveLimit());
        obstacles = new ArrayList<>();
        powerUp = null;
        food = null;
        message = "Eat " + level.getApplesNeeded() + " apples to clear the level!";
        levelStartTime = System.currentTimeMillis();

        spawnObstacles();
        food = makeFood();

        while (!score.isGameOver()) {
            if (checkTimeLimit()) break;
            draw(false);
            String command = Console.ask("Move: ").trim().toLowerCase();
            message = "";
            if (checkTimeLimit()) break;

            if (command.equals("q")) { 
            score.requestExit(GameOver.QUIT); break; }
            if (command.equals("b")) { 
            score.requestExit(GameOver.MENU); break; }
            if (command.equals("p")) {
                int choice = pauseMenu();
                if (choice != 0) { score.requestExit(choice); break; }
                continue;
            }

            if (command.isEmpty()) {
                step();
                continue;
            }

            int steps = 0;
            for (char c : command.toCharArray()) {
                if ("wasd".indexOf(c) < 0) continue;
                if (steps == MAX_STEPS) break;
                movement.changeDirection(String.valueOf(c));
                steps++;
                if (!step()) break;
            }
            if (steps == 0) message = "Use W A S D (or just press Enter to keep going).";
        }
        return score;
    }

    private int pauseMenu() {
        while (true) {
            System.out.println("\n===== PAUSED =====");
            System.out.println("1. Resume");
            System.out.println("2. Back to Main Menu");
            System.out.println("3. Quit");
            String c = Console.ask("Choice: ").trim();
            if (c.equals("1")) return 0;
            if (c.equals("2")) return GameOver.MENU;
            if (c.equals("3")) return GameOver.QUIT;
            System.out.println("Choose 1, 2 or 3.");
        }
    }

    private boolean step() {
        if (food == null) food = makeFood();
        Position head = snake.getHead();
        Position next = new Position(head.x + movement.getDx(), head.y + movement.getDy());
        boolean eating = food != null && next.same(food.getPosition());

        String crash = crashReason(next, eating);
        if (crash != null && score.hasShield()) {
            score.useShield();
            score.countMove();
            message = "Shield absorbed the crash! Choose another direction.";
            if (score.isOutOfMoves()) finish(false, "You ran out of moves!", false);
            return false;
        }

        movement.move(snake, eating);
        score.countMove();

        if (crash != null) {
            finish(false, crash, true);
            return false;
        }

        if (eating) {
            score.eatApple(10);
            food = makeFood();
            if (powerUp == null && random.nextInt(100) < POWERUP_CHANCE) {
                Position p = randomFreeCell(false);
                if (p != null) powerUp = PowerUp.random(p.x, p.y);
            }
        }

        if (powerUp != null && snake.getHead().same(powerUp.getPosition())) {
            powerUp.apply(snake, score);
            message = "Power-up: " + powerUp.getName() + " - " + powerUp.getDescription();
            powerUp = null;
        }
        if (powerUp != null && !powerUp.tick()) {
            powerUp = null;
            message = "The power-up vanished!";
        }

        if (score.getApples() >= level.getApplesNeeded()) {
            score.addFlat(50);
            finish(true, "You ate all " + level.getApplesNeeded() + " apples! (+50 bonus)", false);
            return false;
        }
        if (score.isOutOfMoves()) {
            finish(false, "You ran out of moves!", false);
            return false;
        }

        return true;
    }

    private String crashReason(Position next, boolean eating) {
        if (Collision.hitsWall(next.x, next.y, W, H)) return "You hit the wall!";
        if (Collision.hitsObstacle(next, obstacles)) return "You hit a rock!";
        if (Collision.hitsSnake(next, snake, !eating)) return "You bit yourself!";
        return null;
    }

    private void finish(boolean won, String reason, boolean crashed) {
        score.end(reason, won);
        draw(crashed);
    }

    private void draw(boolean dead) {
        background.draw(W, H, snake, food, powerUp, obstacles, score, user, level, message, dead);
        long remaining = Math.max(0, LEVEL_TIME_LIMIT_SECONDS
                - (System.currentTimeMillis() - levelStartTime) / 1000);
        System.out.println("Time left: " + remaining + " seconds");
    }

    private void spawnObstacles() {
    int total = level.getStaticObstacles();

    for (int i = 0; i < total; i++) {
        Position p = randomFreeCell(true);
        if (p == null) break;
        obstacles.add(new Obstacle(p.x, p.y));
    }
}
    private boolean checkTimeLimit() {
        long elapsed = (System.currentTimeMillis() - levelStartTime) / 1000;
        if (elapsed < LEVEL_TIME_LIMIT_SECONDS) return false;

        int apples = score.getApples();
        if (apples == 0) {
            finish(false, "Time is up! You did not collect any apples.", false);
        } else {
            int stars = apples * 2 >= level.getApplesNeeded() ? 2 : 1;
            score.endWithStars("Time is up! Partial progress accepted. Moving on to the next level.", stars);
            draw(false);
        }
        return true;
    }

    private Food makeFood() {
        Position p = randomFreeCell(false);
        return p == null ? null : new Food(p.x, p.y);
    }

    private Position randomFreeCell(boolean avoidStart) {
        for (int attempt = 0; attempt < 500; attempt++) {
            int x = 1 + random.nextInt(W - 2);
            int y = 1 + random.nextInt(H - 2);
            Position p = new Position(x, y);
            boolean nearStart = Math.abs(x - W / 2) <= 6 && Math.abs(y - H / 2) <= 1;
            if (avoidStart && nearStart) continue;
            if (isFree(p, null)) return p;
        }
        // Random tries failed (board nearly full): scan for any free cell.
        for (int y = 1; y < H - 1; y++) {
            for (int x = 1; x < W - 1; x++) {
                boolean nearStart = Math.abs(x - W / 2) <= 6 && Math.abs(y - H / 2) <= 1;
                if (avoidStart && nearStart) continue;
                Position p = new Position(x, y);
                if (isFree(p, null)) return p;
            }
        }
        return null; // no free cell at all
    }

    private boolean isFree(Position p, Obstacle self) {
        if (Collision.hitsWall(p.x, p.y, W, H)) return false;
        if (Collision.hitsSnake(p, snake, false)) return false;
        if (food != null && p.same(food.getPosition())) return false;
        if (powerUp != null && p.same(powerUp.getPosition())) return false;
        for (Obstacle o : obstacles) {
            if (o != self && p.same(o.getPosition())) return false;
        }
        return true;
    }
}
