package pixel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Pixel extends JFrame {

    // Main drawing canvas where the pixel grid is rendered
    private PixelCanvas canvas;

    // Controller that handles all mouse interactions and drawing logic
    private DrawController controller;

    // Left toolbar that contains tools, palette and actions
    private ToolbarPanel toolbar;

    public Pixel() {

        // Set application window title
        setTitle("PixelForge PRO");

        // Close the program when the window is closed
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Create canvas with default grid size (32x32) and cell size (20px)
        canvas = new PixelCanvas(32, 32, 20);

        // Create controller responsible for handling drawing actions
        controller = new DrawController(canvas, this);

        // Attach mouse listeners so the controller can receive input events
        canvas.addMouseListener(controller);
        canvas.addMouseMotionListener(controller);
        canvas.addMouseWheelListener(controller);

        // Initialize the toolbar UI
        toolbar = new ToolbarPanel(controller, this);

        // Place toolbar on the left and canvas in the center
        add(toolbar, BorderLayout.WEST);
        add(new JScrollPane(canvas), BorderLayout.CENTER);

        // Setup keyboard shortcuts
        setupHotkeys();

        // Adjust window size to fit components
        pack();

        // Center the window on screen
        setLocationRelativeTo(null);
    }

    // Changes the size of the pixel grid
    public void changeGridSize(int s) {
        canvas.resizeGrid(s);
        toolbar.refreshPreview();
    }

    // Saves the current canvas content as a PNG image
    public void saveCanvasAsPNG() {

        JFileChooser fc = new JFileChooser();

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

            try {

                Color[][] grid = canvas.getGrid();

                // Export scale (makes pixels larger in exported image)
                int scale = 16;

                BufferedImage img = new BufferedImage(
                        grid[0].length * scale,
                        grid.length * scale,
                        BufferedImage.TYPE_INT_ARGB);

                Graphics2D g2 = img.createGraphics();

                // Convert each pixel in the grid into a rectangle in the image
                for (int r = 0; r < grid.length; r++) {
                    for (int c = 0; c < grid[0].length; c++) {
                        g2.setColor(grid[r][c]);
                        g2.fillRect(c * scale, r * scale, scale, scale);
                    }
                }

                g2.dispose();

                // Write PNG file
                ImageIO.write(img, "PNG", fc.getSelectedFile());

            } catch (Exception e) {

                JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
            }
        }
    }

    // Loads an external image and maps it onto the canvas grid
    public void loadImageCanvas(File f) {

        try {

            BufferedImage img = ImageIO.read(f);

            int rows = canvas.getGrid().length;
            int cols = canvas.getGrid()[0].length;

            // Scale image to match the grid resolution
            Image scaled = img.getScaledInstance(cols, rows, Image.SCALE_SMOOTH);

            BufferedImage temp = new BufferedImage(cols, rows, BufferedImage.TYPE_INT_ARGB);

            Graphics2D g = temp.createGraphics();
            g.drawImage(scaled, 0, 0, null);
            g.dispose();

            // Save current state for undo
            canvas.saveState();

            // Transfer pixels from image into canvas grid
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    canvas.setPixel(r, c, new Color(temp.getRGB(c, r), true));
                }
            }

            toolbar.refreshPreview();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, "Resim yüklenemedi!");
        }
    }

    // Registers global keyboard shortcuts
    private void setupHotkeys() {

        JComponent r = getRootPane();

        InputMap im = r.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = r.getActionMap();

        // CTRL + Z = Undo
        im.put(KeyStroke.getKeyStroke("control Z"), "undo");

        am.put("undo", new AbstractAction() {

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {

                canvas.undo();
                toolbar.refreshPreview();
            }
        });
    }

    // Synchronizes selected color with the toolbar's recent colors
    public void syncRecentColor(Color c) {
        toolbar.addRecentColor(c);
    }

    public ToolbarPanel getToolbar() {
        return toolbar;
    }

    public PixelCanvas getCanvas() {
        return canvas;
    }

    public static void main(String[] args) {

        try {

            // Use the system look and feel for a more native UI
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        } catch (Exception e) {}

        // Launch application on the Swing event thread
        SwingUtilities.invokeLater(() -> new Pixel().setVisible(true));
    }
}