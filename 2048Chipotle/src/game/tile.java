package game;

public class tile {
    private int row;
    private int col;
    private int value;

    public tile(int val) {
        this.value = val;
    }

    // BUG FIX: original constructor ignored `val` and never assigned this.value
    public tile(int val, int r, int c) {
        this.value = val;
        this.row = r;
        this.col = c;
    }

    public tile(int r, int c) {
        this.row = r;
        this.col = c;
        int random = (int) ((Math.random() * 2) + 1);
        this.value = (random == 1) ? 2 : 4;
    }

    public int getValue() { return value; }
    public void setValue(int newVal) { value = newVal; }
    public int getRow() { return row; }
    public int getCol() { return col; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int mergeVal() {
        this.value += this.value;
        return this.value;
    }

    public boolean isEmpty() { return (value == 0); }

    public boolean moved(int r, int c) {
        return !isEmpty() && (this.row != r || this.col != c);
    }
}
