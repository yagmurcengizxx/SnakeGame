import javax.swing.*;

public class Main {
    public static void main(String[] args){
        int boardWith = 600;
        int boardHeight = boardWith;

        JFrame frame = new JFrame("Snake");
        frame.setSize(boardWith, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setVisible(true);

        Snake snake = new Snake(boardWith, boardHeight);
        frame.add(snake);
        frame.pack();
        snake.requestFocus();
    }
}