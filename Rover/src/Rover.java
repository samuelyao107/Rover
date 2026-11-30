import java.util.Objects;


public class Rover {

    private int x;
    private int y;
    private Orientation orientation;
    private final Terrain terrain;

    public Rover(int x, int y, Orientation orientation, Terrain terrain) {
        this.terrain = Objects.requireNonNull(terrain, "Terrain cannot be null.");
        this.orientation = Objects.requireNonNull(orientation, "Orientation cannot be null.");
        if (!terrain.contains(x, y)) {
            throw new IllegalArgumentException("Initial position (" + x + "," + y + ") is outside the terrain.");
        }
        this.x = x;
        this.y = y;
    }

    public void execute(Command command) {
        Objects.requireNonNull(command, "Command cannot be null.").applyTo(this);
    }

    public void turnLeft() {
        orientation = orientation.left();
    }

    public void turnRight() {
        orientation = orientation.right();
    }

    /** Avance d'une case ; refuse le mouvement s'il ferait sortir le rover du terrain. */
    public void moveForward() {
        int nextX = x + orientation.dx();
        int nextY = y + orientation.dy();
        if (!terrain.contains(nextX, nextY)) {
            throw new IllegalStateException("move to (" + nextX + "," + nextY + ") is outside the terrain");
        }
        x = nextX;
        y = nextY;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    @Override
    public String toString() {
        return x + " " + y + " " + orientation;
    }
}
