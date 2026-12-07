class Level {
    static final int COUNT = 5;

    private final int number;
    private final int applesNeeded;
    private final int staticObstacles;
    
    private final int moveLimit;     
    private final int pace;           

    private Level(int number, int applesNeeded, int staticObstacles,int moveLimit, int pace) {
    this.number = number;
    this.applesNeeded = applesNeeded;
    this.staticObstacles = staticObstacles;
    this.moveLimit = moveLimit;
    this.pace = pace;
    }

    static Level of(int n) {
    switch (n) {
        case 1: return new Level(1, 5, 0, -1, 18);
        case 2: return new Level(2, 10, 10, -1, 20);
        case 3: return new Level(3, 15, 20, 400, 22);
        case 4: return new Level(4, 20, 25, 480, 24);
        case 5: return new Level(5, 25, 30, 520, 26);
        default: throw new IllegalArgumentException("No such level: " + n);
        }
    }

    int getNumber() { 
        return number; 
    }
    int getApplesNeeded() { 
        return applesNeeded; 
    }
    int getStaticObstacles() { 
        return staticObstacles; 
    }
    int getMoveLimit() {
        return moveLimit; 
    }
    int getPace() { 
        return pace; }

    String describe() {
        String s = applesNeeded + " apples";
        if (staticObstacles > 0) s += ", " + staticObstacles + " rocks";
        if (moveLimit > 0) s += ", " + moveLimit + " moves";
        return s;
    }
}
