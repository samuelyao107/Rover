import java.util.ArrayList;
import java.util.List;

public class Plateau {

    private List<Rover> rovers = new ArrayList<>();
    int x,y;
    public Plateau(int x, int y){
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Dimensions should be positive.");
        }
        this.x=x;
        this.y=y;
    }

    public void Add(Rover rover){
        if (rover == null) {
            throw new IllegalArgumentException("Rover cannot be null.");
        }
        rover.set_x_max(x);
        rover.set_y_max(y);
        rovers.add(rover);
    }

    public List<Rover> getRovers(){
        return rovers;
    }

}
