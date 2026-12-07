class Obstacle extends GameObject {
    Obstacle(int x, int y) {
        super(x, y);
    }
    @Override
    char getSymbol() {
        return '|';
    }
}
