package model;
import java.awt.image.BufferedImage;

public class MazeModel {
    private int width;
    private int height;
    private boolean[][] grid;

    private String wallColorHex;
    private String pathColorHex;
    private boolean drawGrid;
    private String gridColorHex;
    private int animationDelayMs;

    private java.util.List<java.awt.Point> currentSolutionPath = new java.util.ArrayList<>();

    public MazeModel(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new boolean[height][width]; // height שורות, width עמודות
    }

    public void decodeImage(BufferedImage image) {
       if (image == null) return;

    // הגנה אקדמית: מוודאים שגודל המטריצה תואם בדיוק לפיקסלים של התמונה שהתקבלה
    int imgWidth = image.getWidth();
    int imgHeight = image.getHeight();
    
    // עדכון המידות למקרה שהשרת החזיר תמונה במידות מעט שונות
    this.width = imgWidth;
    this.height = imgHeight;
    this.grid = new boolean[imgHeight][imgWidth];

    for (int y = 0; y < imgHeight; y++) {
        for (int x = 0; x < imgWidth; x++) {
            int rgb = image.getRGB(x, y);
            
            // בדיקה סיבית (Bitwise): מבודדים את ערוצי ה-RGB (אדום, ירוק, כחול) ומתעלמים מה-Alpha
            int red = (rgb >> 16) & 0xFF;
            int green = (rgb >> 8) & 0xFF;
            int blue = rgb & 0xFF;

            // אם הפיקסל הוא לבן (או קרוב מאוד ללבן מושלם) - זהו נתיב הליכה
            if (red > 240 && green > 240 && blue > 240) {
                grid[y][x] = true;  // שביל חופשי (לבן)
            } else {
                grid[y][x] = false; // קיר (כל צבע אחר שהשרת הגדיר)
            }
        }
    }
    }

    public void setConfig(String wallColor, String pathColor, boolean drawGrid, String gridColor, int delay) {
        this.wallColorHex = wallColor;
        this.pathColorHex = pathColor;
        this.drawGrid = drawGrid;
        this.gridColorHex = gridColor;
        this.animationDelayMs = delay;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isWalkable(int x, int y) {
        return grid[y][x];
    }

    public String getWallColorHex() {
        return wallColorHex;
    }

    public String getPathColorHex() {
        return pathColorHex;
    }

    public boolean isDrawGrid() {
        return drawGrid;
    }

    public String getGridColorHex() {
        return gridColorHex;
    }

    public int getAnimationDelayMs() {
        return animationDelayMs;
    }

    //solution related methods
    public void clearSolution() {
        currentSolutionPath.clear();
    }

    public void addToSolution(java.awt.Point p) {
        currentSolutionPath.add(p);
    }

    public boolean isPartOfSolution(int x, int y) {
        return currentSolutionPath.contains(new java.awt.Point(x, y));
    }
}
