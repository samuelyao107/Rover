package factory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import domain.surface.Surface;
import domain.vehicle.Rover;
import mission.Mission;
import mission.MissionRunner;
import mission.SequentialMissionRunner;
import parser.InstructionParser;
import parser.MissionData;
import report.MissionReporter;


public class MissionRunnerFactory {

    private final ParserFactory parserFactory;
    private final SurfaceFactory surfaceFactory;
    private final RoverFactory roverFactory;

    public MissionRunnerFactory(ParserFactory parserFactory, SurfaceFactory surfaceFactory, RoverFactory roverFactory) {
        this.parserFactory = Objects.requireNonNull(parserFactory);
        this.surfaceFactory = Objects.requireNonNull(surfaceFactory);
        this.roverFactory = Objects.requireNonNull(roverFactory);
    }

   
    public static MissionRunnerFactory withDefaults() {
        return new MissionRunnerFactory(new ParserFactory(), new SurfaceFactory(), new RoverFactory(new CommandFactory()));
    }

    public MissionRunner create(Path source, MissionReporter reporter) {
       
        InstructionParser parser = parserFactory.create(source);
        MissionData data = parser.parse(source);

        
        Surface surface = surfaceFactory.create(data);

  
        List<Rover> rovers = new ArrayList<>();
        for (int i = 0; i < data.rovers().size(); i++) {
            rovers.add(roverFactory.create("Rover " + (i + 1), data.rovers().get(i), surface));
        }

        return new SequentialMissionRunner(new Mission(rovers), reporter);
    }
}
