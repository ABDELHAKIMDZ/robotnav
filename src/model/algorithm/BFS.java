package model.algorithm;

import model.WorldState;
import model.core.Position;

import java.util.*;

public class BFS implements PathFinder {

    private int explored = 0;

    public int getExplored() {
        return explored;
    }

    public List<Position> findPath(WorldState state, int startX, int startY, int goalX, int goalY) {
        explored = 0;
        int W = state.grid().getWidth();
        int H = state.grid().getHeight();

        int[] parent = new int[W * H];
        Arrays.fill(parent, -2);          // -2 = case jamais visitée
        int[] queue = new int[W * H];     // la file d'attente
        int head = 0;
        int tail = 0;

        int start = startY * W + startX;
        int goal = goalY * W + goalX;
        parent[start] = -1;               // -1 = le départ n'a pas de parent
        queue[tail] = start;
        tail++;

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (head < tail) {
            int cur = queue[head];
            head++;
            explored++;
            if (cur == goal) {
                break;
            }
            int cx = cur % W;
            int cy = cur / W;
            for (int d = 0; d < 4; d++) {
                int nx = cx + dx[d];
                int ny = cy + dy[d];
                if (state.grid().isObstacle(nx, ny)) {
                    continue;
                }
                int n = ny * W + nx;
                if (parent[n] == -2) {    // pas encore visitée
                    parent[n] = cur;
                    queue[tail] = n;
                    tail++;
                }
            }
        }

        if (parent[goal] == -2) {
            return new ArrayList<>();     // aucun chemin
        }

        List<Position> path = new ArrayList<>();
        int c = goal;
        while (c != -1) {
            path.add(new Position(c % W, c / W));
            c = parent[c];
        }
        Collections.reverse(path);
        return path;
    }
}