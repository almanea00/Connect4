package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Connect4GUI extends JFrame {

    private final int TILE_SIZE = 80;
    private final int WIDTH = 7;
    private final int HEIGHT = 6;
    private final int PADDING = 10;

    private final Connect4 game = new Connect4();
    private final BoardPanel boardPanel = new BoardPanel();

    private final Connect4Ai Ai = new Connect4Ai();
    private final Executor thread = Executors.newSingleThreadExecutor();

    public Connect4GUI() {
        setTitle("Connect 4 - Swing");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);


        boardPanel.setPreferredSize(new Dimension(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE));
        boardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (game.getTurn()) return;

                int col = e.getX() / TILE_SIZE;

                if (game.playAMove(col)) {
                    boardPanel.repaint();

                    if (game.checkForWin()) {
                        JOptionPane.showMessageDialog(boardPanel, "Red wins!");
                        boardPanel.removeMouseListener(this);
                        return;
                    }
                    game.switchTurns();

                    thread.execute(() -> {
                        int aiCol = Ai.play(game);
                        boolean aiMoved = game.playAMove(aiCol);

                        if (aiMoved) {
                            SwingUtilities.invokeLater(() -> {
                                boardPanel.repaint();

                                if (game.checkForWin()) {
                                    JOptionPane.showMessageDialog(boardPanel, "Yellow wins!");
                                    boardPanel.removeMouseListener(this);
                                } else {
                                    game.switchTurns(); // Back to Red
                                }
                            });
                        }
                    });
                }
            }
        });

        add(boardPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    class BoardPanel extends JPanel {

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.setColor(new Color(0x004D99));
            g.fillRect(0, 0, getWidth(), getHeight());

            for (int col = 0; col < 7; col++) {
                for (int row = 0; row < 6; row++) {
                    int bitIndex = col * 7 + row;
                    long bit = 1L << bitIndex;

                    int x = col * TILE_SIZE + PADDING;
                    int y = (6 - 1 - row) * TILE_SIZE + PADDING;
                    int size = TILE_SIZE - 2 * PADDING;

                    if ((game.getBitBoard() & bit) == 0) {
                        g.setColor(Color.BLACK);
                    } else if ((game.getPiecesBitBoard() & bit) != 0) {
                        g.setColor(game.getTurn() ? Color.YELLOW : Color.RED);
                    } else {
                        g.setColor(game.getTurn() ? Color.RED : Color.YELLOW);
                    }

                    g.fillOval(x, y, size, size);
                }
            }
        }
    }
}