import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Random;

public class TicTacToe extends JFrame {
    private CardLayout layout = new CardLayout();
    private JPanel mainPanel = new JPanel(layout);
    private JPanel homePanel, modePanel, diffPanel, aboutPanel, gamePanel;

    private JButton[][] buttons;
    private int gridSize = 3;
    private boolean vsComputer = false;
    private String player1 = "Player 1", player2 = "Player 2", currentPlayer = "X";
    private String[][] board;
    private boolean gameActive = false;
    private JLabel turnLabel;
    private Random rand = new Random();
    private static final String SAVE_FILE = "tictactoe_save.dat";

    // Strike line class
    class StrikePanel extends JPanel {
        private int winType = -1, index = -1, size;
        private float progress = 0f;
        private Color color = Color.GREEN;

        public StrikePanel(int size) {
            this.size = size;
            setOpaque(false);
        }

        public void setWin(int type, int idx, Color c) {
            this.winType = type;
            this.index = idx;
            this.color = c;
            this.progress = 0f;
            animateLine();
        }

        private void animateLine() {
            Timer timer = new Timer(10, null);
            timer.addActionListener(e -> {
                progress += 0.02f;
                if (progress >= 1f) {
                    progress = 1f;
                    ((Timer)e.getSource()).stop();
                }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (winType == -1) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int w = getWidth(), h = getHeight(), cw = w / size, ch = h / size, m = 25;

            switch (winType) {
                case 0 -> g2.drawLine(
                        m, ch * index + ch / 2,
                        m + (int)((w - 2 * m) * progress), ch * index + ch / 2);
                case 1 -> g2.drawLine(
                        cw * index + cw / 2, m,
                        cw * index + cw / 2, m + (int)((h - 2 * m) * progress));
                case 2 -> g2.drawLine(
                        m, m,
                        m + (int)((w - 2 * m) * progress), m + (int)((h - 2 * m) * progress));
                case 3 -> g2.drawLine(
                        w - m, m,
                        w - m - (int)((w - 2 * m) * progress), m + (int)((h - 2 * m) * progress));
            }
        }
    }

    private StrikePanel strikePanel;
    private int round = 1;
    private int p1Wins = 0, p2Wins = 0;
    private final int TOTAL_ROUNDS = 3;
    private int winType = -1;
    private int winIndex = -1;

    public TicTacToe() {
        setTitle("Tic Tac Toe");
        setSize(700, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);

        homePanel = createHomePanel();
        modePanel = createModePanel();
        diffPanel = createDifficultyPanel();
        aboutPanel = createAboutPanel();

        mainPanel.add(homePanel, "Home");
        mainPanel.add(modePanel, "Mode");
        mainPanel.add(diffPanel, "Difficulty");
        mainPanel.add(aboutPanel, "About");

        add(mainPanel);
        layout.show(mainPanel, "Home");
        setVisible(true);
    }

    private JPanel createBox(String titleText) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setPreferredSize(new Dimension(400, 450));
        box.setBackground(Color.WHITE);

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(title);

        wrapper.add(box, gbc);
        wrapper.putClientProperty("innerBox", box);
        return wrapper;
    }

    private JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 22));
        b.setBackground(new Color(70, 130, 180));
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(280, 60));
        b.setPreferredSize(new Dimension(280, 60));
        b.setMargin(new Insets(15, 0, 15, 0));
        b.setOpaque(true);
        return b;
    }

    private JPanel createHomePanel() {
        JPanel panel = createBox("TIC TAC TOE");
        JPanel box = (JPanel) panel.getClientProperty("innerBox");

        JButton newGame = createButton("New Game");
        newGame.addActionListener(e -> layout.show(mainPanel, "Mode"));
        JButton cont = createButton("Continue Game");
        cont.addActionListener(e -> {
            if (loadGame()) startGame(true);
            else JOptionPane.showMessageDialog(this, "No saved game found!", "Continue Game", JOptionPane.ERROR_MESSAGE);
        });
        JButton about = createButton("About Game");
        about.addActionListener(e -> layout.show(mainPanel, "About"));
        JButton exit = createButton("Exit");
        exit.addActionListener(e -> System.exit(0));

        box.add(Box.createVerticalGlue());
        box.add(newGame);
        box.add(Box.createRigidArea(new Dimension(0, 15)));
        box.add(cont);
        box.add(Box.createRigidArea(new Dimension(0, 15)));
        box.add(about);
        box.add(Box.createRigidArea(new Dimension(0, 15)));
        box.add(exit);
        box.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createModePanel() {
        JPanel panel = createBox("Choose Mode");
        JPanel box = (JPanel) panel.getClientProperty("innerBox");

        JButton friend = createButton("Play with Friends");
        friend.addActionListener(e -> {
            vsComputer = false;
            player1 = getName("Enter Player 1 Name:", "Player 1");
            player2 = getName("Enter Player 2 Name:", "Player 2");
            layout.show(mainPanel, "Difficulty");
        });
        JButton comp = createButton("Play with Computer");
        comp.addActionListener(e -> {
            vsComputer = true;
            player1 = getName("Enter Your Name:", "You");
            player2 = "Computer";
            layout.show(mainPanel, "Difficulty");
        });
        JButton back = createButton("⬅️");
        back.addActionListener(e -> layout.show(mainPanel, "Home"));

        box.add(Box.createVerticalGlue());
        box.add(friend);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(comp);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(back);
        box.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createDifficultyPanel() {
        JPanel panel = createBox("Choose Difficulty");
        JPanel box = (JPanel) panel.getClientProperty("innerBox");

        JButton easy = createButton("Easy");
        easy.addActionListener(e -> { gridSize = 3; startGame(false); });
        JButton normal = createButton("Normal");
        normal.addActionListener(e -> { gridSize = 4; startGame(false); });
        JButton hard = createButton("Hard");
        hard.addActionListener(e -> { gridSize = 5; startGame(false); });
        JButton back = createButton("Back");
        back.addActionListener(e -> layout.show(mainPanel, "Mode"));

        box.add(Box.createVerticalGlue());
        box.add(easy);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(normal);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(hard);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(back);
        box.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createAboutPanel() {
        JPanel panel = createBox("About Game");
        JPanel box = (JPanel) panel.getClientProperty("innerBox");

        JTextArea info = new JTextArea(
                "\nHow to Play:\n\n" +
                        "• Player 1 uses 'X' (red), Player 2 or Computer uses 'O' (blue).\n\n" +
                        "• Get 3 in a row, column, or diagonal to win.\n\n" +
                        "• Winning line appears in the winner's color!"
        );
        info.setFont(new Font("SansSerif", Font.PLAIN, 17));
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setBackground(Color.WHITE);
        info.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JScrollPane scroll = new JScrollPane(info);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(360, 200));

        JButton back = createButton("Back");
        back.addActionListener(e -> layout.show(mainPanel, "Home"));

        box.add(scroll);
        box.add(Box.createRigidArea(new Dimension(0, 20)));
        box.add(back);
        return panel;
    }

    private void startGame(boolean fromSave) {
        if (round > TOTAL_ROUNDS) {
            showMatchResult();
            return;
        }

        gamePanel = new JPanel(new BorderLayout());
        gamePanel.setBackground(Color.WHITE);

        if (!fromSave) board = new String[gridSize][gridSize];
        buttons = new JButton[gridSize][gridSize];
        gameActive = true;
        if (!fromSave) currentPlayer = "X";

        strikePanel = new StrikePanel(gridSize);

        turnLabel = new JLabel("Round " + round + " - " +
                (currentPlayer.equals("X") ? player1 : player2) + "'s Turn (" + currentPlayer + ")", SwingConstants.CENTER);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(turnLabel, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(gridSize, gridSize));
        grid.setOpaque(false);
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                JButton btn = new JButton(board[i][j] == null ? "" : board[i][j]);
                btn.setFont(new Font("SansSerif", Font.BOLD, gridSize == 3 ? 48 : gridSize == 4 ? 40 : 30));
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                if ("X".equals(btn.getText())) btn.setForeground(Color.RED);
                if ("O".equals(btn.getText())) btn.setForeground(Color.BLUE);
                final int r = i, c = j;
                btn.addActionListener(e -> makeMove(btn, r, c));
                buttons[i][j] = btn;
                grid.add(btn);
            }
        }

        JPanel layered = new JPanel();
        layered.setLayout(new OverlayLayout(layered));
        layered.setOpaque(false);
        layered.add(strikePanel);
        layered.add(grid);

        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);
        JButton home = createButton("Home");
        home.addActionListener(e -> { saveGame(); layout.show(mainPanel, "Home"); });
        bottom.add(home);

        gamePanel.add(top, BorderLayout.NORTH);
        gamePanel.add(layered, BorderLayout.CENTER);
        gamePanel.add(bottom, BorderLayout.SOUTH);
        mainPanel.add(gamePanel, "Game");
        layout.show(mainPanel, "Game");
    }

    private void makeMove(JButton btn, int row, int col) {
        if (!btn.getText().equals("") || !gameActive) return;
        btn.setText(currentPlayer);
        btn.setForeground(currentPlayer.equals("X") ? Color.RED : Color.BLUE);
        board[row][col] = currentPlayer;

        if (checkWinner(currentPlayer, row, col)) {
            gameActive = false;
            deleteSave();
            highlightWinningCells(currentPlayer.equals("X") ? Color.RED : Color.BLUE);
            JOptionPane.showMessageDialog(this,
                    (currentPlayer.equals("X") ? player1 : player2) + " Wins Round " + round + "!",
                    "Round Over", JOptionPane.PLAIN_MESSAGE);
            if (currentPlayer.equals("X")) p1Wins++; else p2Wins++;
            round++;
            SwingUtilities.invokeLater(() -> startGame(false));
            return;
        }

        if (isFull()) {
            gameActive = false;
            deleteSave();
            JOptionPane.showMessageDialog(this, "Round " + round + " is a DRAW!", "Round Over", JOptionPane.PLAIN_MESSAGE);
            round++;
            SwingUtilities.invokeLater(() -> startGame(false));
            return;
        }

        currentPlayer = currentPlayer.equals("X") ? "O" : "X";
        turnLabel.setText("Round " + round + " - " +
                (currentPlayer.equals("X") ? player1 : player2) + "'s Turn (" + currentPlayer + ")");
        if (vsComputer && currentPlayer.equals("O")) {
            new Thread(() -> {
                try { Thread.sleep(600); } catch (InterruptedException ignored) {}
                computerSmartMove();
            }).start();
        }
        saveGame();
    }

    private boolean checkWinner(String sym, int r, int c) {
        boolean row = true, col = true, d1 = true, d2 = true;

        for (int j = 0; j < gridSize; j++)
            if (!sym.equals(board[r][j])) row = false;
        if (row) { winType = 0; winIndex = r; return true; }

        for (int i = 0; i < gridSize; i++)
            if (!sym.equals(board[i][c])) col = false;
        if (col) { winType = 1; winIndex = c; return true; }

        for (int i = 0; i < gridSize; i++)
            if (!sym.equals(board[i][i])) d1 = false;
        if (d1) { winType = 2; winIndex = 0; return true; }

        for (int i = 0; i < gridSize; i++)
            if (!sym.equals(board[i][gridSize - 1 - i])) d2 = false;
        if (d2) { winType = 3; winIndex = 0; return true; }

        return false;
    }

    private void highlightWinningCells(Color color) {
        if (winType == 0) for (int j = 0; j < gridSize; j++) buttons[winIndex][j].setForeground(color);
        else if (winType == 1) for (int i = 0; i < gridSize; i++) buttons[i][winIndex].setForeground(color);
        else if (winType == 2) for (int i = 0; i < gridSize; i++) buttons[i][i].setForeground(color);
        else if (winType == 3) for (int i = 0; i < gridSize; i++) buttons[i][gridSize - 1 - i].setForeground(color);

        strikePanel.setWin(winType, winIndex, color);
    }

    private boolean isFull() {
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                if (board[i][j] == null || board[i][j].isEmpty()) return false;
        return true;
    }

    private void computerSmartMove() {
        if (tryMove("O")) return;
        if (tryMove("X")) return;
        int i, j;
        do {
            i = rand.nextInt(gridSize);
            j = rand.nextInt(gridSize);
        } while (!buttons[i][j].getText().equals(""));
        buttons[i][j].doClick();
    }

    private boolean tryMove(String sym) {
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                if (board[i][j] == null || board[i][j].equals("")) {
                    board[i][j] = sym;
                    boolean win = checkWinner(sym, i, j);
                    board[i][j] = "";
                    if (win) { buttons[i][j].doClick(); return true; }
                }
        return false;
    }

    private void saveGame() {
        try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            o.writeObject(board);
            o.writeObject(player1);
            o.writeObject(player2);
            o.writeObject(currentPlayer);
            o.writeBoolean(vsComputer);
            o.writeInt(gridSize);
            o.writeInt(round);
            o.writeInt(p1Wins);
            o.writeInt(p2Wins);
        } catch (IOException ignored) {}
    }

    private boolean loadGame() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            board = (String[][]) in.readObject();
            player1 = (String) in.readObject();
            player2 = (String) in.readObject();
            currentPlayer = (String) in.readObject();
            vsComputer = in.readBoolean();
            gridSize = in.readInt();
            round = in.readInt();
            p1Wins = in.readInt();
            p2Wins = in.readInt();
            gameActive = true;
            return true;
        } catch (Exception e) { return false; }
    }

    private void deleteSave() {
        File f = new File(SAVE_FILE);
        if (f.exists()) f.delete();
    }

    private void showMatchResult() {
        String msg;
        if (p1Wins > p2Wins) msg = player1 + " wins the match!";
        else if (p2Wins > p1Wins) msg = player2 + " wins the match!";
        else msg = "Match Draw!";
        JOptionPane.showMessageDialog(this, msg + "\nFinal Score:\n" + player1 + ": " + p1Wins + "\n" + player2 + ": " + p2Wins, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        round = 1; p1Wins = 0; p2Wins = 0;
        layout.show(mainPanel, "Home");
    }

    private String getName(String prompt, String defaultName) {
        String name = JOptionPane.showInputDialog(this, prompt, defaultName);
        if (name == null || name.trim().isEmpty()) name = defaultName;
        return name.trim();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToe::new);
    }
}
