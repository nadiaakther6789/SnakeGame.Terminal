abstract class GameObject {
    protected Position position;

    GameObject(int x, int y) {
    position = new Position(x, y);
    }

    Position getPosition() {
    return position;
    }

    abstract char getSymbol();
}
