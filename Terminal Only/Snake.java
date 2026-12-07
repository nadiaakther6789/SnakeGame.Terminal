import java.util.ArrayList;

class Snake {
    private ArrayList<Position> body = new ArrayList<>();

    Snake(int x, int y) {
        body.add(new Position(x, y));
        body.add(new Position(x - 1, y));
        body.add(new Position(x - 2, y));
    }

    ArrayList<Position> getBody() {
        return body;
    }

    Position getHead() {
        return body.get(0);
    }

    void move(int dx, int dy, boolean grow) {
        Position head = getHead();
        body.add(0, new Position(head.x + dx, head.y + dy));
        if (!grow) {
            body.remove(body.size() - 1);
        }
    
    
    }
}
