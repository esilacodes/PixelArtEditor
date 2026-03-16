package pixel;

import javax.swing.*;
import java.awt.*;
import java.util.Stack;

public class PixelCanvas extends JPanel {

    // Number of rows and columns in the pixel grid
    private int rows, cols;

    // Size of each pixel cell in screen pixels
    private int cellSize;

    // 2D array storing the color of each pixel
    private Color[][] grid;

    // Stack used to store previous states for undo functionality
    private Stack<Color[][]> undoStack = new Stack<>();

    // Stack used to restore undone states
    private Stack<Color[][]> redoStack = new Stack<>();

    // Determines whether grid lines should be drawn
    private boolean showGrid = true;

    public PixelCanvas(int rows, int cols, int cellSize) {

        this.rows = rows;
        this.cols = cols;
        this.cellSize = cellSize;

        // Create the pixel grid
        this.grid = new Color[rows][cols];

        // Initialize grid with default color
        clearGrid();

        // Update component size based on grid dimensions
        updateCanvasSize();

        // Set canvas background color
        setBackground(new Color(45, 45, 45));
    }

    // Fills the entire grid with white pixels
    private void clearGrid() {

        for (int i = 0; i < rows; i++) {

            for (int j = 0; j < cols; j++) {

                grid[i][j] = Color.WHITE;
            }
        }
    }

    // Handles zoom functionality by increasing or decreasing cell size
    public void zoom(int direction) {

        if (direction < 0 && cellSize < 120)
            cellSize += 4;

        else if (direction > 0 && cellSize > 4)
            cellSize -= 4;

        updateCanvasSize();
    }

    // Updates the panel size whenever zoom or grid size changes
    private void updateCanvasSize() {

        setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));

        revalidate();
        repaint();
    }

    // Enables or disables the grid overlay
    public void toggleGrid() {

        this.showGrid = !this.showGrid;

        repaint();
    }

    // Main rendering method that draws pixels and grid lines
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Draw each pixel cell
        for (int i = 0; i < rows; i++) {

            for (int j = 0; j < cols; j++) {

                g.setColor(grid[i][j]);

                g.fillRect(j * cellSize, i * cellSize, cellSize, cellSize);
            }
        }

        // Draw grid lines if enabled
        if (showGrid) {

            g.setColor(new Color(120, 120, 120, 80));

            for (int i = 0; i <= rows; i++)
                g.drawLine(0, i * cellSize, cols * cellSize, i * cellSize);

            for (int j = 0; j <= cols; j++)
                g.drawLine(j * cellSize, 0, j * cellSize, rows * cellSize);
        }
    }

    // Updates the color of a specific pixel
    public void setPixel(int r, int c, Color color) {

        if (r >= 0 && r < rows && c >= 0 && c < cols) {

            grid[r][c] = color;

            repaint();
        }
    }

    // Saves the current grid state for undo functionality
    public void saveState() {

        undoStack.push(copyGrid(grid));

        redoStack.clear();

        // Prevent memory overflow by limiting history size
        if (undoStack.size() > 50)
            undoStack.remove(0);
    }

    // Restores the previous grid state
    public void undo() {

        if (!undoStack.isEmpty()) {

            redoStack.push(copyGrid(grid));

            grid = undoStack.pop();

            repaint();
        }
    }

    // Re-applies a previously undone action
    public void redo() {

        if (!redoStack.isEmpty()) {

            undoStack.push(copyGrid(grid));

            grid = redoStack.pop();

            repaint();
        }
    }

    // Creates a deep copy of the pixel grid
    private Color[][] copyGrid(Color[][] original) {

        Color[][] copy = new Color[rows][cols];

        for (int i = 0; i < rows; i++)
            System.arraycopy(original[i], 0, copy[i], 0, cols);

        return copy;
    }

    // Changes the resolution of the canvas grid
    public void resizeGrid(int s) {

        this.rows = s;
        this.cols = s;

        // Create new grid
        this.grid = new Color[s][s];

        clearGrid();

        // Reset history stacks
        undoStack.clear();
        redoStack.clear();

        updateCanvasSize();
    }

    public int getCellSize() {
        return cellSize;
    }

    public Color[][] getGrid() {
        return grid;
    }
}