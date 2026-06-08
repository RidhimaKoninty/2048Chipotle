package game;

public class Game {

    public static final Keys   CONTROLS = new Keys();
    public static final Board  BOARD    = new Board(4);
    public static final Window WINDOW   = new Window("2048");

    static {
        BOARD.start();
    }
}
