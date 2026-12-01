package domain;

public enum Orientation {
    N(0, 1),
    E(1, 0),
    S(0, -1),
    W(-1, 0);

    private final int stepX;
    private final int stepY;

    Orientation(int stepX, int stepY) {
        this.stepX = stepX;
        this.stepY = stepY;
    }

    int stepX() {
        return stepX;
    }


    int stepY() {
        return stepY;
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
