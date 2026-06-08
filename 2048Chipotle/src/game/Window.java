package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class Window extends JFrame {

    private static final long serialVersionUID = -8804446439773037674L;

    // board = 4*(75+10)+10 = 350  +  2*18 margin = 386  → round to 390
    private final int width  = 390;
    // BOARD_TOP(80) + board(350) + bottom padding(20) + button bar(50)
    private final int height = 510;

    public Window(String title) {
        super(title);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(width, height);
        setLocationRelativeTo(null);
        setResizable(false);
        setFocusable(true);

        getContentPane().add(new Grid(), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        JButton newGame = createButton("NEW GAME");
        newGame.addActionListener(e -> {
            Game.BOARD.reset();
            Game.CONTROLS.bind();
            repaint();
        });
        panel.add(newGame);
        panel.setPreferredSize(new Dimension(width, 50));
        getContentPane().add(panel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private static JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.BLACK);
        b.setBackground(Color.WHITE);
        b.setBorder(new CompoundBorder(new LineBorder(Color.BLACK), new EmptyBorder(5, 15, 5, 15)));
        return b;
    }

    @Override public int getWidth()  { return width; }
    @Override public int getHeight() { return height; }
}
