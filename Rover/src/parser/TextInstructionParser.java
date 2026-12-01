package parser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import domain.Orientation;
import domain.Position;
import exception.InvalidInputException;


public class TextInstructionParser implements InstructionParser {

    /** Byte order mark that some editors add at the beginning of a UTF-8 file. */
    private static final char BOM = (char) 0xFEFF;

    @Override
    public MissionData parse(Path source) {
        try (BufferedReader reader = Files.newBufferedReader(source)) {
            return parseLines(readLines(reader));
        } catch (NoSuchFileException e) {
            throw new InvalidInputException("The file '" + source + "' was not found.", e);
        } catch (IOException e) {
            throw new InvalidInputException("The file '" + source + "' cannot be read: " + e.getMessage(), e);
        }
    }

    public MissionData parse(Reader input) {
        try {
            return parseLines(readLines(new BufferedReader(input)));
        } catch (IOException e) {
            throw new InvalidInputException("The input cannot be read: " + e.getMessage(), e);
        }
    }

    private List<String> readLines(BufferedReader reader) throws IOException {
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

    private MissionData parseLines(List<String> lines) {
        if (lines.isEmpty()) {
            throw new InvalidInputException("The file is empty.");
        }
        String[] size = split(lines.get(0));
        if (size.length != 2) {
            throw new InvalidInputException(1, "2 numbers expected (e.g. '5 5'), found: '" + lines.get(0) + "'.");
        }
        int maxX = parseInteger(size[0], 1, "dimensions should be integers.");
        int maxY = parseInteger(size[1], 1, "dimensions should be integers.");

        List<RoverData> rovers = new ArrayList<>();
        for (int i = 1; i < lines.size(); i += 2) {
            int positionLine = i + 1;
            int instructionsLine = i + 2;
            RoverData rover = parseRover(lines.get(i), positionLine,
                    i + 1 < lines.size() ? lines.get(i + 1) : null, instructionsLine);
            rovers.add(rover);
        }
        return new MissionData(maxX, maxY, rovers);
    }

    private RoverData parseRover(String positionText, int positionLine, String instructions, int instructionsLine) {
        if (positionText.isBlank()) {
            throw new InvalidInputException(positionLine, "unexpected empty line (rover position expected).");
        }
        String[] parts = split(positionText);
        if (parts.length != 3) {
            throw new InvalidInputException(positionLine, "invalid position format (expected: 'X Y O').");
        }
        int x = parseInteger(parts[0], positionLine, "coordinates should be integers.");
        int y = parseInteger(parts[1], positionLine, "coordinates should be integers.");
        Orientation orientation = parseOrientation(parts[2], positionLine);

        if (instructions == null || instructions.isBlank()) {
            throw new InvalidInputException(instructionsLine, "missing instructions for this rover.");
        }
        return new RoverData(new Position(x, y), orientation, instructions.trim());
    }

    private Orientation parseOrientation(String text, int lineNumber) {
        try {
            return Orientation.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException(lineNumber, "unknown orientation '" + text + "' (expected: N, E, S, W).", e);
        }
    }

    private int parseInteger(String text, int lineNumber, String errorMessage) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(lineNumber, errorMessage, e);
        }
    }

    private String[] split(String line) {
        return line.trim().split("\\s+");
    }
}
