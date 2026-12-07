class SnakeMovement {
    private int dx = 1;
    private int dy = 0;

    int getDx() { 
        return dx; }
    int getDy() { 
        return dy; }

    void changeDirection(String key) {
        if (key == null) return;
        switch (key.toLowerCase()) {
            case "w":
                if (dy != 1) { dx = 0; dy = -1; }
                break;
            case "s":
                if (dy != -1) { dx = 0; dy = 1; }
                break;
            case "a":
                if (dx != 1) { dx = -1; dy = 0; }
                break;
            case "d":
                if (dx != -1) { dx = 1; dy = 0; }
                break;
        }
    }
    void move(Snake snake, boolean grow) {
        snake.move(dx, dy, grow);
    }
}
