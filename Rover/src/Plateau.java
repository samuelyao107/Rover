import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Plateau implements Terrain {

    private final int maxX;
    private final int maxY;
    private final List<Rover> rovers = new ArrayList<>();

    public Plateau(int maxX, int maxY) {
        if (maxX < 0 || maxY < 0) {
            throw new IllegalArgumentException("Dimensions should not be negative.");
        }
        this.maxX = maxX;
        this.maxY = maxY;
    }

    @Override
    public boolean contains(int x, int y) {
        return x >= 0 && x <= maxX && y >= 0 && y <= maxY;
    }

    public void add(Rover rover) {
        rovers.add(Objects.requireNonNull(rover, "Rover cannot be null."));
    }


    public List<Rover> getRovers() {
        return List.copyOf(rovers);
    }
}