package domain.surface;

import domain.Position;
import exception.InvalidSurfaceException;

/**
 * A rectangular surface from (0, 0) to (maxX, maxY), both included.
 */
public class Plateau extends Surface {

    private final int maxX;
    private final int maxY;

    public Plateau(int maxX, int maxY) {
        if (maxX < 0 || maxY < 0) {
            throw new InvalidSurfaceException(maxX, maxY);
        }
        this.maxX = maxX;
        this.maxY = maxY;
    }

    @Override
    public boolean contains(Position position) {
        return position.x() >= 0 && position.x() <= maxX
                && position.y() >= 0 && position.y() <= maxY;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMaxY() {
        return maxY;
    }
}
