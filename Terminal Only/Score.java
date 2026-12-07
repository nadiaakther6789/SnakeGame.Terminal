class Score {
    private int points = 0;
    private int apples = 0;
    private int moves = 0;
    private int movesLeft;          
    private boolean shield = false;
    private boolean gameOver = false;
    private boolean won = false;
    private int awardedStars = 0;
    private boolean partialClear = false;
    private String reason = "";
    private int exitCode = 0;       

    Score(int moveLimit) {
    this.movesLeft = moveLimit;
    }
    int getPoints() { 
    return points; 
    }
    int getApples() { 
    return apples; }
    int getMoves() { 
    return moves; 
    }
    int getMovesLeft() { 
    return movesLeft;
    }
    boolean hasMoveLimit() { 
    return movesLeft >= 0; 
    }
    boolean isOutOfMoves() {
    return movesLeft == 0;
    }
    boolean hasShield() { 
    return shield; 
    }
    boolean isGameOver() { 
    return gameOver;
    }
    boolean isWon() { 
    return won; 
    }
    int getAwardedStars() { 
    return awardedStars;
    }
    boolean isPartialClear() {
    return partialClear;
    }
    String getReason() { 
    return reason; 
    }
    int getExitCode() { 
    return exitCode; 
    }
    void add(int amount) {
    points += amount;
    }
    void addFlat(int amount) { 
    points += amount; }
    void eatApple(int amount) {
    apples++;
    add(amount);
    }
    void countMove() {
    moves++;
    if (movesLeft > 0) 
        movesLeft--;
    }

    void giveShield() { 
    shield = true; }
    void useShield() { 
    shield = false; }
    void end(String reason, boolean won) {
    this.gameOver = true;
    this.won = won;
    this.reason = reason;
    }
    void endWithStars(String reason, int stars) {
    end(reason, true);
    awardedStars = stars;
    partialClear = true;
    }
    void requestExit(int code) { 
    exitCode = code; }
}
