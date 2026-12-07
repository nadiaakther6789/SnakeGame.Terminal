class Position {
    int x;
    int y;
    Position(int x, int y) {
        this.x = x;
        this.y = y;
    }
    boolean same(Position other) {
        return other != null && x == other.x && y == other.y;
    }
}