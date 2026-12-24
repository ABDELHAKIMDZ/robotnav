package view;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import model.WorldState;
import model.core.Position;
import java.util.function.BiConsumer;

public class GridPanel extends JPanel {

    private WorldState snapshot;
    private BiConsumer<Integer, Integer> onCellClicked;

    // Camera / zoom (in pixels per cell). May be fractional for auto-fit.
    private double zoom = 20.0;
    private double cameraX = 0; // top-left of the view in grid coordinates
    private double cameraY = 0;

    // User control flags
    private boolean userZoomed = false; // if user manually zoomed, stop auto-fitting

    // Dragging
    private int lastMouseX, lastMouseY;
    private boolean isDragging = false;
    private boolean wasDragged = false;

    public GridPanel() {
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.WHITE);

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
                if (!wasDragged && onCellClicked != null && snapshot != null) {
                    int gridX = (int) Math.floor(cameraX + e.getX() / zoom);
                    int gridY = (int) Math.floor(cameraY + e.getY() / zoom);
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
                    int dx = e.getX() - lastMouseX;
                    int dy = e.getY() - lastMouseY;
                    cameraX -= dx / zoom;
                    cameraY -= dy / zoom;
                    clampCamera();
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                    repaint();
                }
            }
        };

        this.addMouseListener(mouseAdapter);
        this.addMouseMotionListener(mouseAdapter);

        // Mouse wheel zoom (manual zoom disables auto-fit)
        this.addMouseWheelListener((MouseWheelEvent e) -> {
            userZoomed = true;
            if (e.getWheelRotation() < 0) {
                zoom = Math.min(64, zoom * 1.15);
            } else {
                zoom = Math.max(1, zoom / 1.15);
            }
            clampCamera();
            repaint();
        });

        // Auto-fit whenever the panel is resized
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (!userZoomed) fitMapToScreen();
                else { clampCamera(); repaint(); }
            }
        });
    }

    /** Fits the whole map into the panel, centered, and marks it auto. */
    public void fitMapToScreen() {
        if (snapshot == null || getWidth() <= 0 || getHeight() <= 0) return;

        int mapW = snapshot.grid().getWidth();
        int mapH = snapshot.grid().getHeight();

        // Fit with a small margin
        double margin = 20.0;
        double zoomX = (getWidth()  - 2 * margin) / mapW;
        double zoomY = (getHeight() - 2 * margin) / mapH;
        zoom = Math.max(1.0, Math.min(zoomX, zoomY));

        // Center the map
        double viewW = getWidth()  / zoom;
        double viewH = getHeight() / zoom;
        cameraX = (mapW - viewW) / 2.0;
        cameraY = (mapH - viewH) / 2.0;

        userZoomed = false;
        clampCamera();
        repaint();
    }

    private void clampCamera() {
        if (snapshot == null) return;
        int mapW = snapshot.grid().getWidth();
        int mapH = snapshot.grid().getHeight();
        double viewW = getWidth()  / zoom;
        double viewH = getHeight() / zoom;

        double maxCamX = mapW - viewW;
        double maxCamY = mapH - viewH;

        if (maxCamX < 0) cameraX = maxCamX / 2.0; // center if map smaller than view
        else cameraX = Math.max(0, Math.min(cameraX, maxCamX));

        if (maxCamY < 0) cameraY = maxCamY / 2.0;
        else cameraY = Math.max(0, Math.min(cameraY, maxCamY));
    }

    public void setOnCellClicked(BiConsumer<Integer, Integer> callback) {
        this.onCellClicked = callback;
    }

    public void setSnapshot(WorldState snapshot) {
        boolean first = (this.snapshot == null);
        this.snapshot = snapshot;
        if (first) fitMapToScreen();
        this.repaint();
    }

    public void zoomIn() {
        userZoomed = true;
        zoom = Math.min(64, zoom * 1.15);
        clampCamera(); repaint();
    }

    public void zoomOut() {
        userZoomed = true;
        zoom = Math.max(1, zoom / 1.15);
        clampCamera(); repaint();
    }

    public void resetCamera() {
        userZoomed = false;
        fitMapToScreen();
    }

    /** Center on a grid cell while preserving current zoom */
    public void centerOn(int gridX, int gridY) {
        double viewW = getWidth()  / zoom;
        double viewH = getHeight() / zoom;
        cameraX = gridX - viewW / 2.0;
        cameraY = gridY - viewH / 2.0;
        clampCamera();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (snapshot == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int mapW = snapshot.grid().getWidth();
        int mapH = snapshot.grid().getHeight();

        // Screen position of map origin
        int originX = (int) Math.round(-cameraX * zoom);
        int originY = (int) Math.round(-cameraY * zoom);
        int mapPixelW = (int) Math.round(mapW * zoom);
        int mapPixelH = (int) Math.round(mapH * zoom);

        // 1. Draw grid lines ONLY inside the map
        g2d.setColor(new Color(220, 220, 220));
        for (int x = 0; x <= mapW; x++) {
            int px = originX + (int) Math.round(x * zoom);
            g2d.drawLine(px, originY, px, originY + mapPixelH);
        }
        for (int y = 0; y <= mapH; y++) {
            int py = originY + (int) Math.round(y * zoom);
            g2d.drawLine(originX, py, originX + mapPixelW, py);
        }

        // Visible cell range
        int startX = Math.max(0, (int) Math.floor(cameraX));
        int startY = Math.max(0, (int) Math.floor(cameraY));
        int endX = Math.min(mapW, (int) Math.ceil(cameraX + getWidth() / zoom));
        int endY = Math.min(mapH, (int) Math.ceil(cameraY + getHeight() / zoom));

        // 2. Draw Obstacles
        g2d.setColor(Color.DARK_GRAY);
        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                if (snapshot.grid().isObstacle(x, y)) {
                    int px = originX + (int) Math.round(x * zoom);
                    int py = originY + (int) Math.round(y * zoom);
                    int sz = (int) Math.ceil(zoom);
                    g2d.fillRect(px, py, sz, sz);
                }
            }
        }

        // 3. Draw Goal
        if (isVisible(snapshot.goalX(), snapshot.goalY())) {
            int px = originX + (int) Math.round(snapshot.goalX() * zoom);
            int py = originY + (int) Math.round(snapshot.goalY() * zoom);
            int sz = (int) Math.ceil(zoom);
            g2d.setColor(new Color(50, 200, 50));
            g2d.fillRect(px, py, sz, sz);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(px, py, sz, sz);
        }

        // 4. Draw Path
        if (snapshot.path() != null && !snapshot.path().isEmpty()) {
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3f));

            int prevX = originX + (int) Math.round((snapshot.robotX() + 0.5) * zoom);
            int prevY = originY + (int) Math.round((snapshot.robotY() + 0.5) * zoom);

            for (Position p : snapshot.path()) {
                int nextX = originX + (int) Math.round((p.x() + 0.5) * zoom);
                int nextY = originY + (int) Math.round((p.y() + 0.5) * zoom);
                g2d.drawLine(prevX, prevY, nextX, nextY);
                prevX = nextX;
                prevY = nextY;
            }
        }

        // 5. Draw Robot
        if (isVisible(snapshot.robotX(), snapshot.robotY())) {
            int px = originX + (int) Math.round(snapshot.robotX() * zoom);
            int py = originY + (int) Math.round(snapshot.robotY() * zoom);
            int sz = (int) Math.ceil(zoom);
            g2d.setColor(Color.BLUE);
            g2d.fillOval(px, py, sz, sz);
        }

        // 6. Border around the map
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRect(originX, originY, mapPixelW, mapPixelH);
    }

    private boolean isVisible(int x, int y) {
        return x >= cameraX - 1 && x < cameraX + getWidth() / zoom + 1 &&
               y >= cameraY - 1 && y < cameraY + getHeight() / zoom + 1;
    }
}