abstract class PowerUp extends GameObject {
    private static final int LIFETIME = 30;   
    private int lifeLeft = LIFETIME;

    PowerUp(int x, int y) {
        super(x, y);
    }

    abstract String getName();
    abstract String getDescription();
    abstract void apply(Snake snake, Score score);

    int getLifeLeft() { return lifeLeft; }

    /** @return false when the power-up has expired */
    boolean tick() {
        lifeLeft--;
        return lifeLeft > 0;
    }

    static PowerUp random(int x, int y) {
        return new ShieldPowerUp(x, y);
    }
}
