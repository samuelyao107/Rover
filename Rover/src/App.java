import exception.MissionException;
import factory.MissionRunnerFactory;
import report.ConsoleMissionReporter;
import report.MissionReporter;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar rover.jar <input.txt>");
            System.exit(1);
        }
        MissionReporter reporter = new ConsoleMissionReporter();
        try {
            MissionRunnerFactory.withDefaults().create(Path.of(args[0]), reporter).run();
        } catch (MissionException e) {
            reporter.addError(e);
        }
        reporter.report();
        System.exit(reporter.hasErrors() ? 1 : 0);
    }
}


