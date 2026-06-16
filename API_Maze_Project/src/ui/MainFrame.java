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
    private Thread animationThread;

    public MainFrame() {
        setTitle("Maze Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(800, 600);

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
            } else {
                JOptionPane.showMessageDialog(this, "Solution found! Animating...", "תוצאה", JOptionPane.INFORMATION_MESSAGE);
            }

            animationThread = new Thread(() -> {
                SwingUtilities.invokeLater(() -> {
                    checkSolutionButton.setEnabled(false);
                });

                int delay = activeMazeModel.getAnimationDelayMs();

                for (Point p : solutionPath) {
                    if (Thread.currentThread().isInterrupted()) return;
                    SwingUtilities.invokeLater(() -> {
                        activeMazeModel.addToSolution(p);
                        mazePanel.repaint();
                    });

                    try {
                        Thread.sleep(delay); 
                    } catch (InterruptedException ie) {
                        return;
                    }
                }

                SwingUtilities.invokeLater(() -> {
                    checkSolutionButton.setEnabled(true);
                });
            });
            animationThread.start();
        }); 
    } 

    public void resetAnimation() {
        if (animationThread != null && animationThread.isAlive()) {
            animationThread.interrupt();
        }
        if (activeMazeModel != null) {
            activeMazeModel.clearSolution();
        }
        mazePanel.repaint();
        checkSolutionButton.setEnabled(false);
    }

    public void displayMaze(MazeModel mazeModel) {
        resetAnimation();
        this.activeMazeModel = mazeModel;
        mazePanel.setMazeModel(mazeModel);
        checkSolutionButton.setEnabled(true);
        pack();
        setLocationRelativeTo(null);
    }
} 