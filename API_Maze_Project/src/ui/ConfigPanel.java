package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import network.MazeDataManager;
import org.json.JSONObject;
import model.MazeModel;

public class ConfigPanel extends JPanel {

    private JTextField widthField;
    private JTextField heightField;
    private JTextArea configDisplayArea;
    private JButton refreshButton;
    private JButton getMazeButton;

    //in loadConfig()
    private String wallCellColor;
    private String pathColor;
    private boolean drawGrid;
    private String gridColor;
    private int animationDelayMs; 

    public ConfigPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel inputPanel = new JPanel(new FlowLayout());
        widthField = new JTextField("30", 5);
        heightField = new JTextField("30", 5);
        inputPanel.add(new JLabel("Width (5-100):"));
        inputPanel.add(widthField);
        inputPanel.add(new JLabel("Height (5-100):"));
        inputPanel.add(heightField);
        add(inputPanel);

        configDisplayArea = new JTextArea(6, 30);
        configDisplayArea.setEditable(false);
        configDisplayArea.setText("Loading config...");
        add(new JScrollPane(configDisplayArea));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        refreshButton = new JButton("Refresh Config");
        getMazeButton = new JButton("Get Maze");
        getMazeButton.setEnabled(false);
        buttonPanel.add(refreshButton);
        buttonPanel.add(getMazeButton);
        add(buttonPanel);

        getMazeButton.addActionListener(e -> getMazeImage(widthField, heightField, refreshButton, getMazeButton));
        refreshButton.addActionListener(e -> {
            MainFrame mainFrame = (MainFrame) SwingUtilities.getWindowAncestor(this);
            if (mainFrame != null) mainFrame.resetAnimation();
            loadConfig();
        });

        loadConfig();
    }

    private void getMazeImage(JTextField widthField, JTextField heightField, JButton refreshButton, JButton getMazeButton) {
        int width = 30;
        int height = 30;
        try {
            width = Integer.parseInt(widthField.getText().trim());
            height = Integer.parseInt(heightField.getText().trim());
            if (width < 5 || width > 100) width = 30;
            if (height < 5 || height > 100) height = 30;
        } catch (NumberFormatException ex) {
            width = 30;
            height = 30;
        }

        widthField.setText(String.valueOf(width));
        heightField.setText(String.valueOf(height));

        final int finalWidth = width;
        final int finalHeight = height;
        new Thread(() -> {
            try {
                BufferedImage mazeImage = MazeDataManager.createMazeImage(finalWidth, finalHeight);
                MazeModel mazeModel = new MazeModel(finalWidth, finalHeight);
                System.out.println(mazeImage);
                mazeModel.decodeImage(mazeImage);
                mazeModel.setConfig(wallCellColor, pathColor, drawGrid, gridColor, animationDelayMs);

                System.out.println("Success!");

                SwingUtilities.invokeLater(() -> {
                    getMazeButton.setEnabled(true);
                    refreshButton.setEnabled(true);

                    MainFrame mainFrame = (MainFrame) SwingUtilities.getWindowAncestor(this);
                    if (mainFrame != null) {
                        mainFrame.displayMaze(mazeModel);
                    }
                });
            } catch (Exception ex) {
                System.out.println("Failed to fetch maze image: " + ex);
            }
        }).start();
    }

    private void loadConfig() {

        configDisplayArea.setText("Fetching new maze data..");
        getMazeButton.setEnabled(false);
        refreshButton.setEnabled(false);

        new Thread(() -> {
            String jsonData = MazeDataManager.getMazeData();
            if (jsonData != null) {
                try {
                    JSONObject parsedJson = new JSONObject(jsonData);
                    wallCellColor = parsedJson.getString("wallCellColor");
                    pathColor = parsedJson.getString("pathColor");
                    drawGrid = parsedJson.getBoolean("drawGrid");
                    gridColor = parsedJson.getString("gridColor");
                    animationDelayMs = parsedJson.getInt("animationDelayMs");
                    SwingUtilities.invokeLater(() -> {
                        configDisplayArea.setText("Maze Config:\n" +
                                "Wall Cell Color: " + wallCellColor + "\n" +
                                "Path Color: " + pathColor + "\n" +
                                "Draw Grid: " + drawGrid + "\n" +
                                "Grid Color: " + gridColor + "\n" +
                                "Animation Delay (ms): " + animationDelayMs);       
                        getMazeButton.setEnabled(true);
                        refreshButton.setEnabled(true);
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        configDisplayArea.setText("Failed to load data.\n" + e);
                        getMazeButton.setEnabled(false);
                        refreshButton.setEnabled(true);
                    });
                }

            }
        }).start();
    }
}
