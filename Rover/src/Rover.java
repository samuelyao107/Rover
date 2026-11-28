
public class Rover{
    private int x,y,x_min,x_max, y_min, y_max;
    private Orientation orient;

    public Rover(){
        x =0;
        y=0;
        x_min = 0;
        x_max= 0;
        y_min= 0;
        y_max=0;
        orient= Orientation.N;
    }

    public void set_x(int x){
        this.x =x;
    }

    public void set_y(int y){
        this.y = y;
    }

    public void set_x_min(int x_min){
        this.x_min =x_min;
    }

    public void set_x_max(int x_max){
        this.x_max =x_max;
    }

    public void set_y_min(int y_min){
        this.y_min = y_min;
    }

    public void set_y_max(int y_max){
        this.y_max = y_max;
    }

    public void set_orient(Orientation orient){
        this.orient = orient;
    }

    public void move(Command cmd){
        if(cmd == Command.M){
            if(this.orient == Orientation.N){
                if(y+1<=y_max){
                    y++;
                }else{
                    //error
                }
            }
            if(this.orient == Orientation.S){
                if(y-1>=y_min){
                    y--;
                }else{
                    //error
                }
            }
            if(this.orient == Orientation.E){
                if(x+1<=x_max){
                    x++;
                }else{
                    //error
                }
            }
            if(this.orient == Orientation.W){
                if(x-1 >=x_min){
                    x--;
                }else{
                    //error
                }
            }
        }
        if(cmd == Command.L){
            if(orient == Orientation.N){
                orient = Orientation.W;
            }else if (orient == Orientation.W){
                orient = Orientation.S;
            }else if(orient == Orientation.S){
                orient = Orientation.E;
            }else{
                orient = Orientation.N;
            }
        }
        if(cmd == Command.R){
            if(orient == Orientation.N){
                orient = Orientation.E;
            }else if (orient == Orientation.E){
                orient = Orientation.S;
            }else if(orient == Orientation.S){
                orient = Orientation.W;
            }else{
                orient = Orientation.N;
            }
        }
    }

}