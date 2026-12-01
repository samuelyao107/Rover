package parser;

import domain.Orientation;
import domain.Position;


public record RoverData(Position initialPosition, Orientation initialOrientation, String instructions) {
}
