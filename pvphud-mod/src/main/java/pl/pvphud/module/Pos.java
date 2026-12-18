package pl.pvphud.module;

/**
 * Domyślna pozycja modułu: kotwica (0 = lewo/góra, 1 = środek, 2 = prawo/dół) i odległość od niej w pikselach.
 * Dzięki kotwicom moduły trzymają się swojej krawędzi przy każdej rozdzielczości.
 */
public record Pos(int anchorX, int offsetX, int anchorY, int offsetY) {
    public static Pos topLeft(int x, int y) {
        return new Pos(0, x, 0, y);
    }

    public static Pos topRight(int x, int y) {
        return new Pos(2, x, 0, y);
    }

    public static Pos bottomLeft(int x, int y) {
        return new Pos(0, x, 2, y);
    }

    public static Pos bottomRight(int x, int y) {
        return new Pos(2, x, 2, y);
    }

    public static Pos top(int x, int y) {
        return new Pos(1, x, 0, y);
    }

    public static Pos bottom(int x, int y) {
        return new Pos(1, x, 2, y);
    }
}
