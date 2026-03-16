package pixel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ToolbarPanel extends JPanel {
    private final DrawController controller;
    private final Pixel mainFrame;
    private final PixelCanvas canvas;
    
    private List<JButton> toolButtons = new ArrayList<>();
    private List<Color> recentColors = new ArrayList<>();
    private JPanel recentColorsPanel, contentPanel, previewPanel, currentColorDisplay;

    private final Color BG_COLOR = new Color(32, 33, 36);      
    private final Color ACCENT_BLUE = new Color(138, 180, 248); 
    private final Color BTN_BG = new Color(60, 64, 67);       
    private final Color TEXT_SECONDARY = new Color(154, 160, 166);

    public ToolbarPanel(DrawController controller, Pixel mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        this.canvas = mainFrame.getCanvas();

        setPreferredSize(new Dimension(280, 0));
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        setupUI();
        
        JScrollPane sp = new JScrollPane(contentPanel);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_COLOR);
        add(sp, BorderLayout.CENTER);
    }

    private void setupUI() {
        // 1.
        addHeader("ÖNİZLEME");
        previewPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Color[][] grid = canvas.getGrid();
                int pix = Math.max(1, 140 / grid.length);
                for (int r = 0; r < grid.length; r++)
                    for (int c = 0; c < grid[0].length; c++) {
                        g.setColor(grid[r][c]);
                        g.fillRect(c * pix + 20, r * pix + 5, pix, pix);
                    }
            }
        };
        previewPanel.setPreferredSize(new Dimension(240, 150));
        previewPanel.setBackground(Color.BLACK);
        contentPanel.add(previewPanel);

        // 2. color 
        addHeader("AKTİF RENK");
        currentColorDisplay = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(controller.getCurrentColor());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
        };
        currentColorDisplay.setPreferredSize(new Dimension(240, 40));
        currentColorDisplay.setOpaque(false);
        contentPanel.add(currentColorDisplay);

        // 3. (Undo/Redo)
        addHeader("İŞLEMLER");
        JPanel editGroup = new JPanel(new GridLayout(1, 2, 5, 0));
        editGroup.setOpaque(false);
        editGroup.add(createActionButton("Geri Al", e -> { canvas.undo(); refreshPreview(); }));
        editGroup.add(createActionButton("İleri Al", e -> { canvas.redo(); refreshPreview(); }));
        contentPanel.add(editGroup);

        // 4. tools
        addHeader("ARAÇLAR");
        JPanel toolGroup = new JPanel(new GridLayout(2, 2, 5, 5));
        toolGroup.setOpaque(false);
        addToolButton(toolGroup, "Kalem", DrawController.Tool.PENCIL);
        addToolButton(toolGroup, "Kova", DrawController.Tool.BUCKET);
        addToolButton(toolGroup, "Silgi", DrawController.Tool.ERASER);
        toolGroup.add(createActionButton("Izgara", e -> canvas.toggleGrid()));
        contentPanel.add(toolGroup);

        // 5. protect pixel
        addHeader("GÜVENLİK");
        JCheckBox protectToggle = new JCheckBox("Boyalı Alanları Koru");
        protectToggle.setForeground(Color.WHITE);
        protectToggle.setOpaque(false);
        protectToggle.setFocusPainted(false);
        protectToggle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        protectToggle.addActionListener(e -> {
            boolean selected = protectToggle.isSelected();
            controller.setProtectionEnabled(selected);
            protectToggle.setForeground(selected ? ACCENT_BLUE : Color.WHITE);
        });
        contentPanel.add(protectToggle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 6. canvas 
        addHeader("TUVAL BOYUTU");
        String[] sizes = {"16", "32", "64", "128"};
        JComboBox<String> sizeCombo = new JComboBox<>(sizes);
        sizeCombo.setSelectedItem("32");
        sizeCombo.setMaximumSize(new Dimension(240, 30));
        sizeCombo.addActionListener(e -> mainFrame.changeGridSize(Integer.parseInt((String)sizeCombo.getSelectedItem())));
        contentPanel.add(sizeCombo);

        // 7. color
        addHeader("PALET");
        JButton p = createBaseButton("Renk Seçici");
        p.setBackground(ACCENT_BLUE);
        p.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Seç", controller.getCurrentColor());
            if(c != null) { controller.setCurrentColor(c); addRecentColor(c); }
        });
        contentPanel.add(p);
        recentColorsPanel = new JPanel(new GridLayout(0, 6, 4, 4));
        recentColorsPanel.setOpaque(false);
        contentPanel.add(recentColorsPanel);

        // 8. file
        addHeader("DOSYA");
        JPanel fileGroup = new JPanel(new GridLayout(1, 2, 5, 0));
        fileGroup.setOpaque(false);
        fileGroup.add(createActionButton("Kaydet", e -> mainFrame.saveCanvasAsPNG()));
        fileGroup.add(createActionButton("Yükle", e -> {
            JFileChooser j = new JFileChooser();
            if(j.showOpenDialog(mainFrame) == JFileChooser.APPROVE_OPTION) mainFrame.loadImageCanvas(j.getSelectedFile());
        }));
        contentPanel.add(fileGroup);
    }

    private JButton createBaseButton(String t) {
        JButton b = new JButton(t) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(getBackground().equals(ACCENT_BLUE) ? Color.BLACK : Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent())/2 - 2);
                g2.dispose();
            }
        };
        b.setMaximumSize(new Dimension(240, 35));
        b.setBackground(BTN_BG);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        return b;
    }

    private void addToolButton(JPanel p, String t, DrawController.Tool tl) {
        JButton b = createBaseButton(t);
        b.putClientProperty("tool", tl);
        b.addActionListener(e -> { controller.setTool(tl); updateButtonStyles(); });
        toolButtons.add(b);
        p.add(b);
    }

    private JButton createActionButton(String t, java.awt.event.ActionListener al) {
        JButton b = createBaseButton(t); b.addActionListener(al); return b;
    }

    public void updateButtonStyles() {
        for(JButton b : toolButtons) {
            boolean sel = b.getClientProperty("tool") == controller.getCurrentTool();
            b.setBackground(sel ? ACCENT_BLUE.darker() : BTN_BG);
        }
        if(currentColorDisplay != null) currentColorDisplay.repaint();
    }

    public void addRecentColor(Color c) {
        recentColors.remove(c); recentColors.add(0, c);
        if(recentColors.size() > 12) recentColors.remove(12);
        recentColorsPanel.removeAll();
        for(Color rc : recentColors) {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(rc); g.fillRoundRect(0,0,getWidth(),getHeight(),4,4);
                }
            };
            b.setPreferredSize(new Dimension(30,30));
            b.addActionListener(e -> { controller.setCurrentColor(rc); currentColorDisplay.repaint(); });
            recentColorsPanel.add(b);
        }
        revalidate(); repaint();
    }

    public void refreshPreview() { if(previewPanel != null) previewPanel.repaint(); }
    
    private void addHeader(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(TEXT_SECONDARY);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setBorder(new EmptyBorder(10, 0, 5, 0));
        contentPanel.add(l);
    }
}