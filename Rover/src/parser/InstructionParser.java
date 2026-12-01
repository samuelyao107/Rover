package parser;

import java.nio.file.Path;


public interface InstructionParser {

    MissionData parse(Path source);
}
