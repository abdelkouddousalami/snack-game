import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        new CharacterSelection();
    }
}

class CharacterSelection extends JFrame {
    private Image[] characterImages;
    private int selectedCharacter = 0;
    private JPanel selectionPanel;
    
    public CharacterSelection() {
        loadCharacterImages();
        setupSelectionScreen();
    }
    
    private void loadCharacterImages() {
        characterImages = new Image[5];
        try {
            for (int i = 0; i < 5; i++) {
                characterImages[i] = ImageIO.read(new File("img/snack" + (i + 1) + ".jpg"));
            }
        } catch (IOException e) {
            System.err.println("Error loading character images: " + e.getMessage());
            for (int i = 0; i < 5; i++) {
                characterImages[i] = createPlaceholderImage(i);
            }
        }
    }
    
    private Image createPlaceholderImage(int index) {
        BufferedImage img = new BufferedImage(60, 60, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.MAGENTA};
        g2d.setColor(colors[index]);
        g2d.fillRect(0, 0, 60, 60);
        g2d.setColor(Color.BLACK);
        g2d.drawString("C" + (index + 1), 25, 35);
        g2d.dispose();
        return img;
    }
    
    private void setupSelectionScreen() {
        setTitle("Choose Your Character!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Choose Your Snake Character", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, BorderLayout.NORTH);
        
        selectionPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(new Color(25, 25, 25));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                int startX = 50;
                int y = 100;
                for (int i = 0; i < characterImages.length; i++) {
                    int x = startX + i * 100;
                    
                    if (i == selectedCharacter) {
                        g2d.setColor(Color.YELLOW);
                        g2d.setStroke(new BasicStroke(3));
                        g2d.drawRect(x - 5, y - 5, 70, 70);
                    }
                    
                    g2d.drawImage(characterImages[i], x, y, 60, 60, null);
                    
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 16));
                    g2d.drawString("" + (i + 1), x + 25, y + 80);
                }
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 18));
                String instructions = "Use LEFT/RIGHT arrows to select, ENTER to start!";
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(instructions)) / 2;
                g2d.drawString(instructions, textX, 250);
            }
        };
        
        selectionPanel.setFocusable(true);
        selectionPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        selectedCharacter = (selectedCharacter - 1 + characterImages.length) % characterImages.length;
                        selectionPanel.repaint();
                        break;
                    case KeyEvent.VK_RIGHT:
                        selectedCharacter = (selectedCharacter + 1) % characterImages.length;
                        selectionPanel.repaint();
                        break;
                    case KeyEvent.VK_ENTER:
                        startGame();
                        break;
                }
            }
        });
        
        add(selectionPanel, BorderLayout.CENTER);
        
        getContentPane().setBackground(new Color(25, 25, 25));
        setVisible(true);
        selectionPanel.requestFocus();
    }
    
    private void startGame() {
        dispose();
        new SnakeGame(characterImages, selectedCharacter);
    }
}

class SnakeGame extends JFrame {
    private GamePanel gamePanel;
    
    public SnakeGame(Image[] characterImages, int selectedCharacter) {
        setTitle("Snake Game - Character: " + (selectedCharacter + 1));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        gamePanel = new GamePanel(characterImages, selectedCharacter);
        add(gamePanel);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class BonusCharacter {
    public int x, y;
    public double realX, realY;
    public int characterIndex;
    public int direction;
    public long lastMoveTime;
    public boolean isMoving;
    
    public double limbAnimationOffset = 0;
    public boolean leftFootForward = true;
    public boolean leftHandForward = true;
    
    public BonusCharacter(int x, int y, int characterIndex) {
        this.x = x;
        this.y = y;
        this.realX = x;
        this.realY = y;
        this.characterIndex = characterIndex;
        this.direction = new Random().nextInt(4); // 0=lfo9, 1=lte7t, 2=lisser, 3=liman
        this.lastMoveTime = System.currentTimeMillis();
        this.isMoving = false;
    }
    
    public void updateAnimation() {
        if (isMoving) {
            limbAnimationOffset += 0.3;
            if (limbAnimationOffset > Math.PI * 2) {
                limbAnimationOffset = 0;
                leftFootForward = !leftFootForward;
                leftHandForward = !leftHandForward;
            }
        }
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {
    private final int BOARD_WIDTH = 800;
    private final int BOARD_HEIGHT = 600;
    private final int UNIT_SIZE = 20;
    private final int DELAY = 100;
    
    private ArrayList<Point> snake;
    private Point food;
    private char direction = 'R';
    private boolean running = false;
    private Timer timer;
    private Random random;
    private int score = 0;
    private int foodEaten = 0;
    
    private Image[] characterImages;
    private int selectedCharacter;
    private ArrayList<BonusCharacter> bonusCharacters;
    
    private double snakeX, snakeY;
    private double targetX, targetY;
    private long lastMoveTime;
    
    public GamePanel(Image[] characterImages, int selectedCharacter) {
        this.characterImages = characterImages;
        this.selectedCharacter = selectedCharacter;
        this.bonusCharacters = new ArrayList<>();
        
        random = new Random();
        this.setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        this.setBackground(new Color(25, 25, 25));
        this.setFocusable(true);
        this.addKeyListener(this);
        
        startGame();
    }
    
    public void startGame() {
        snake = new ArrayList<>();
        snake.add(new Point(0, 0));
        snake.add(new Point(0, UNIT_SIZE));
        snake.add(new Point(0, UNIT_SIZE * 2));
        
        bonusCharacters.clear();
        foodEaten = 0;
        
        snakeX = snake.get(0).x;
        snakeY = snake.get(0).y;
        targetX = snakeX;
        targetY = snakeY;
        
        newFood();
        running = true;
        lastMoveTime = System.currentTimeMillis();
        timer = new Timer(16, this); 
        timer.start();
    }
    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (running) {
            g2d.setColor(new Color(40, 40, 40));
            for (int i = 0; i < BOARD_HEIGHT / UNIT_SIZE; i++) {
                g2d.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, BOARD_HEIGHT);
                g2d.drawLine(0, i * UNIT_SIZE, BOARD_WIDTH, i * UNIT_SIZE);
            }
            
            drawFood(g2d);
            
            drawBonusCharacters(g2d);
            
            drawSnake(g2d);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics metrics = getFontMetrics(g2d.getFont());
            g2d.drawString("Score: " + score + " | Food: " + foodEaten + "/3", 10, 25);
        } else {
            gameOver(g2d);
        }
    }
    
    private void drawFood(Graphics2D g2d) {
        g2d.setColor(new Color(255, 100, 100, 50));
        g2d.fillOval(food.x - 5, food.y - 5, UNIT_SIZE + 10, UNIT_SIZE + 10);
        
        g2d.setColor(new Color(255, 50, 50));
        g2d.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);
        
        g2d.setColor(new Color(255, 200, 200));
        g2d.fillOval(food.x + 3, food.y + 3, UNIT_SIZE - 6, UNIT_SIZE - 6);
    }
    
    private void drawBonusCharacters(Graphics2D g2d) {
        for (BonusCharacter bonus : bonusCharacters) {
            bonus.updateAnimation();
            
            int centerX = (int)bonus.realX + UNIT_SIZE / 2;
            int centerY = (int)bonus.realY + UNIT_SIZE / 2;
            
            g2d.setColor(new Color(255, 0, 0, 100));
            g2d.fillOval((int)bonus.realX - 5, (int)bonus.realY - 5, UNIT_SIZE + 10, UNIT_SIZE + 10);
            
            drawHumanLimbs(g2d, bonus, centerX, centerY);
            
            g2d.drawImage(characterImages[bonus.characterIndex], 
                         (int)bonus.realX, (int)bonus.realY, UNIT_SIZE, UNIT_SIZE, null);
            
            g2d.setColor(new Color(255, 0, 0, 60));
            g2d.fillRect((int)bonus.realX, (int)bonus.realY, UNIT_SIZE, UNIT_SIZE);
        }
    }
    
    private void drawHumanLimbs(Graphics2D g2d, BonusCharacter bonus, int centerX, int centerY) {
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        double walkCycle = Math.sin(bonus.limbAnimationOffset);
        int armSwing = (int)(walkCycle * 8);
        int legSwing = (int)(walkCycle * 6);
        
        Color limbColor = new Color(150, 100, 100);
        g2d.setColor(limbColor);
       
        int leftArmStartX = centerX - 6;
        int leftArmStartY = centerY - 2;
        int leftArmEndX = leftArmStartX - 8 + (bonus.leftHandForward ? armSwing : -armSwing);
        int leftArmEndY = leftArmStartY + 12 + Math.abs(armSwing / 2);
        g2d.drawLine(leftArmStartX, leftArmStartY, leftArmEndX, leftArmEndY);
        
        g2d.fillOval(leftArmEndX - 2, leftArmEndY - 2, 4, 4);
        
        int rightArmStartX = centerX + 6;
        int rightArmStartY = centerY - 2;
        int rightArmEndX = rightArmStartX + 8 + (bonus.leftHandForward ? -armSwing : armSwing);
        int rightArmEndY = rightArmStartY + 12 + Math.abs(armSwing / 2);
        g2d.drawLine(rightArmStartX, rightArmStartY, rightArmEndX, rightArmEndY);
        
        g2d.fillOval(rightArmEndX - 2, rightArmEndY - 2, 4, 4);
        
      
        int leftLegStartX = centerX - 3;
        int leftLegStartY = centerY + 8;
        int leftLegEndX = leftLegStartX - 4 + (bonus.leftFootForward ? legSwing : -legSwing);
        int leftLegEndY = leftLegStartY + 15;
        g2d.drawLine(leftLegStartX, leftLegStartY, leftLegEndX, leftLegEndY);
        
        g2d.fillOval(leftLegEndX - 3, leftLegEndY - 2, 6, 4);
        
        int rightLegStartX = centerX + 3;
        int rightLegStartY = centerY + 8;
        int rightLegEndX = rightLegStartX + 4 + (bonus.leftFootForward ? -legSwing : legSwing);
        int rightLegEndY = rightLegStartY + 15;
        g2d.drawLine(rightLegStartX, rightLegStartY, rightLegEndX, rightLegEndY);
        
        g2d.fillOval(rightLegEndX - 3, rightLegEndY - 2, 6, 4);
        
        g2d.setStroke(new BasicStroke(1));
    }
    
    private void drawSnake(Graphics2D g2d) {
        for (int i = 0; i < snake.size(); i++) {
            if (i == 0) {
                int headX = (int) snakeX;
                int headY = (int) snakeY;
                
                g2d.drawImage(characterImages[selectedCharacter], headX, headY, UNIT_SIZE, UNIT_SIZE, null);
                
                g2d.setColor(new Color(100, 255, 100, 60));
                g2d.drawRoundRect(headX - 1, headY - 1, UNIT_SIZE + 2, UNIT_SIZE + 2, 6, 6);
            } else {
                float alpha = 1.0f - (i * 0.1f);
                if (alpha < 0.3f) alpha = 0.3f;
                
                Color bodyColor = new Color(50, 150, 50, (int)(255 * alpha));
                g2d.setColor(bodyColor);
                g2d.fillRoundRect(snake.get(i).x, snake.get(i).y, UNIT_SIZE, UNIT_SIZE, 6, 6);
                
                g2d.setColor(new Color(100, 200, 100, (int)(100 * alpha)));
                g2d.fillRoundRect(snake.get(i).x + 2, snake.get(i).y + 2, UNIT_SIZE - 8, UNIT_SIZE - 8, 4, 4);
            }
        }
    }
    
    public void newFood() {
        food = new Point(
            random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE,
            random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE
        );
    }
    
    public void move() {
        Point head = snake.get(0);
        
        switch (direction) {
            case 'U':
                targetY = head.y - UNIT_SIZE;
                targetX = head.x;
                break;
            case 'D':
                targetY = head.y + UNIT_SIZE;
                targetX = head.x;
                break;
            case 'L':
                targetX = head.x - UNIT_SIZE;
                targetY = head.y;
                break;
            case 'R':
                targetX = head.x + UNIT_SIZE;
                targetY = head.y;
                break;
        }
        
        Point newHead = new Point((int)targetX, (int)targetY);
        snake.add(0, newHead);
        
        if (newHead.equals(food)) {
            score++;
            foodEaten++;
            
            if (foodEaten % 3 == 0) {
                spawnBonusCharacter();
            }
            
            newFood();
        } else {
            snake.remove(snake.size() - 1);
        }
        
        snakeX = newHead.x;
        snakeY = newHead.y;
    }
    
    private void spawnBonusCharacter() {
        int bonusCharIndex;
        do {
            bonusCharIndex = random.nextInt(characterImages.length);
        } while (bonusCharIndex == selectedCharacter);
        
        int x, y;
        boolean validPosition;
        do {
            x = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            y = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            
            validPosition = true;
            Point testPoint = new Point(x, y);
            
            for (Point snakeSegment : snake) {
                if (snakeSegment.equals(testPoint)) {
                    validPosition = false;
                    break;
                }
            }
            
            if (food.equals(testPoint)) {
                validPosition = false;
            }
            
        } while (!validPosition);
        
        bonusCharacters.add(new BonusCharacter(x, y, bonusCharIndex));
    }
    
    private void updateBonusCharacters() {
        long currentTime = System.currentTimeMillis();
        Point snakeHead = snake.get(0);
        
        for (int i = bonusCharacters.size() - 1; i >= 0; i--) {
            BonusCharacter bonus = bonusCharacters.get(i);
            
            if (currentTime - bonus.lastMoveTime > 150) {
                int oldX = bonus.x;
                int oldY = bonus.y;
                
                double distToSnake = Math.sqrt(Math.pow(bonus.x - snakeHead.x, 2) + Math.pow(bonus.y - snakeHead.y, 2));
                
                if (distToSnake < UNIT_SIZE * 5) { 
                    runAwayFromSnake(bonus, snakeHead);
                } else {
                    randomMovement(bonus);
                }
                
                bonus.isMoving = (bonus.x != oldX || bonus.y != oldY);
                bonus.lastMoveTime = currentTime;
            } else {
                bonus.isMoving = (Math.abs(bonus.realX - bonus.x) > 1 || Math.abs(bonus.realY - bonus.y) > 1);
            }
            
            double progress = Math.min(1.0, (double)(currentTime - bonus.lastMoveTime) / 150);
            bonus.realX = bonus.x + (bonus.realX - bonus.x) * (1 - progress);
            bonus.realY = bonus.y + (bonus.realY - bonus.y) * (1 - progress);
        }
    }
    
    private void runAwayFromSnake(BonusCharacter bonus, Point snakeHead) {
        int deltaX = bonus.x - snakeHead.x;
        int deltaY = bonus.y - snakeHead.y;
        
        int newX = bonus.x;
        int newY = bonus.y;
        
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            newX = bonus.x + (deltaX > 0 ? UNIT_SIZE : -UNIT_SIZE);
        } else {
            newY = bonus.y + (deltaY > 0 ? UNIT_SIZE : -UNIT_SIZE);
        }
        
        if (isValidBonusPosition(newX, newY)) {
            bonus.x = newX;
            bonus.y = newY;
        }
    }
    
    private void randomMovement(BonusCharacter bonus) {
        int[] directions = {0, 1, 2, 3}; 
        int newDirection = directions[random.nextInt(4)];
        
        int newX = bonus.x;
        int newY = bonus.y;
        
        switch (newDirection) {
            case 0: newY -= UNIT_SIZE; break; 
            case 1: newY += UNIT_SIZE; break; 
           case 2: newX -= UNIT_SIZE; break; 
            case 3: newX += UNIT_SIZE; break; 
        }
        
        if (isValidBonusPosition(newX, newY)) {
            bonus.x = newX;
            bonus.y = newY;
        }
    }
    
    private boolean isValidBonusPosition(int x, int y) {
        if (x < 0 || x >= BOARD_WIDTH || y < 0 || y >= BOARD_HEIGHT) {
            return false;
        }
        
        Point testPoint = new Point(x, y);
        
        for (Point snakeSegment : snake) {
            if (snakeSegment.equals(testPoint)) {
                return false;
            }
        }
        
        return true;
    }
    
    private void checkBonusCollisions() {
        Point snakeHead = snake.get(0);
        
        for (int i = bonusCharacters.size() - 1; i >= 0; i--) {
            BonusCharacter bonus = bonusCharacters.get(i);
            if (snakeHead.x == bonus.x && snakeHead.y == bonus.y) {
                score += 5; 
                bonusCharacters.remove(i);
            }
        }
    }
    
    public void checkFood() {
        if (snake.get(0).equals(food)) {
            score++;
            newFood();
        }
    }
    
    public void checkCollisions() {
        for (int i = 1; i < snake.size(); i++) {
            if (snake.get(0).equals(snake.get(i))) {
                running = false;
            }
        }
        
        if (snake.get(0).x < 0 || snake.get(0).x >= BOARD_WIDTH || 
            snake.get(0).y < 0 || snake.get(0).y >= BOARD_HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
        }
    }
    
    public void gameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        
        g2d.setColor(Color.RED);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        FontMetrics metrics1 = getFontMetrics(g2d.getFont());
        g2d.drawString("Score: " + score, 
                      (BOARD_WIDTH - metrics1.stringWidth("Score: " + score)) / 2, 
                      g2d.getFont().getSize());
        
        g2d.setColor(Color.RED);
        g2d.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics2 = getFontMetrics(g2d.getFont());
        g2d.drawString("Game Over", 
                      (BOARD_WIDTH - metrics2.stringWidth("Game Over")) / 2, 
                      BOARD_HEIGHT / 2);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics metrics3 = getFontMetrics(g2d.getFont());
        g2d.drawString("Press SPACE to restart", 
                      (BOARD_WIDTH - metrics3.stringWidth("Press SPACE to restart")) / 2, 
                      BOARD_HEIGHT / 2 + 50);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            long currentTime = System.currentTimeMillis();
            
            updateBonusCharacters();
            
            if (currentTime - lastMoveTime >= DELAY) {
                move();
                checkFood();
                checkBonusCollisions();
                checkCollisions();
                lastMoveTime = currentTime;
            } else {
                double progress = (double)(currentTime - lastMoveTime) / DELAY;
                Point head = snake.get(0);
                
                switch (direction) {
                    case 'U':
                        snakeY = head.y - (UNIT_SIZE * progress);
                        break;
                    case 'D':
                        snakeY = head.y + (UNIT_SIZE * progress);
                        break;
                    case 'L':
                        snakeX = head.x - (UNIT_SIZE * progress);
                        break;
                    case 'R':
                        snakeX = head.x + (UNIT_SIZE * progress);
                        break;
                }
            }
        }
        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                if (direction != 'R') {
                    direction = 'L';
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') {
                    direction = 'R';
                }
                break;
            case KeyEvent.VK_UP:
                if (direction != 'D') {
                    direction = 'U';
                }
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') {
                    direction = 'D';
                }
                break;
            case KeyEvent.VK_SPACE:
                if (!running) {
                    score = 0;
                    foodEaten = 0;
                    bonusCharacters.clear();
                    startGame();
                }
                break;
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
}
