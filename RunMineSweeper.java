package org.cis1200.MineSweeper;

import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.File;

public class RunMineSweeper implements Runnable {
    private JFrame frame;
    private GameBoard board;
    private JLabel status;

    public static final String EASY_MODE = "files/easy.txt";
    public static final String HARD_MODE = "files/hard.txt";

    public static final String SAVED_GAME = "files/saved.txt";

    private void showInstructions() {
        String instructions = "Welcome to Minesweeper!\n"
                + "Instructions:\n"
                + "- Left click to reveal a cell.\n"
                + "- Right click to flag a cell.\n"
                + "- The numbers on the board represent how many mines are adjacent to a square.\n"
                + "- The game ends when all non-mine cells are revealed or a mine is clicked.\n"
                + "- Now, what you are waiting for? Go sweep some mines!";
        JOptionPane.showMessageDialog(frame, instructions,
                "Game Instructions", JOptionPane.INFORMATION_MESSAGE);
    }


    public void run() {
        frame = new JFrame("Minesweeper");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocation(300, 300);
        frame.setLayout(new BorderLayout());

        status = new JLabel("Choose difficulty level:");
        frame.add(status, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel();
        JButton easyButton = new JButton("Easy");
        JButton hardButton = new JButton("Hard");
        JButton loadButton = new JButton("Load Game");
        easyButton.addActionListener(e -> loadGame(EASY_MODE));
        hardButton.addActionListener(e -> loadGame(HARD_MODE));
        loadButton.addActionListener(e -> loadGame(SAVED_GAME));
        buttonPanel.add(easyButton);
        buttonPanel.add(hardButton);
        buttonPanel.add(loadButton);
        frame.add(buttonPanel, BorderLayout.NORTH);

        showInstructions();

        frame.pack();
        frame.setVisible(true);
    }



    private void loadGame(String filename) {
        File file = new File(filename);
        if (!file.exists() || file.length() == 0) {
            status.setText("No saved game to load, please start a new game.");
            return;
        }
        try {
            if (board != null) {
                frame.remove(board);
            }
            try {
                board = new GameBoard(status, filename);
            } catch (IOException e) {
                throw new FileNotFoundException("Could not load board");
            }

            frame.add(board, BorderLayout.CENTER);
            frame.pack();
            status.setText("Game in progress...");
        } catch (FileNotFoundException e) {
            status.setText("Failed to load game: " + e.getMessage());
        }
    }
}