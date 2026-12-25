package de.taschenhandy;

/** Zustand: liegt das Handy in der Hand und welche App ist markiert. */
public final class Handy {
    public static boolean held;
    public static int selected;

    private Handy() {}

    public static void scroll(int step) {
        selected = Math.floorMod(selected + step, Ui.APPS.length);
    }
}
