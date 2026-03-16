package pixel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayDeque;
import java.util.Deque;

public class DrawController implements MouseListener, MouseMotionListener, MouseWheelListener {

    // Enumeration of available drawing tools
    public enum Tool {
        PENCIL, BUCKET, ERASER
    }

    // Reference to the canvas
    private final PixelCanvas canvas;

    // Reference to the main application window
    private final Pixel mainFrame;

    // Currently selected tool
    private Tool currentTool = Tool.PENCIL;

    // Currently selected drawing color
    private Color currentColor = Color.BLACK;

    // If enabled, prevents drawing over already painted pixels
    private boolean isProtectionEnabled = false;

    public DrawController(PixelCanvas canvas, Pixel mainFrame) {

        this.canvas = canvas;
        this.mainFrame = mainFrame;
    }

    // Handles drawing logic when mouse is pressed or dragged
    private void handleInput(MouseEvent e) {

        int cs = canvas.getCellSize();

        int col = e.getX() / cs;
        int row = e.getY() / cs;

        if (row < 0 || row >= canvas.getGrid().length ||
            col < 0 || col >= canvas.getGrid()[0].length)
            return;

        Color targetColor = canvas.getGrid()[row][col];

        boolean isRightClick = SwingUtilities.isRightMouseButton(e);

        boolean isEraser = (currentTool == Tool.ERASER);

        // Protection mode prevents overwriting painted pixels
        if (isProtectionEnabled && !isRightClick && !isEraser) {

            if (!targetColor.equals(Color.WHITE))
                return;
        }

        if (isRightClick || isEraser) {

            // Right click or eraser clears the pixel
            canvas.setPixel(row, col, Color.WHITE);

        } else if (currentTool == Tool.PENCIL) {

            // Pencil draws using selected color
            canvas.setPixel(row, col, currentColor);
        }

        mainFrame.getToolbar().refreshPreview();
    }

    @Override
    public void mousePressed(MouseEvent e) {

        int cs = canvas.getCellSize();

        int col = e.getX() / cs;
        int row = e.getY() / cs;

        if (row < 0 || row >= canvas.getGrid().length ||
            col < 0 || col >= canvas.getGrid()[0].length)
            return;

        if (currentTool == Tool.BUCKET && !SwingUtilities.isRightMouseButton(e)) {

            Color targetColor = canvas.getGrid()[row][col];

            if (isProtectionEnabled && !targetColor.equals(Color.WHITE))
                return;

            if (!targetColor.equals(currentColor)) {

                canvas.saveState();

                floodFill(row, col, targetColor, currentColor);
            }

        } else {

            canvas.saveState();

            handleInput(e);
        }

        mainFrame.syncRecentColor(currentColor);

        mainFrame.getToolbar().refreshPreview();
    }

    // Iterative flood fill algorithm (avoids stack overflow)
    private void floodFill(int startR, int startC, Color target, Color repl) {

        Color[][] grid = canvas.getGrid();

        int rows = grid.length;
        int cols = grid[0].length;

        Deque<int[]> queue = new ArrayDeque<>();

        queue.push(new int[]{startR, startC});

        while (!queue.isEmpty()) {

            int[] pos = queue.pop();

            int r = pos[0];
            int c = pos[1];

            if (r < 0 || r >= rows || c < 0 || c >= cols)
                continue;

            if (!grid[r][c].equals(target))
                continue;

            canvas.setPixel(r, c, repl);

            queue.push(new int[]{r + 1, c});
            queue.push(new int[]{r - 1, c});
            queue.push(new int[]{r, c + 1});
            queue.push(new int[]{r, c - 1});
        }
    }

    // Zoom control via mouse wheel
    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

        int direction = (int) Math.signum(e.getPreciseWheelRotation());

        canvas.zoom(direction);
    }

    public void setProtectionEnabled(boolean enabled) {

        this.isProtectionEnabled = enabled;
    }

    @Override
    public void mouseDragged(MouseEvent e) {

        if (currentTool != Tool.BUCKET)
            handleInput(e);
    }

    public void setTool(Tool t) { this.currentTool = t; }

    public Tool getCurrentTool() { return currentTool; }

    public void setCurrentColor(Color c) { this.currentColor = c; }

    public Color getCurrentColor() { return currentColor; }

    @Override public void mouseMoved(MouseEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}