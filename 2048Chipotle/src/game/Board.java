package game;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private List<List<tile>> tiles;
    private int size;
    private int score;
    private boolean isGameOver;
    private int emptyTiles;
    private boolean newTileNeeded;
    private String wonOrLost;

    public Board(int size) {
        this.size = size;
        this.emptyTiles = size * size;
        this.tiles = new ArrayList<>();
        // BUG FIX: initializeBoard must happen at construction time so the
        // board is ready before the window/grid tries to paint it.
        initializeBoard();
    }

    private void initializeBoard() {
        tiles.clear();
        for (int r = 0; r < this.size; r++) {
            tiles.add(new ArrayList<>());
            for (int c = 0; c < this.size; c++) {
                tiles.get(r).add(new tile(0, r, c));
            }
        }
        this.emptyTiles = size * size;
        this.score = 0;
        this.isGameOver = false;
        this.wonOrLost = null;
    }

    // BUG FIX: start() is now public and called from Game after everything is wired up
    public void start() {
        Game.CONTROLS.bind();
        for (int i = 0; i < 2; i++) {
            newTileNeeded = true;
            newTileRandom();
        }
    }

    public void reset() {
        initializeBoard();
        start();
    }

    protected void show() {
        for (int i = 0; i < 2; ++i) System.out.println();
        System.out.println("SCORE: " + score);
        for (int i = 0; i < tiles.size(); i++) {
            for (int j = 0; j < tiles.get(i).size(); j++) {
                System.out.format("%-5d", getTile(i, j).getValue());
            }
            System.out.println();
        }
    }

    // get/set

    public int getSize() { return size; }
    public List<List<tile>> getTiles() { return tiles; }
    public void setTiles(List<List<tile>> tiles) { this.tiles = tiles; }
    public tile getTile(int row, int col) { return tiles.get(row).get(col); }
    public void setTile(int row, int col, tile t) { tiles.get(row).set(col, t); }
    public void removeTile(int row, int col) { tiles.get(row).remove(col); }
    public int getScore() { return score; }
    public void incrementScore(int value) { score += value; }
    public String getWonOrLost() { return wonOrLost; }
    public boolean isGameOver() { return isGameOver; }

    // Game logistics

    private void newTileRandom() {
        if (emptyTiles <= 0) return;

        int row, col;
        do {
            row = (int) (Math.random() * size);
            col = (int) (Math.random() * size);
        } while (getTile(row, col).getValue() != 0);

        int value = (((int) (Math.random() * 10) + 1) == 1) ? 4 : 2;
        setTile(row, col, new tile(value, row, col));
        emptyTiles--;
        newTileNeeded = false;
    }

    public boolean checkGameOver() {
        if (emptyTiles > 0) return false;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size - 1; c++) {
                if (tiles.get(r).get(c).getValue() == tiles.get(r).get(c + 1).getValue()) return false;
            }
        }
        for (int r = 0; r < size - 1; r++) {
            for (int c = 0; c < size; c++) {
                if (tiles.get(r).get(c).getValue() == tiles.get(r + 1).get(c).getValue()) return false;
            }
        }

        isGameOver = true;
        wonOrLost = "Lost";
        return true;
    }

    //move stuff

    private List<tile> removeEmptyInCol(int col) {
        List<tile> n = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            if (!getTile(r, col).isEmpty()) n.add(getTile(r, col));
        }
        return n;
    }

    private List<tile> removeEmptyInRow(int row) {
        List<tile> n = new ArrayList<>();
        for (int c = 0; c < size; c++) {
            if (!getTile(row, c).isEmpty()) n.add(getTile(row, c));
        }
        return n;
    }

    private List<tile> merge(List<tile> sequence) {
        for (int i = 0; i < sequence.size() - 1; i++) {
            tile current = sequence.get(i);
            tile next = sequence.get(i + 1);
            if (!current.isEmpty() && current.getValue() == next.getValue()) {
                int newValue = current.mergeVal();
                next.setValue(0);
                this.score += newValue;
                this.emptyTiles++;
                if (newValue == 2048) {
                    this.isGameOver = true;
                    this.wonOrLost = "Won";
                }
                i++;
            }
        }
        return sequence;
    }

    private List<tile> addEmptyFirst(List<tile> s) {
        for (int i = s.size(); i < size; i++) s.addFirst(new tile(0));
        return s;
    }

    private List<tile> addEmptyLast(List<tile> s) {
        for (int i = s.size(); i < size; i++) s.add(new tile(0));
        return s;
    }

    private void setRow(List<tile> m, int row) {
        for (int c = 0; c < size; c++) {
            if (m.get(c).moved(row, c)){ newTileNeeded = true;}
            setTile(row, c, m.get(c));
        }
    }

    private void setCol(List<tile> m, int col) {
        for (int r = 0; r < size; r++) {
            if (m.get(r).moved(r, col)){ newTileNeeded = true;}
            setTile(r, col, m.get(r));
        }
    }

    // after every move, spawn a new tile if anything actually moved
    private void spawnIfNeeded() {
        if (newTileNeeded) newTileRandom();
    }

    public void moveUp() {
        newTileNeeded = false;
        for (int c = 0; c < size; c++) {
            List<tile> m = removeEmptyInCol(c);
            merge(m);
            addEmptyLast(m);
            setCol(m, c);
        }
        spawnIfNeeded();
    }

    public void moveDown() {
        newTileNeeded = false;
        for (int c = 0; c < size; c++) {
            List<tile> m = removeEmptyInCol(c);
            mergeReversed(m);
            addEmptyFirst(m);
            setCol(m, c);
        }
        spawnIfNeeded();
    }


    public void moveLeft() {
        newTileNeeded = false;
        for (int r = 0; r < size; r++) {
            List<tile> m = removeEmptyInRow(r);
            merge(m);
            addEmptyLast(m);
            setRow(m, r);
        }
        spawnIfNeeded();
    }

    public void moveRight() {
        newTileNeeded = false;
        for (int r = 0; r < size; r++) {
            List<tile> m = removeEmptyInRow(r);
            mergeReversed(m);
            addEmptyFirst(m);
            setRow(m, r);
        }
        spawnIfNeeded();
    }

    private void mergeReversed(List<tile> sequence) {
        for (int i = sequence.size() - 1; i > 0; i--) {
            tile current = sequence.get(i);
            tile prev = sequence.get(i - 1);
            if (!current.isEmpty() && current.getValue() == prev.getValue()) {
                int newValue = current.mergeVal();
                prev.setValue(0);
                this.score += newValue;
                this.emptyTiles++;
                if (newValue == 2048) {
                    this.isGameOver = true;
                    this.wonOrLost = "Won";
                }
                i--;
            }
        }
    }


}
