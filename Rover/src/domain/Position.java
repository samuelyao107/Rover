package domain;

public record Position(int x, int y) {

    public Position next(Orientation orientation) {
        return new Position(x + orientation.stepX(), y + orientation.stepY());
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
