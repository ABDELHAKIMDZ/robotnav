/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author HP
 */
package model.algorithm;

import model.WorldState;
import model.core.Position;

import java.util.*;

public class AStar implements PathFinder {

    private int explored = 0;

    public int getExplored() {
        return explored;
    }

    public List<Position> findPath(WorldState state, int startX, int startY, int goalX, int goalY) {
        explored = 0;

        PriorityQueue<Node> openSet = new PriorityQueue<>((a, b) -> {
                if (a.fScore != b.fScore) {
                  return a.fScore - b.fScore;   // plus petit f
                }
                return b.gScore - a.gScore;       // le plus grand g
        });
        Map<Position, Node> allNodes = new HashMap<>();

        Node startNode = new Node(startX, startY, null);
        startNode.gScore = 0;
        startNode.fScore = heuristic(startX, startY, goalX, goalY);

        openSet.add(startNode);
        allNodes.put(new Position(startX, startY), startNode);

        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (allNodes.get(new Position(current.x, current.y)) != current) {
                continue;
            }
            explored++;

            // on reconstruit le chemin si le but atteint
            if (current.x == goalX && current.y == goalY) {
                return reconstructPath(current);
            }

            for (int[] dir : directions) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];

                //on ignore si c'est Hors grille ou mur 
                if (state.grid().isObstacle(nx, ny)) {
                    continue;
                }

                Position neighborPos = new Position(nx, ny);
                int tentativeGScore = current.gScore + 1;
                Node old = allNodes.get(neighborPos);

          
                if (old == null || tentativeGScore < old.gScore) {
                    Node neighbor = new Node(nx, ny, current);
                    neighbor.gScore = tentativeGScore;
                    neighbor.fScore = tentativeGScore + heuristic(nx, ny, goalX, goalY);
                    allNodes.put(neighborPos, neighbor);
                    openSet.add(neighbor);
                }
            }
        }
        return new ArrayList<>(); // aucun chemin
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2); // distance de Manhattan
    }

    private List<Position> reconstructPath(Node current) {
        List<Position> path = new ArrayList<>();
        while (current != null) {
            path.add(new Position(current.x, current.y));
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }

    private static class Node {
        int x, y;
        int gScore = Integer.MAX_VALUE;
        int fScore = Integer.MAX_VALUE;
        Node parent;

        Node(int x, int y, Node parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }
    }
}