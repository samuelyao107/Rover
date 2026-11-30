import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;


public class InputParser {
    //Byte order Marker
    private static final char BOM = (char) 0xFEFF;

    public Mission parse(Reader input) throws IOException {
        List<String> lines = readLines(input);
        if (lines.isEmpty()) {
            throw new InvalidInputException("The file is empty.");
        }

        Plateau plateau = parsePlateau(lines.get(0));
        List<Mission.RoverProgram> programs = new ArrayList<>();

      
        for (int i = 1; i < lines.size(); i += 2) { //2 lines per rover
            int positionLineNumber = i + 1;
            int instructionsLineNumber = i + 2;

            Rover rover = parseRover(lines.get(i), positionLineNumber, plateau);
            plateau.add(rover);

            if (i + 1 >= lines.size()) {
                throw new InvalidInputException(instructionsLineNumber, "missing instructions for this rover.");
            }
            List<Command> commands = parseCommands(lines.get(i + 1), instructionsLineNumber);
            programs.add(new Mission.RoverProgram(rover, commands, instructionsLineNumber));
        }
        return new Mission(plateau, programs);
    }

    private List<String> readLines(Reader input) throws IOException {
        BufferedReader reader = new BufferedReader(input);
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            lines.add(line);
        }
        if (!lines.isEmpty() && !lines.get(0).isEmpty() && lines.get(0).charAt(0) == BOM) {
            lines.set(0, lines.get(0).substring(1));
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }
        return lines;
    }

    private Plateau parsePlateau(String line) {
        String[] parts = line.trim().split("\\s+");  // \\s+ means one or many space characters
        if (parts.length != 2) {
            throw new InvalidInputException(1, "2 numbers expected (e.g. '5 5'), found: '" + line + "'.");
        }
        int maxX = parseInteger(parts[0], 1, "dimensions should be integers.");
        int maxY = parseInteger(parts[1], 1, "dimensions should be integers.");
        if (maxX < 0 || maxY < 0) {
            throw new InvalidInputException(1, "dimensions should not be negative.");
        }
        return new Plateau(maxX, maxY);
    }

    private Rover parseRover(String line, int lineNumber, Plateau plateau) {
        if (line.isBlank()) {
            throw new InvalidInputException(lineNumber, "unexpected empty line (rover position expected).");
        }
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 3) {
            throw new InvalidInputException(lineNumber, "invalid position format (expected: 'X Y O').");
        }

        int x = parseInteger(parts[0], lineNumber, "coordinates should be integers.");
        int y = parseInteger(parts[1], lineNumber, "coordinates should be integers.");
        if (!plateau.contains(x, y)) {
            throw new InvalidInputException(lineNumber, "initial position (" + x + "," + y + ") is outside the plateau.");
        }

        Orientation orientation;
        try {
            orientation = Orientation.valueOf(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException(lineNumber, "unknown orientation '" + parts[2] + "' (expected: N, E, S, W).", e);
        }
        return new Rover(x, y, orientation, plateau);
    }

    private List<Command> parseCommands(String line, int lineNumber) {
        if (line.isBlank()) {
            throw new InvalidInputException(lineNumber, "missing instructions for this rover.");
        }
        List<Command> commands = new ArrayList<>();
        for (char letter : line.trim().toCharArray()) {
            try {
                commands.add(Command.valueOf(String.valueOf(letter)));
            } catch (IllegalArgumentException e) {
                throw new InvalidInputException(lineNumber, "invalid instruction '" + letter + "' (expected: L, R, M).", e);
            }
        }
        return commands;
    }

    private int parseInteger(String value, int lineNumber, String errorMessage) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(lineNumber, errorMessage, e);
        }
    }
}