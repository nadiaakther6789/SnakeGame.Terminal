class StarRating {
    static int rate(Level level, int moves, int apples) {
        double pace = (double) moves / Math.max(1, apples);
        if (pace <= level.getPace()) 
        return 3;
        if (pace <= level.getPace() + 8) 
        return 2;
        return 1;
    }
    static String show(int stars) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 3; i++) sb.append(i < stars ? '*' : '-');
        return sb.append(']').toString();
    }
}