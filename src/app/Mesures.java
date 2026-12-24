package app;

import model.WorldState;
import model.core.Grid;
import model.core.Position;
import model.algorithm.AStar;
import model.algorithm.BFS;

import java.util.List;
import java.util.Random;

public class Mesures {

    public static void main(String[] args) {
        int m=100;         
        int runs=50;                 // nbr de grilles testées
        double[] densities={0.0, 0.02, 0.05, 0.10, 0.20};
        Random rnd = new Random(42);

        // On fait 2 tours on affiche seulement le 2e
        for (int tour = 0; tour < 2; tour++) {
            if (tour == 1) {
                System.out.println("Grille " + m + "x" + m);
                System.out.println("obst% | A* ms | A* cases | BFS ms | BFS cases | longueurs differentes");
            }

            for (int d = 0; d < densities.length; d++) {
                double timeA = 0;
                double timeB = 0;
                double cellsA = 0;
                double cellsB = 0;
                int found = 0;
                int different = 0;

                for (int r = 0; r < runs; r++) {
                    // 1. créer une grille avec des obstacles au hasard
                    Grid grid = new Grid(m, m);
                    for (int x = 0; x < m; x++) {
                        for (int y = 0; y < m; y++) {
                            if (rnd.nextDouble() < densities[d]) {
                                grid.setObstacle(x, y, true);
                            }
                        }
                    }
                    grid.setObstacle(0,0,false);
                    grid.setObstacle(m - 1, m - 1,false);
                    WorldState state = new WorldState(grid, 0, 0,null, m - 1,m - 1);

                    // 2. lancer A* et mesurer le temps
                    AStar a = new AStar();
                    long t0 = System.nanoTime();
                    List<Position> pathA = a.findPath(state, 0, 0, m - 1, m - 1);
                    long t1 = System.nanoTime();

                    // 3. lancer BFS et mesurer le temps
                    BFS b = new BFS();
                    List<Position> pathB = b.findPath(state, 0, 0, m - 1, m - 1);
                    long t2 = System.nanoTime();

                    // 4. si aucun chemin n'existe, on ignore cette grille
                    if (pathA.isEmpty()) {
                        continue;
                    }

                    found++;
                    timeA = timeA + (t1 - t0) / 1000000.0;
                    timeB = timeB + (t2 - t1) / 1000000.0;
                    cellsA = cellsA + a.getExplored();
                    cellsB = cellsB + b.getExplored();
                    if (pathA.size() != pathB.size()) {
                        different++;
                    }
                }

                if (tour == 1) {
                    if (found == 0) {
                        System.out.println((int) (densities[d] * 100) + "% : aucun chemin trouve");
                    } else {
                        System.out.println((int) (densities[d] * 100) + "% | "
                                + timeA / found + " | " + cellsA / found + " | "
                                + timeB / found + " | " + cellsB / found + " | "
                                + different + "  (" + found + "/" + runs + " grilles avec chemin)");
                    }
                }
            }
        }
    }
}