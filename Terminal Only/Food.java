class Food extends GameObject {
    Food(int x, int y) {
        super(x, y);
    }

    @Override
    char getSymbol() {
        return '*';
    }
}
