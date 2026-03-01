package org.cis1200.MineSweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileNotFoundException;
import java.io.IOException;

public class GameBoard extends JPanel {
    private MineSweeper ms;
    private JLabel status;
    private JLabel timerLabel;
    private int numSecondsPassed;
    private Timer timer;

    //MineSweeper constructor
    public GameBoard(JLabel statusInit, String filename) throws IOException {
        this.status = statusInit;
        setPreferredSize(new Dimension(800, 600));
        try {
            this.ms = new MineSweeper(filename);
        } catch (IOException e) {
            throw new FileNotFoundException("File could not be loaded");
        }

        startTimer();
        setUp();


        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                // Calculate dimensions based on current size of the panel
                int cellWidth = getWidth() / ms.getWidth();
                int cellHeight = getHeight() / ms.getHeight();

                // Calculate column and row based on the click coordinates
                int col = e.getX() / cellWidth;
                int row = e.getY() / cellHeight;

                // Check if the calculated row and col are within the board bounds
                if (row >= ms.getHeight() || col >= ms.getWidth()) {
                    return;
                }

                if (SwingUtilities.isRightMouseButton(e)) {
                    ms.toggleFlag(row, col);
                } else {
                    ms.revealCell(row, col);
                }
                updateStatus();
                repaint();
            }
        });
    }

    private void updateStatus() {
        if (ms.isGameOver()) {
            status.setText("Game Over");
        } else if (ms.isWin()) {
            status.setText("You Win!");
        } else {
            status.setText("Don't hit a mine");
        }
    }

    private void setUp() {
        setLayout(new BorderLayout());
        timerLabel = new JLabel("Time: 0");
        add(timerLabel, BorderLayout.NORTH);
    }

    private void startTimer() {
        timer = new Timer(1000, e -> {
            if (ms.isGameOver() || ms.isWin()) {
                timer.stop();
            } else {
                numSecondsPassed++;
                timerLabel.setText("Time: " + numSecondsPassed);
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int cellWidth = getWidth() / ms.getWidth();
        int cellHeight = getHeight() / ms.getHeight();

        for (int i = 0; i < ms.getHeight(); i++) {
            for (int j = 0; j < ms.getWidth(); j++) {
                int x = j * cellWidth;
                int y = i * cellHeight;

                if (ms.isRevealed(i, j)) {
                    if (ms.isMine(i, j)) {
                        g.setColor(Color.RED);
                        g.fillRect(x, y, cellWidth, cellHeight);
                    } else {
                        g.setColor(Color.WHITE);
                        g.fillRect(x, y, cellWidth, cellHeight);
                        int surroundingMines = ms.getSurroundingMines(i, j);
                        if (surroundingMines > 0) {
                            g.setColor(Color.BLACK);
                            g.drawString(Integer.toString(surroundingMines),
                                    x + cellWidth / 2, y + cellHeight / 2);
                        }
                    }
                } else if (ms.isFlagged(i, j)) {
                    g.setColor(Color.BLUE);
                    g.fillRect(x, y, cellWidth, cellHeight);
                } else {
                    g.setColor(Color.GRAY);
                    g.fillRect(x, y, cellWidth, cellHeight);
                }
                g.setColor(Color.BLACK);
                g.drawRect(x, y, cellWidth, cellHeight);
            }
        }
    }

}
