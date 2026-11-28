import java.util.ArrayList;
import java.util.List;

public class Plateau {

    private List<Rover> rovers = new ArrayList<>();
    int x,y;
    private int bound1,bound2,bound3,bound4,bound5,bound6;

    public Plateau(int x, int y){
        this.x=x;
        this.y=y;
        bound1 = 0;
        bound2= x/2;
        bound3 = x;
        bound4=0;
        bound5 = y/2;
        bound6=y;
    }

    public void Add(Rover rover){
        int index = rovers.size();
        if(index >=4){
            //error
           return;
        }

        switch (index) {
            case 0:
                assignZone(rover, bound1, bound2, bound4, bound5);
                break;
        
            case 1:
                assignZone(rover, bound2+1, bound3, bound4, bound5);
                break;
            
            case 2:
                assignZone(rover, bound1, bound2, bound5+1, bound6);
                break;
            case 3:
                assignZone(rover, bound2+1, bound3, bound5+1, bound6);
                break;         
        }
        rovers.add(rover);
    }

    private void assignZone(Rover rover, int x_min, int x_max, int y_min, int y_max){
        rover.set_x_min(x_min);
        rover.set_x_max(x_max);
        rover.set_y_min(y_min);
        rover.set_y_max(y_max);

        rover.set_x(x_min);
        rover.set_y(y_min);
    }
}
