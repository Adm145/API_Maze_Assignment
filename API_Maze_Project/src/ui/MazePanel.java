package ui;

import javax.swing.*;
import java.awt.*;
import model.MazeModel;

public class MazePanel extends JPanel {
 private MazeModel mazeModel;
    private final int cellSize = 1; 

    public MazePanel() {
        setBackground(Color.DARK_GRAY); 
    }

    public void setMazeModel(MazeModel mazeModel) {
        this.mazeModel = mazeModel;
        if (mazeModel != null) {
            
            int panelWidth = mazeModel.getWidth() * cellSize;
            int panelHeight = mazeModel.getHeight() * cellSize;
            setPreferredSize(new Dimension(panelWidth, panelHeight));
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (mazeModel == null) return;

        
        for (int y = 0; y < mazeModel.getHeight(); y++) {
            for (int x = 0; x < mazeModel.getWidth(); x++) {
                
                
                if (mazeModel.isPartOfSolution(x, y)) {
                    g.setColor(Color.decode(mazeModel.getPathColorHex()));
                } else if (mazeModel.isWalkable(x, y)) {
                    g.setColor(Color.WHITE); 
                } else {
                    g.setColor(Color.decode(mazeModel.getWallColorHex())); 
                }
                
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);

                if (mazeModel.isDrawGrid() && cellSize > 1) {
                    g.setColor(Color.decode(mazeModel.getGridColorHex()));
                    g.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }
    }
}