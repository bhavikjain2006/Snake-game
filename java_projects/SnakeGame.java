// Fixed version of SnakeGame with layout fixes, sound logic correction, improved apple logic,
// better collision bounds, and restart bug fixes

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.sound.sampled.*;
import java.io.File;
import java.util.Random;
public class SnakeGame extends JPanel implements ActionListener {
    private final int WIDTH = 800;
    private final int HEIGHT = 600;
    private final int UNIT_SIZE = 25;
    private final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private final int DELAY = 75;
    private boolean paused = false;
    private int highScore = 0;
    private Clip appleSound;
    private Clip gameOverSound;

    private int[] x = new int[GAME_UNITS];
    private int[] y = new int[GAME_UNITS];
    private int bodyParts = 6;
    private int applesEaten;
    private int appleX;
    private int appleY;
    private char direction = 'R';
    private boolean running = false;
    private Timer timer;
    private Random random;
    private JButton restartButton;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private static JFrame frame;

    public SnakeGame() {
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        this.setLayout(null);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Ink Free", Font.BOLD, 20));
        scoreLabel.setBounds(10, 10, 150, 30);
        this.add(scoreLabel);

        highScoreLabel = new JLabel("High Score: 0");
        highScoreLabel.setForeground(Color.WHITE);
        highScoreLabel.setFont(new Font("Ink Free", Font.BOLD, 20));
        highScoreLabel.setBounds(WIDTH - 200, 10, 180, 30);
        this.add(highScoreLabel);

        try {
            appleSound = AudioSystem.getClip();
            appleSound.open(AudioSystem.getAudioInputStream(new File("resources/apple.wav")));

            gameOverSound = AudioSystem.getClip();
            gameOverSound.open(AudioSystem.getAudioInputStream(new File("resources/gameover.wav")));
        } catch (Exception e) {
            e.printStackTrace();
        }

        startGame();
    }

    public void startGame() {
        applesEaten = 0;
        bodyParts = 6;
        direction = 'R';
        x = new int[GAME_UNITS];
        y = new int[GAME_UNITS];
        for (int i = 0; i < bodyParts; i++) {
            x[i] = 100 - i * UNIT_SIZE;
            y[i] = 100;
        }
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (paused) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Ink Free", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("PAUSED", (WIDTH - metrics.stringWidth("PAUSED")) / 2, HEIGHT / 2);
            return;
        }

        if (!running) {
            gameOver(g);
            return;
        }

        g.setColor(Color.RED);
        g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

        for (int i = 0; i < bodyParts; i++) {
            g.setColor(i == 0 ? Color.GREEN : new Color(45, 180, 0));
            g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
        }
    }

    public void newApple() {
        int attempts = 0;
        do {
            appleX = random.nextInt(WIDTH / UNIT_SIZE) * UNIT_SIZE;
            appleY = random.nextInt(HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            attempts++;
            if (attempts > 1000) break;
        } while (isAppleOnSnake(appleX, appleY));
    }

    private boolean isAppleOnSnake(int ax, int ay) {
        for (int i = 0; i < bodyParts; i++) {
            if (x[i] == ax && y[i] == ay) return true;
        }
        return false;
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U' -> y[0] -= UNIT_SIZE;
            case 'D' -> y[0] += UNIT_SIZE;
            case 'L' -> x[0] -= UNIT_SIZE;
            case 'R' -> x[0] += UNIT_SIZE;
        }
    }

    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            scoreLabel.setText("Score: " + applesEaten);

            if (applesEaten > highScore) {
                highScore = applesEaten;
                highScoreLabel.setText("High Score: " + highScore);
            }

            if (appleSound != null) {
                appleSound.setFramePosition(0);
                appleSound.start();
            }

            newApple();
        }
    }

    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) running = false;
        }

        if (x[0] < 0 || x[0] >= WIDTH || y[0] < 0 || y[0] >= HEIGHT) running = false;

        if (!running) timer.stop();
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (WIDTH - metrics1.stringWidth("Game Over")) / 2, HEIGHT / 2);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Ink Free", Font.BOLD, 40));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (WIDTH - metrics2.stringWidth("Score: " + applesEaten)) / 2, HEIGHT / 2 + 50);

        if (gameOverSound != null) {
            gameOverSound.setFramePosition(0);
            gameOverSound.start();
        }

        if (restartButton == null) {
            restartButton = new JButton("Restart");
            restartButton.setBounds((WIDTH - 100) / 2, HEIGHT / 2 + 100, 100, 40);
            restartButton.setFont(new Font("Ink Free", Font.BOLD, 20));
            restartButton.setFocusPainted(false);
            restartButton.setBackground(Color.GREEN);
            restartButton.setForeground(Color.WHITE);
            restartButton.addActionListener(e -> {
                frame.remove(restartButton);
                restartButton = null;
                startGame();
                frame.repaint();
            });
            frame.add(restartButton);
            frame.revalidate();
            frame.repaint();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> { if (direction != 'R') direction = 'L'; }
                case KeyEvent.VK_RIGHT -> { if (direction != 'L') direction = 'R'; }
                case KeyEvent.VK_UP -> { if (direction != 'D') direction = 'U'; }
                case KeyEvent.VK_DOWN -> { if (direction != 'U') direction = 'D'; }
                case KeyEvent.VK_SPACE -> {
                    paused = !paused;
                    if (paused) timer.stop();
                    else timer.start();
                }
            }
        }
    }

    public static void main(String[] args) {
        frame = new JFrame("Snake Game");
        SnakeGame game = new SnakeGame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(game);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
