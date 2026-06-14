package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import model.MazeModel;
import model.PathFinder;

public class MainFrame extends JFrame {
    private MazePanel mazePanel;
    private ConfigPanel configPanel;
    private JButton checkSolutionButton;
    private MazeModel activeMazeModel;

    public MainFrame() {
        setTitle("Maze Game");
        setSize(100, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
        
        setLayout(new BorderLayout());

        configPanel = new ConfigPanel();
        add(configPanel, BorderLayout.NORTH);

        mazePanel = new MazePanel();
        JScrollPane scrollPane = new JScrollPane(mazePanel);
        add(scrollPane, BorderLayout.CENTER);

        checkSolutionButton = new JButton("Check Solution");
        checkSolutionButton.setEnabled(false);
        checkSolutionButton.setFont(new Font("Arial", Font.BOLD, 16));
        add(checkSolutionButton, BorderLayout.SOUTH);

        checkSolutionButton.addActionListener(e -> {
            if (activeMazeModel == null) return;
            
            activeMazeModel.clearSolution();
            mazePanel.repaint();
            
            List<Point> solutionPath = PathFinder.findPath(activeMazeModel);
            if (solutionPath == null) {
                JOptionPane.showMessageDialog(this, "No solution found!", "תוצאה", JOptionPane.WARNING_MESSAGE);
                return;
            }

            new Thread(() -> {
                SwingUtilities.invokeLater(() -> {
                    checkSolutionButton.setEnabled(false);
                });

                int delay = activeMazeModel.getAnimationDelayMs();

                for (Point p : solutionPath) {
                    activeMazeModel.addToSolution(p); 
                    mazePanel.repaint(); 

                    try {
                        Thread.sleep(delay); 
                    } catch (InterruptedException ie) {
                        ie.printStackTrace();
                    }
                }

                SwingUtilities.invokeLater(() -> {
                    checkSolutionButton.setEnabled(true);
                });
            }).start();
        }); 
    } 

    public void displayMaze(MazeModel mazeModel) {
        this.activeMazeModel = mazeModel;
        mazePanel.setMazeModel(mazeModel);
        checkSolutionButton.setEnabled(true);
    }
} 