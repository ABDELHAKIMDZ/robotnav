package app;

import view.MainFrame;
import view.ControlActionListener;
import model.WorldState;
import model.core.Grid;
import model.core.Position;
import model.algorithm.AStar;
import model.algorithm.BFS;
import model.algorithm.PathFinder;

import java.io.File;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class AppController implements ControlActionListener {
     private int X , Y;
     private String algoName = "Auto";
    private int obstacleCount = 0;
    private MainFrame mainFrame;
    private Grid grid;
    private List<Position> currentPath;
        // These will remember the original start point
    private int robotX, robotY;
    private int goalX , goalY ;
    
    private Timer movementTimer;
    private Timer randomModeTimer;
    private final Random random = new Random();
    
    // This is the single source of truth for speed!
    private int currentSpeed = 3; 

    // The different click modes
    private boolean isSpawnMode = false;
    private boolean isRemoveMode = false;
    private boolean isSetStartMode = false;
    private boolean isSetGoalMode = false;
    private Timer chronoTimer;
    private long startTimeMillis;
    private double elapsedSeconds = 0.0;
    public AppController() {
        this.mainFrame = new MainFrame();
        this.mainFrame.getControlPanel().setActionListener(this);
        this.mainFrame.getGridPanel().setOnCellClicked((x, y) -> handleGridClick(x, y));
        initMap();
    }

    public void start() {
        mainFrame.setVisible(true);
        mainFrame.setLocationRelativeTo(null);
        
    
    }

    private void initMap() {
        grid = new Grid(100, 100);
        
        // 2. Add some walls (e.g. a long wall to test)
        for (int i = 20; i <= 60; i++) grid.setObstacle(50, i, true);
        X = 2;
        Y = 2;
        robotX = 2; 
        robotY = 2; 
        goalX = 50; 
        goalY = 80;
        
        calculateAndUpdatePath();
        
        // Center camera on robot on startup
    }

    // --- HANDLE MOUSE CLICKS ---
    private void handleGridClick(int x, int y) {
        if (x >= grid.getWidth() || y >= grid.getHeight() || x < 0 || y < 0) return;

        if (isSetStartMode) {
            robotX = x; robotY = y;
            X=x;Y=y;
            grid.setObstacle(x, y, false); // Clear wall under robot
            isSetStartMode = false;
            mainFrame.getStatusBar().setStatus("Start point set. Recalculating...");
            calculateAndUpdatePath();
            
        } else if (isSetGoalMode) {
            goalX = x; goalY = y;
            grid.setObstacle(x, y, false); // Clear wall under goal
            isSetGoalMode = false;
            mainFrame.getStatusBar().setStatus("Goal point set. Recalculating...");
            calculateAndUpdatePath();
            
        } else if (isSpawnMode) {
            if ((x == robotX && y == robotY) || (x == goalX && y == goalY)) return; // Don't trap!
            grid.setObstacle(x, y, true);
            obstacleChanged(x, y, true);
            
        } else if (isRemoveMode) {
            grid.setObstacle(x, y, false);
            obstacleChanged(x, y, false);
        }
    }
    @Override
    public void onZoomIn() {
        mainFrame.getGridPanel().zoomIn();
    }

    @Override
    public void onZoomOut() {
        mainFrame.getGridPanel().zoomOut();
    }
    @Override
    public void onSetStart() {
        
        turnOffAllModes();
        isSetStartMode = true;
        mainFrame.getStatusBar().setStatus("SET START MODE: Click anywhere on the grid.");
    }

    @Override
    public void onSetGoal() {
        turnOffAllModes();
        isSetGoalMode = true;
        mainFrame.getStatusBar().setStatus("SET GOAL MODE: Click anywhere on the grid.");
    }

    private void turnOffAllModes() {
        isSpawnMode = false;
        isRemoveMode = false;
        isSetStartMode = false;
        isSetGoalMode = false;
    }

    // --- TIMERS & MOVEMENT ---
   
       @Override
    public void onStart() {
        X = robotX;
        Y = robotY;
        
        if (movementTimer != null && movementTimer.isRunning()) return;
        
        // 1. Reset and start the chronometer
        elapsedSeconds = 0.0;
        startTimeMillis = System.currentTimeMillis();
        
        // Create a timer that fires every 10ms to update the clock
        chronoTimer = new Timer(10, e -> {
            long now = System.currentTimeMillis();
            elapsedSeconds = (now - startTimeMillis) / 1000.0; // Convert to seconds
           
            mainFrame.getStatusBar().setChronoTime(elapsedSeconds); 
        });
        chronoTimer.start();

        // 2. Start the movement timer
        mainFrame.getStatusBar().setStatus("MOVING");
        int delay = 1000 / currentSpeed;
        movementTimer = new Timer(delay, e -> moveRobotOneStep());
        movementTimer.start();
    }

    private void moveRobotOneStep() {
        if (currentPath == null || currentPath.size() <= 1) {
            movementTimer.stop();
            
            // Stop the chronometer!
            if (chronoTimer != null) chronoTimer.stop();
            
            mainFrame.getStatusBar().setStatus("Goal Reached!");
            return;
        }

        currentPath.remove(0);
        Position nextPos = currentPath.get(0);
        robotX = nextPos.x();
        robotY = nextPos.y();
        
        mainFrame.getStatusBar().setPath(currentPath.size());
        mainFrame.getGridPanel().centerOn(robotX, robotY);
        updateView();
    }
        @Override
    public void onStop() {
        if (movementTimer != null) movementTimer.stop();
        if (chronoTimer != null) chronoTimer.stop(); 
        mainFrame.getStatusBar().setStatus("Stopped.");
    }
        
    private void calculateAndUpdatePath() {
    updateObstacleCount();
    long startTime = System.nanoTime();

    WorldState tempState = new WorldState(grid, robotX, robotY, null, goalX, goalY);
    PathFinder finder = chooseFinder();
    currentPath = finder.findPath(tempState, robotX, robotY, goalX, goalY);

    long endTime = System.nanoTime();
    double ms = (endTime - startTime) / 1_000_000.0;

    mainFrame.getStatusBar().setPath(currentPath.size());

    if (currentPath.isEmpty()) {
        mainFrame.getStatusBar().setStatus("NO PATH TO GOAL!");
    } else {
        mainFrame.getStatusBar().setStatus(String.format(
            "Path: %.2f ms | %d cells explored | length %d",
            ms, finder.getExplored(), currentPath.size()));
    }

    updateView();
}

    private void updateObstacleCount() {
    obstacleCount = 0;
    for (int x = 0; x < grid.getWidth(); x++) {
        for (int y = 0; y < grid.getHeight(); y++) {
            if (grid.isObstacle(x, y)) {
                obstacleCount++;
            }
        }
    }
    mainFrame.getStatusBar().setObstacles(obstacleCount);
}

    
    private PathFinder chooseFinder() {
    String name = algoName;
    if (name.equals("Auto")) {
        double density = obstacleCount/(double)(grid.getWidth() * grid.getHeight());
        if (density >0.08) {
            name = "BFS";
        } else {
            name = "A*";
        }
        mainFrame.getStatusBar().setAlgorithm("Auto -> " + name);
    }
    if (name.equals("BFS")) {
        return new BFS();
    }
    return new AStar();
}
private boolean pathContains(int x, int y) {
    for (int i = 0; i < currentPath.size(); i++) {
        Position p = currentPath.get(i);
        if (p.x() == x && p.y() == y) return true;
    }
    return false;
}

private void obstacleChanged(int x, int y, boolean nowWall) {
    boolean recalc;

    if (currentPath == null || currentPath.isEmpty()) {
        recalc = !nowWall;
    } else if (nowWall) {
        recalc = pathContains(x, y);
    } else {
        int steps = currentPath.size() - 1;
        int bound = Math.abs(robotX - x) + Math.abs(robotY - y)
                  + Math.abs(x - goalX) + Math.abs(y - goalY);
        recalc = bound < steps;
    }

    if (recalc) {
        calculateAndUpdatePath();
    } else {
        updateObstacleCount();
        updateView();
    }
}


    private void updateView() {
        WorldState state = new WorldState(grid, robotX, robotY, currentPath, goalX, goalY);
        mainFrame.getGridPanel().setSnapshot(state);
    }

    // --- RANDOM MODE ---
    @Override
    public void onRandomModeToggled(boolean isOn) {
        if (isOn) {
            randomModeTimer = new Timer(10, e -> generateRandomObstacleChange());
            randomModeTimer.start();
        } else {
            if (randomModeTimer != null) randomModeTimer.stop();
        }
    }

    private void generateRandomObstacleChange() {
        int x = random.nextInt(grid.getWidth());
        int y = random.nextInt(grid.getHeight());
        if ((x == robotX && y == robotY) || (x == goalX && y == goalY)) return;

        boolean isCurrentlyObstacle = grid.isObstacle(x, y);
        grid.setObstacle(x, y, !isCurrentlyObstacle);
        obstacleChanged(x, y, !isCurrentlyObstacle);
    }

    // --- BUTTON HANDLERS ---
    @Override
    public void onSpawnObstacle() {
        turnOffAllModes();
        isSpawnMode = true;
        mainFrame.getStatusBar().setStatus("SPAWN MODE: Click the grid to add walls.");
    }

    @Override
    public void onRemoveObstacle() {
        turnOffAllModes();
        isRemoveMode = true;
        mainFrame.getStatusBar().setStatus("REMOVE MODE: Click a wall to delete it.");
    }

    
 
    @Override
    public void onReset() {
        robotX=X;
        robotY=Y;
        if (movementTimer != null) movementTimer.stop();
        if (randomModeTimer != null) randomModeTimer.stop();
        turnOffAllModes();

        // 1. Create a brand new empty grid
        grid = new Grid(100, 100);
        
        // 2. Add back the default starting wall
                for (int i = 20; i <= 60; i++) grid.setObstacle(50, i, true);


        // 3. IMPORTANT: Clear any walls that might be sitting on your custom Start/Goal
        grid.setObstacle(robotX, robotY, false);
        grid.setObstacle(goalX, goalY, false);

        // 4. Recalculate the path from wherever the robot currently is
        calculateAndUpdatePath();
    }

    @Override public void onLoadMap(File file) { }
    
    @Override
    public void onSpeedChanged(int value) { 
        // FIXED: Update our memory of the speed so "Start" uses the right delay
        this.currentSpeed = value;
        
        // If the robot is already moving, update the speed instantly
        if (movementTimer != null) {
            movementTimer.setDelay(1000 / currentSpeed);
        }
    }
    
    @Override
    public void onAlgorithmChanged(String algorithmName) {
    algoName = algorithmName;
    mainFrame.getStatusBar().setAlgorithm(algorithmName);
    calculateAndUpdatePath();
}}