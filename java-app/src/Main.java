import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main extends JPanel implements ActionListener {

    private final int SIZE = 600;
    private final int CELL = 25;
    private final LinkedList<Point> snake = new LinkedList<>();
    private final Random random = new Random();
    private final Timer timer;

    private Point food;
    private char direction = 'R';
    private char nextDirection = 'R';
    private boolean running = false;
    private int score = 0;

    private volatile String connectionStatus = "Connecting...";
    private volatile Process arduinoProcess;

    public Main() {
        setPreferredSize(new Dimension(SIZE, SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        control("UP");
                        break;
                    case KeyEvent.VK_DOWN:
                        control("DOWN");
                        break;
                    case KeyEvent.VK_LEFT:
                        control("LEFT");
                        break;
                    case KeyEvent.VK_RIGHT:
                        control("RIGHT");
                        break;
                    case KeyEvent.VK_SPACE:
                        control("START");
                        break;
                }
            }
        });

        timer = new Timer(150, this);
        restart();
        running = false;
        timer.start();

        connectArduino();
    }

    private void connectArduino() {

        Thread serialThread = new Thread(() -> {

            try {

                String script =
                        "$ErrorActionPreference = 'Stop'; " +
                                "$p = New-Object System.IO.Ports.SerialPort " +
                                "COM8,9600,None,8,One; " +
                                "try { " +
                                "$p.Open(); " +
                                "Start-Sleep -Seconds 2; " +
                                "Write-Output 'CONNECTED'; " +
                                "while ($true) { " +
                                "Write-Output ($p.ReadLine().Trim()); " +
                                "} " +
                                "} finally { " +
                                "if ($p.IsOpen) { $p.Close() } " +
                                "}";

                ProcessBuilder builder = new ProcessBuilder(
                        "powershell.exe",
                        "-NoProfile",
                        "-NonInteractive",
                        "-Command",
                        script
                );

                builder.redirectErrorStream(true);

                arduinoProcess = builder.start();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                arduinoProcess.getInputStream()
                        )
                );

                String line;
                boolean startPressed = false;

                while ((line = reader.readLine()) != null) {

                    String command = line.trim();

                    System.out.println(command);

                    if (command.equals("CONNECTED")) {

                        connectionStatus = "Arduino Connected - COM8";
                        SwingUtilities.invokeLater(this::repaint);
                        continue;
                    }

                    if (command.equals("START")) {

                        if (startPressed) continue;

                        startPressed = true;

                    } else {

                        startPressed = false;
                    }

                    if (command.equals("UP") ||
                            command.equals("DOWN") ||
                            command.equals("LEFT") ||
                            command.equals("RIGHT") ||
                            command.equals("START")) {

                        SwingUtilities.invokeLater(
                                () -> control(command)
                        );
                    }
                }

                connectionStatus = "Arduino Disconnected";

            } catch (Exception e) {

                connectionStatus = "Connection Failed";
                System.out.println(e.getMessage());

            } finally {

                if (arduinoProcess != null) {
                    arduinoProcess.destroy();
                }

                SwingUtilities.invokeLater(this::repaint);
            }

        });

        serialThread.setDaemon(true);
        serialThread.start();
    }

    public void control(String command) {

        switch (command) {

            case "UP":
                if (direction != 'D') nextDirection = 'U';
                break;

            case "DOWN":
                if (direction != 'U') nextDirection = 'D';
                break;

            case "LEFT":
                if (direction != 'R') nextDirection = 'L';
                break;

            case "RIGHT":
                if (direction != 'L') nextDirection = 'R';
                break;

            case "START":
                if (!running) restart();
                break;
        }
    }

    private void restart() {

        snake.clear();

        snake.add(new Point(300, 300));
        snake.add(new Point(275, 300));
        snake.add(new Point(250, 300));

        direction = 'R';
        nextDirection = 'R';

        score = 0;
        running = true;

        createFood();
        repaint();
    }

    private void createFood() {

        do {

            food = new Point(
                    random.nextInt(SIZE / CELL) * CELL,
                    random.nextInt(SIZE / CELL) * CELL
            );

        } while (snake.contains(food));
    }

    public void actionPerformed(ActionEvent e) {

        if (!running) return;

        direction = nextDirection;

        Point head = new Point(snake.getFirst());

        switch (direction) {

            case 'U':
                head.y -= CELL;
                break;

            case 'D':
                head.y += CELL;
                break;

            case 'L':
                head.x -= CELL;
                break;

            case 'R':
                head.x += CELL;
                break;
        }

        boolean eating = head.equals(food);

        if (!eating) {
            snake.removeLast();
        }

        if (head.x < 0 || head.x >= SIZE ||
                head.y < 0 || head.y >= SIZE ||
                snake.contains(head)) {

            running = false;
            repaint();
            return;
        }

        snake.addFirst(head);

        if (eating) {

            score++;

            if (snake.size() ==
                    (SIZE / CELL) * (SIZE / CELL)) {

                running = false;
                food = null;

            } else {

                createFood();
            }
        }

        repaint();
    }

    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        g.setColor(new Color(35, 35, 35));

        for (int i = 0; i < SIZE; i += CELL) {

            g.drawLine(i, 0, i, SIZE);
            g.drawLine(0, i, SIZE, i);
        }

        if (food != null) {

            g.setColor(Color.RED);
            g.fillOval(food.x, food.y, CELL, CELL);
        }

        for (Point p : snake) {

            g.setColor(Color.GREEN);

            g.fillRoundRect(
                    p.x, p.y,
                    CELL - 2, CELL - 2, 8, 8
            );
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));

        g.drawString("Score: " + score, 15, 30);

        if (!running) {

            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(0, 0, SIZE, SIZE);

            g.setColor(Color.GREEN);
            g.setFont(new Font("Arial", Font.BOLD, 42));

            g.drawString(
                    food == null ? "YOU WIN" : "SNAKE GAME",
                    150, 260
            );

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));

            g.drawString("Score: " + score, 250, 310);

            g.drawString(
                    "Press JOYSTICK to play",
                    155, 360
            );
        }

        g.setFont(new Font("Arial", Font.PLAIN, 15));

        if (connectionStatus.startsWith("Arduino Connected")) {

            g.setColor(Color.GREEN);

        } else {

            g.setColor(Color.ORANGE);
        }

        g.drawString(connectionStatus, 15, 580);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Snake Arduino Game");

            Main game = new Main();

            frame.add(game);
            frame.pack();

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);

            frame.addWindowListener(new WindowAdapter() {

                public void windowClosing(WindowEvent e) {

                    if (game.arduinoProcess != null) {

                        game.arduinoProcess.destroy();
                    }
                }
            });

            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}
