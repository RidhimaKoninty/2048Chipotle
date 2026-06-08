package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Keys implements KeyListener {

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (Game.BOARD.isGameOver()) return;

        int keyCode = e.getKeyCode();
        switch (keyCode) {
            case KeyEvent.VK_UP:    Game.BOARD.moveUp();    break;
            case KeyEvent.VK_DOWN:  Game.BOARD.moveDown();  break;
            case KeyEvent.VK_LEFT:  Game.BOARD.moveLeft();  break;
            case KeyEvent.VK_RIGHT: Game.BOARD.moveRight(); break;
            case KeyEvent.VK_ESCAPE: Game.WINDOW.dispose(); return;
            default: return;
        }

        Game.BOARD.checkGameOver();
        Game.WINDOW.repaint();
    }

    public void bind()   { Game.WINDOW.addKeyListener(this); }
    public void unbind() { Game.WINDOW.removeKeyListener(this); }
}
