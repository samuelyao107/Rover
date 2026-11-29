import java.util.ArrayList;
import java.util.List;

public class Plateau {

    private List<Rover> rovers = new ArrayList<>();
    int x,y;
    public Plateau(int x, int y){
        this.x=x;
        this.y=y;
    }

    public void Add(Rover rover){
        rover.set_x_max(x);
        rover.set_y_max(y);
        rovers.add(rover);
    }

}
