package model.core;


public class Grid {
    private final int width;
    private final int height;
    private final boolean[][] obstacles;

    public Grid(int width, int height) {
        this.width = width;
        this.height = height;
        this.obstacles = new boolean[width][height];
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public boolean isObstacle(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return true;
        return obstacles[x][y];
    }

    public void setObstacle(int x, int y, boolean isObs) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
                    

            obstacles[x][y] = isObs;
        }
    }
}
