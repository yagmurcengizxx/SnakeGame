import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class Snake extends JPanel implements ActionListener, KeyListener {
    private class Tile {
        int x;
        int y;

        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
    int boardWidth;
    int boardHeight;
    int tileSize = 25;

    //snake
    Tile snakeHead;
    ArrayList<Tile> snakeBody;

    //food
    Tile food;
    Random random;

    //game logic
    int velocityX;
    int velocityY;

    Timer gameLoop;

    boolean gameOver = false;

    // Görseller
    Image appleImg;
    Image snakeUpImg;
    Image snakeDownImg;
    Image snakeLeftImg;
    Image snakeRightImg;

    Snake(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
        setBackground(Color.black);
        addKeyListener(this);
        setFocusable(true);

        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<Tile>();

        food = new Tile(10, 10);
        random = new Random();
        placeFood();

        velocityX = 1;
        velocityY = 0;

        // Görselleri burada yüklüyoruz (Dosya adlarının birebir aynı olduğundan emin ol)
        appleImg = new ImageIcon("src/apple.png").getImage();
        snakeUpImg = new ImageIcon("src/snakeUp.png").getImage();
        snakeDownImg = new ImageIcon("src/snakeDown.png").getImage();
        snakeLeftImg = new ImageIcon("src/snakeLeft.png").getImage();
        snakeRightImg = new ImageIcon("src/snakeRight.png").getImage();

        gameLoop = new Timer(100, this);
        gameLoop.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // Grid Lines
        for(int i = 0; i < boardWidth/tileSize; i++) {
            g.drawLine(i*tileSize, 0, i*tileSize, boardHeight);
            g.drawLine(0, i*tileSize, boardWidth, i*tileSize);
        }

        // Food (Elma Görseli)
        g.drawImage(appleImg, food.x * tileSize, food.y * tileSize, tileSize, tileSize, null);

        // Yılanın yönüne göre kafa görselini belirleme
        Image currentHeadImg = snakeRightImg; // Oyun sağa doğru başladığı için varsayılan sağ
        if (velocityX == -1) {
            currentHeadImg = snakeLeftImg;
        } else if (velocityX == 1) {
            currentHeadImg = snakeRightImg;
        } else if (velocityY == -1) {
            currentHeadImg = snakeUpImg;
        } else if (velocityY == 1) {
            currentHeadImg = snakeDownImg;
        }

        // Snake Head (Yönlü Kafa Görseli Çizimi)
        g.drawImage(currentHeadImg, snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize, null);

        // Snake Body (Gövde Rengi)
        g.setColor(new Color(45, 120, 45)); // Kafaya uygun koyu yeşil bir ton
        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakePart = snakeBody.get(i);
            g.fill3DRect(snakePart.x*tileSize, snakePart.y*tileSize, tileSize, tileSize, true);
        }

        // Score
        g.setFont(new Font("Arial", Font.BOLD, 16));
        if (gameOver) {
            g.setColor(Color.red);
            g.drawString("Game Over: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
        } else {
            g.setColor(Color.white);
            g.drawString("Score: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
        }
    }

    public void placeFood(){
        food.x = random.nextInt(boardWidth/tileSize);
        food.y = random.nextInt(boardHeight/tileSize);
    }

    public void resetGame() {
        snakeHead = new Tile(5, 5);
        snakeBody.clear();
        placeFood();
        velocityX = 1;
        velocityY = 0;
        gameOver = false;
        gameLoop.start();
        repaint();
    }

    public void move() {
        //eat food
        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            placeFood();
        }

        //move snake body
        for (int i = snakeBody.size()-1; i >= 0; i--) {
            Tile snakePart = snakeBody.get(i);
            if (i == 0) { //right before the head
                snakePart.x = snakeHead.x;
                snakePart.y = snakeHead.y;
            }
            else {
                Tile prevSnakePart = snakeBody.get(i-1);
                snakePart.x = prevSnakePart.x;
                snakePart.y = prevSnakePart.y;
            }
        }

        //move snake head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        //game over logic (Kendi vücuduna çarpma)
        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakePart = snakeBody.get(i);
            if (collision(snakeHead, snakePart)) {
                gameOver = true;
            }
        }

        // Duvara çarpma kontrolü (Matematiği düzeltildi)
        if (snakeHead.x < 0 || snakeHead.x >= boardWidth / tileSize ||
                snakeHead.y < 0 || snakeHead.y >= boardHeight / tileSize) {
            gameOver = true;
        }
    }

    public boolean collision(Tile tile1, Tile tile2) {
        return tile1.x == tile2.x && tile1.y == tile2.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            move();
            repaint();
        }

        if (gameOver) {
            gameLoop.stop();

            int cevap = JOptionPane.showConfirmDialog(this,
                    "Game Over! Score: " + snakeBody.size() + "\nDo you want to play again?",
                    "Game Over",
                    JOptionPane.YES_NO_OPTION);
            if (cevap == JOptionPane.YES_OPTION) {
                resetGame();
            } else {
                System.exit(0);
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // Yön Kontrolleri
        if (e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0;
            velocityY = -1;
        }
        else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0;
            velocityY = 1;
        }
        else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1;
            velocityY = 0;
        }
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1;
            velocityY = 0;
        }

        // Enter tuşu ile reset (Dialog penceresi çıksa da arka planda kalması için)
        if (gameOver && e.getKeyCode() == KeyEvent.VK_ENTER) {
            resetGame();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}