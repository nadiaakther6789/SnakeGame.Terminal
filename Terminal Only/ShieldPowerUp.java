class ShieldPowerUp extends PowerUp {
    ShieldPowerUp(int x, int y) { super(x, y); }

    @Override char getSymbol() { return 'S'; }
    @Override String getName() { return "Shield"; }
    @Override String getDescription() { return "survives your next crash"; }

    @Override
    void apply(Snake snake, Score score) {
        score.giveShield();
    }
}
