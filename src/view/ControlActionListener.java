package view;

import java.io.File;

public interface ControlActionListener {
    void onStart();
    void onStop();
    void onReset();
    void onSpawnObstacle();
    void onRemoveObstacle();
    void onZoomIn();
    void onZoomOut();
    void onLoadMap(File file);
    void onRandomModeToggled(boolean isOn);
    void onSpeedChanged(int ticksPerSecond);
    void onAlgorithmChanged(String algorithmName); // Added for combo box
    void onSetStart();
    void onSetGoal();
}