package model;

import model.core.Grid;
import model.core.Position;
import java.util.List;

public record WorldState(
    Grid grid,
    int robotX, 
    int robotY,
    List<Position> path, 
    int goalX,
    int goalY
) {}