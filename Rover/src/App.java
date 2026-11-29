import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java -jar rover.jar <input.txt>");
            return;
        }
        Path filePath = Path.of(args[0]);
        try{
            Plateau plateau = loadAndExecute(filePath);
            for(Rover r: plateau.getRovers()){
                System.out.println(r);
            }
        }catch (NoSuchFileException e) {
            System.err.println("Error : the file '" + filePath+ "' enot found.");
        } catch (IOException e) {
            System.err.println("Error while reading the file : " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("File input.txt invalid -> " + e.getMessage());
        }
    }

    public static Plateau loadAndExecute(Path path) throws IOException{
        try(BufferedReader reader = Files.newBufferedReader(path)){
            int numLine =1;

            String lignPlateau = reader.readLine();
            if(lignPlateau ==null || lignPlateau.isBlank()){
                throw new IllegalArgumentException("The file is empty.");
            }
            String[] dims = lignPlateau.trim().split("\\s+");
            if(dims.length !=2){
                throw new IllegalArgumentException("Line 1 : 2 numbers expected (ex: '5 5'), found: '" + lignPlateau + "'");
            }

            int maxX,maxY;
            try{
                maxX = Integer.parseInt(dims[0]);
                maxY = Integer.parseInt(dims[1]);
            }catch(NumberFormatException e){
                throw new IllegalArgumentException("Line 1: Dimensions should be integers.");
            }

            if(maxX<0 || maxY<0){
                throw new IllegalArgumentException("Line 1 : Dimensions shouldn't be negatives");
            }

            Plateau plateau = new Plateau(maxX, maxY);

            String linePosition;
            while((linePosition = reader.readLine()) != null){
                numLine++;
                
                if(linePosition.isBlank()){
                    throw new IllegalArgumentException("Line "+ numLine+ ": empty lign unexpected (rover position expected).");
                }

                String[] posParts = linePosition.trim().split("\\s+");
                if(posParts.length !=3){
                    throw new IllegalArgumentException("Line "+ numLine+ ": invalid position format (expected : 'X Y O').");
                }

                int x, y;
                try {
                    x = Integer.parseInt(posParts[0]);
                    y = Integer.parseInt(posParts[1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Line " + numLine + " : not whole coordinate.");
                }

                if (x < 0 || x > maxX || y < 0 || y > maxY) {
                    throw new IllegalArgumentException("Line " + numLine + " :initial position (" + x + "," + y + ") outside PLateau.");
                }

               Orientation orient;
                try{
                    orient = Orientation.valueOf(posParts[2]);
                }catch(IllegalArgumentException e){
                    throw new IllegalArgumentException("Line "+ numLine + " : unknown orientation '"+ posParts[2] +"'(expected: N,S,E,W).");
                }

                Rover rover = new Rover();
                rover.set_x(x);
                rover.set_y(y);
                rover.set_orient(orient);
                plateau.Add(rover);

                numLine++;
                String instructionsLign = reader.readLine();
                if (instructionsLign == null || instructionsLign.isBlank()) {
                    throw new IllegalArgumentException("Line " + numLine + " : missing instructions for this rover.");
                }

                for (char letter : instructionsLign.trim().toCharArray()) {
                    Command cmd;
                    try {
                        cmd = Command.valueOf(String.valueOf(letter));
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("Line " + numLine + " : invalide instructions '" + letter + "' (expected : L, R, M).");
                    }

                    try {
                        rover.move(cmd);
                    } catch (IllegalStateException e) {
                        throw new IllegalStateException("Line " + numLine + " : le rover is moving out of the plateau (" + e.getMessage() + ").");
                    }
                }
            }
            return plateau;
        }
       
    }
}
