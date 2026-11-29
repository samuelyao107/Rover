
public class Rover{
    private int x,y,x_max,y_max;
    private Orientation orient;

    public Rover(){
        x =0;
        y=0;
        x_max= 0;
        y_max=0;
        orient= Orientation.N;
    }

    public void set_x(int x){
        this.x =x;
    }

    public void set_y(int y){
        this.y = y;
    }

    public void set_x_max(int x_max){
        this.x_max =x_max;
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
                    throw new IllegalStateException("North limit reached (y = " + y_max + ")");
                }
            }
            if(this.orient == Orientation.S){
                if(y-1>=0){
                    y--;
                }else{
                    throw new IllegalStateException("South limit reached (y = 0)");
                }
            }
            if(this.orient == Orientation.E){
                if(x+1<=x_max){
                    x++;
                }else{
                   throw new IllegalStateException("East limit reached (x = " + x_max + ")");
                }
            }
            if(this.orient == Orientation.W){
                if(x-1 >=0){
                    x--;
                }else{
                    throw new IllegalStateException("West limit reached (x = 0)");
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

    @Override 
    public String toString(){
        return x + " " + y + " " + orient;
    }

}