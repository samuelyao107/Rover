package factory;

import java.nio.file.Path;

import exception.InvalidInputException;
import parser.InstructionParser;
import parser.TextInstructionParser;


public class ParserFactory {

    public InstructionParser create(Path source) {
        String extension = extensionOf(source);
        return switch (extension) {
            case "", "txt" -> new TextInstructionParser();
            default -> throw new InvalidInputException(
                    "Unsupported file format: '." + extension + "' (expected: .txt).");
        };
    }

    private String extensionOf(Path source) {
        Path fileName = source.getFileName();
        if (fileName == null) {
            return "";
        }
        String name = fileName.toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }
}
