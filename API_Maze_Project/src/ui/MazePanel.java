package ui;

import javax.swing.*;
import java.awt.*;
import model.MazeModel;

public class MazePanel extends JPanel {
 private MazeModel mazeModel;
    private final int cellSize = 5; // גודל קבוע לכל משבצת במבוך בפיקסלים

    public MazePanel() {
        setBackground(Color.DARK_GRAY); // רקע כהה מסביב למבוך בשביל הקונטרסט
    }

    public void setMazeModel(MazeModel mazeModel) {
        this.mazeModel = mazeModel;
        if (mazeModel != null) {
            // קביעת הגודל הפיזי של הקנבס לפי כמות המשבצות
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

        // לולאה כפולה שרצה ומציירת משבצת-משבצת
        for (int y = 0; y < mazeModel.getHeight(); y++) {
            for (int x = 0; x < mazeModel.getWidth(); x++) {
                
                // קביעת הצבע בהתאם למידע מהמודל
                if (mazeModel.isPartOfSolution(x, y)) {
                    g.setColor(Color.decode(mazeModel.getPathColorHex()));
                } else if (mazeModel.isWalkable(x, y)) {
                    g.setColor(Color.WHITE); // שביל פתוח
                } else {
                    g.setColor(Color.decode(mazeModel.getWallColorHex())); // קיר
                }
                
                // ציור הריבוע המלא במיקום הנכון על המסך
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);

                // ציור רשת ה-Grid במידה והשרת ביקש זאת ב-JSON
                if (mazeModel.isDrawGrid()) {
                    g.setColor(Color.decode(mazeModel.getGridColorHex()));
                    g.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }
    }
}