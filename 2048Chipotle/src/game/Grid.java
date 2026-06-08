package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class Grid extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int TILE_RADIUS = 12;
    private static final int WIN_MARGIN  = 18;
    private static final int TILE_SIZE   = 75;
    private static final int TILE_MARGIN = 10;
    private static final int BOARD_TOP   = 80;  // y where the grid starts
    private static final String FONT     = "Tahoma";

    // value -> image  (2->1.png, 4->2.png, 8->3.png, …)
    private static final Map<Integer, Image> TILE_IMAGES = new HashMap<>();

    // value at position i in this list corresponds to image file (i+1).png
    private static final int[] VALUE_ORDER = {
        2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048
    };

    static {
        for (int i = 0; i < VALUE_ORDER.length; i++) {
            String path = "/images/" + (i + 1) + ".png";
            try {
                Image img = ImageIO.read(Grid.class.getResourceAsStream(path));
                if (img != null) {
                    TILE_IMAGES.put(VALUE_ORDER[i], img);
                } else {
                    System.err.println("Could not load: " + path);
                }
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Error loading " + path + ": " + e.getMessage());
            }
        }
    }

    // background colors
    private static final Color BG_WINDOW  = new Color(0xFAF8EF);
    private static final Color BG_GRID    = new Color(0xBBADA0);
    private static final Color BG_EMPTY   = new Color(0xCDC1B4);
    private static final Color BG_TILE    = new Color(0xEEE4DA);
    private static final Color COLOR_TEXT = new Color(0x776E65);

    public Grid() {
        super(true);
    }

    @Override
    public void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,       RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);

        drawBackground(g);
        drawTitle(g);
        drawScore(g);
        drawBoard(g);
        drawOverlay(g);

        g.dispose();
    }

    private static void drawBackground(Graphics2D g) {
        g.setColor(BG_WINDOW);
        g.fillRect(0, 0, Game.WINDOW.getWidth(), Game.WINDOW.getHeight());
    }

    private static void drawTitle(Graphics2D g) {
        g.setFont(new Font(FONT, Font.BOLD, 38));
        g.setColor(COLOR_TEXT);
        g.drawString("2048", WIN_MARGIN, 52);
    }

    private void drawScore(Graphics2D g) {
        int w = 85, h = 42;
        int x = Game.WINDOW.getWidth() - WIN_MARGIN - w;
        int y = 16;
        g.setColor(BG_GRID);
        g.fillRoundRect(x, y, w, h, TILE_RADIUS, TILE_RADIUS);
        g.setColor(Color.WHITE);
        g.setFont(new Font(FONT, Font.BOLD, 10));
        FontMetrics fm = g.getFontMetrics();
        String label = "SCORE";
        g.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + 15);
        g.setFont(new Font(FONT, Font.BOLD, 14));
        fm = g.getFontMetrics();
        String score = String.valueOf(Game.BOARD.getScore());
        g.drawString(score, x + (w - fm.stringWidth(score)) / 2, y + 33);
    }

    private static void drawBoard(Graphics2D g) {
        int boardW = 4 * (TILE_SIZE + TILE_MARGIN) + TILE_MARGIN;
        int boardH = boardW;

        g.translate(WIN_MARGIN, BOARD_TOP);
        g.setColor(BG_GRID);
        g.fillRoundRect(0, 0, boardW, boardH, TILE_RADIUS, TILE_RADIUS);

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                drawTile(g, Game.BOARD.getTile(row, col), col, row);
            }
        }

        g.translate(-WIN_MARGIN, -BOARD_TOP); // undo translate for overlay
    }

    private static void drawTile(Graphics2D g, tile t, int col, int row) {
        int x = col * (TILE_SIZE + TILE_MARGIN) + TILE_MARGIN;
        int y = row * (TILE_SIZE + TILE_MARGIN) + TILE_MARGIN;
        int value = t.getValue();

        if (value == 0) {
            g.setColor(BG_EMPTY);
            g.fillRoundRect(x, y, TILE_SIZE, TILE_SIZE, TILE_RADIUS, TILE_RADIUS);
            return;
        }

        Image img = TILE_IMAGES.get(value);
        if (img != null) {
            // draw a neutral backing so rounded corners clip cleanly
            g.setColor(BG_TILE);
            g.fillRoundRect(x, y, TILE_SIZE, TILE_SIZE, TILE_RADIUS, TILE_RADIUS);
            // draw image with a small inset (2px) so corners aren't clipped
            int inset = 2;
            g.drawImage(img, x + inset, y + inset, TILE_SIZE - inset * 2, TILE_SIZE - inset * 2, null);
        } else {
            // fallback: draw value as text (for any tile beyond 2048)
            g.setColor(BG_TILE);
            g.fillRoundRect(x, y, TILE_SIZE, TILE_SIZE, TILE_RADIUS, TILE_RADIUS);
            g.setColor(COLOR_TEXT);
            int fontSize = value < 1000 ? 22 : 16;
            Font font = new Font(FONT, Font.BOLD, fontSize);
            g.setFont(font);
            String s = String.valueOf(value);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(s, x + (TILE_SIZE - fm.stringWidth(s)) / 2,
                            y + (TILE_SIZE + fm.getAscent() - fm.getDescent()) / 2);
        }
    }

    private static void drawOverlay(Graphics2D g) {
        String state = Game.BOARD.getWonOrLost();
        if (state == null || state.isEmpty()) return;

        // semi-transparent overlay over the whole panel
        g.setColor(new Color(255, 255, 255, 120));
        g.fillRect(0, 0, Game.WINDOW.getWidth(), Game.WINDOW.getHeight());

        g.setColor(COLOR_TEXT);
        g.setFont(new Font(FONT, Font.BOLD, 36));
        String msg = "You " + state + "!";
        FontMetrics fm = g.getFontMetrics();
        int mx = (Game.WINDOW.getWidth()  - fm.stringWidth(msg)) / 2;
        int my = (Game.WINDOW.getHeight() - BOARD_TOP) / 2 + BOARD_TOP;
        g.drawString(msg, mx, my);

        Game.CONTROLS.unbind();
    }
}
