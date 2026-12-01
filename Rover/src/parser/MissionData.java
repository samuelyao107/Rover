package parser;

import java.util.List;


public record MissionData(int maxX, int maxY, List<RoverData> rovers) {

    public MissionData {
        rovers = List.copyOf(rovers);
    }
}
