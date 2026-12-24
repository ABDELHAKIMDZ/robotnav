/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.algorithm;

/**
 *
 * @author HP
 */

import model.WorldState;
import model.core.Position;
import java.util.List;

public interface PathFinder {
    List<Position> findPath(WorldState state, int startX, int startY, int goalX, int goalY);
    int getExplored();
}
