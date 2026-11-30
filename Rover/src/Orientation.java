
public enum Orientation {
    N(0, 1),
    E(1, 0),
    S(0, -1),
    W(-1, 0);
 
    private final int dx;
    private final int dy;
 
    private Orientation(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }
 
    public int dx() {
        return dx;
    }
 
    public int dy() {
        return dy;
    }
 
    public Orientation left() {
        return switch (this) {
            case N -> W;
            case W -> S;
            case S -> E;
            case E -> N;
        };
    }
 
    public Orientation right() {
        return switch (this) {
            case N -> E;
            case E -> S;
            case S -> W;
            case W -> N;
        };
    }
}