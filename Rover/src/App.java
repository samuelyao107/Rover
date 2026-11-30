import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar rover.jar <input.txt>");
            System.exit(1);
        }
        Path filePath = Path.of(args[0]);

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            Mission mission = new InputParser().parse(reader);
            new MissionRunner().run(mission);
            mission.plateau().getRovers().forEach(System.out::println);
        } catch (NoSuchFileException e) {
            System.err.println("Error: the file '" + filePath + "' was not found.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error while reading the file: " + e.getMessage());
            System.exit(1);
        } catch (InvalidInputException e) {
            System.err.println("Invalid file '" + filePath + "' -> " + e.getMessage());
            System.exit(1);
        }
    }
}
