package view;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import model.WorldState;
import model.core.Position;
import java.util.function.BiConsumer;

public class GridPanel extends JPanel {
    
    private WorldState snapshot;
    private BiConsumer<Integer, Integer> onCellClicked;
    
    // Camera Variables
    private int zoom = 20; // Size of cell in pixels (can be changed)
    private int cameraX = 0; // Top-left of the view in grid coordinates
    private int cameraY = 0;
    
    // For dragging
    private int lastMouseX, lastMouseY;
    private boolean isDragging = false;
    private boolean wasDragged = false; // Prevents placing an obstacle when dragging

    public GridPanel() {
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.WHITE);

        // --- MOUSE LISTENER FOR CLICKS & DRAGGING ---
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                isDragging = true;
                wasDragged = false;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
                // If the user didn't drag, treat it as a click
                if (!wasDragged && onCellClicked != null && snapshot != null) {
                    int gridX = cameraX + (e.getX() / zoom);
                    int gridY = cameraY + (e.getY() / zoom);
                    
                    if (gridX >= 0 && gridX < snapshot.grid().getWidth() &&
                        gridY >= 0 && gridY < snapshot.grid().getHeight()) {
                        onCellClicked.accept(gridX, gridY);
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging) {
                    wasDragged = true;
                    // Calculate how much the mouse moved
                    int dx = e.getX() - lastMouseX;
                    int dy = e.getY() - lastMouseY;
                    
                    // Move the camera in the OPPOSITE direction of the mouse 
                    // (like grabbing a map and pulling it)
                    cameraX -= dx / zoom;
                    cameraY -= dy / zoom;
                    
                    // Clamp camera to map bounds
                    clampCamera();
                    
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                    repaint();
                }
            }
        };
        
        this.addMouseListener(mouseAdapter);
        this.addMouseMotionListener(mouseAdapter);
        
        // --- MOUSE WHEEL FOR ZOOM ---
        this.addMouseWheelListener((MouseWheelEvent e) -> {
            int oldZoom = zoom;
            if (e.getWheelRotation() < 0) {
                zoom = Math.min(64, zoom + 4); // Zoom In
            } else {
                zoom = Math.max(4, zoom - 4);  // Zoom Out
            }
            // (Optional) Adjust camera to keep mouse centered on the same cell
            clampCamera();
            repaint();
        });
    }

    private void clampCamera() {
        if (snapshot == null) return;
        int maxCamX = snapshot.grid().getWidth() - (getWidth() / zoom);
        int maxCamY = snapshot.grid().getHeight() - (getHeight() / zoom);
        
        cameraX = Math.max(0, Math.min(cameraX, maxCamX));
        cameraY = Math.max(0, Math.min(cameraY, maxCamY));
    }

    public void setOnCellClicked(BiConsumer<Integer, Integer> callback) {
        this.onCellClicked = callback;
    }

    public void setSnapshot(WorldState snapshot) {
        this.snapshot = snapshot;
        this.repaint();
    }

    // --- ZOOM METHODS CALLED BY CONTROLLER ---
    public void zoomIn() { zoom = Math.min(64, zoom + 4); clampCamera(); repaint(); }
    public void zoomOut() { zoom = Math.max(4, zoom - 4); clampCamera(); repaint(); }
        public void resetCamera() {
        this.zoom = 20;       // Default zoom
        this.cameraX = 0;     // Default position
        this.cameraY = 0;
        this.repaint();
    }
    // Zoom to center on a specific point (e.g., the robot)
    public void centerOn(int gridX, int gridY) {
        int cellsWide = getWidth() / zoom;
        int cellsHigh = getHeight() / zoom;
        cameraX = gridX - (cellsWide / 2);
        cameraY = gridY - (cellsHigh / 2);
        clampCamera();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (snapshot == null) return;

        Graphics2D g2d = (Graphics2D) g;
        
        // Only draw cells that are visible on screen
        int startX = cameraX;
        int startY = cameraY;
        int endX = Math.min(snapshot.grid().getWidth(), startX + (getWidth() / zoom) + 2);
        int endY = Math.min(snapshot.grid().getHeight(), startY + (getHeight() / zoom) + 2);

             // 1. Draw Grid Lines (Optimized for large maps)
        g2d.setColor(Color.LIGHT_GRAY);
        
        // Draw lines to fill the WHOLE panel, even beyond the map edge
        for (int x = 0; x <= getWidth(); x += zoom) {
            g2d.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y <= getHeight(); y += zoom) {
            g2d.drawLine(0, y, getWidth(), y);
        }

        // 2. Draw Obstacles (Only visible ones)
        g2d.setColor(Color.DARK_GRAY);
        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                if (snapshot.grid().isObstacle(x, y)) {
                    g2d.fillRect((x - startX) * zoom, (y - startY) * zoom, zoom, zoom);
                }
            }
        }

        // 3. Draw Goal
        if (isVisible(snapshot.goalX(), snapshot.goalY())) {
            g2d.setColor(new Color(50, 200, 50));
            g2d.fillRect((snapshot.goalX() - startX) * zoom, (snapshot.goalY() - startY) * zoom, zoom, zoom);
            g2d.setColor(Color.BLACK);
            g2d.drawRect((snapshot.goalX() - startX) * zoom, (snapshot.goalY() - startY) * zoom, zoom, zoom);
        }

        // 4. Draw Path
        if (snapshot.path() != null && !snapshot.path().isEmpty()) {
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3f)); 
            
            int prevX = (snapshot.robotX() - startX) * zoom + (zoom / 2);
            int prevY = (snapshot.robotY() - startY) * zoom + (zoom / 2);

            for (Position p : snapshot.path()) {
                int nextX = (p.x() - startX) * zoom + (zoom / 2);
                int nextY = (p.y() - startY) * zoom + (zoom / 2);
                g2d.drawLine(prevX, prevY, nextX, nextY);
                prevX = nextX;
                prevY = nextY;
            }
        }

        // 5. Draw Robot
        if (isVisible(snapshot.robotX(), snapshot.robotY())) {
            g2d.setColor(Color.BLUE);
            g2d.fillOval((snapshot.robotX() - startX) * zoom, (snapshot.robotY() - startY) * zoom, zoom, zoom);
        }
    }
    
    private boolean isVisible(int x, int y) {
        return x >= cameraX && x < cameraX + (getWidth()/zoom) + 1 &&
               y >= cameraY && y < cameraY + (getHeight()/zoom) + 1;
    }
}