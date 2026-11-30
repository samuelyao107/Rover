public enum Command {
    L {
        @Override
        public void applyTo(Rover rover) {
            rover.turnLeft();
        }
    },
    R {
        @Override
        public void applyTo(Rover rover) {
            rover.turnRight();
        }
    },
    M {
        @Override
        public void applyTo(Rover rover) {
            rover.moveForward();
        }
    };

    public abstract void applyTo(Rover rover);
}
