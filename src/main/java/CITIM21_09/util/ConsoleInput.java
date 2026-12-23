package CITIM21_09.util;

import java.util.Scanner;

/**
 * Provides one shared console scanner for the menu, session and Battleship callbacks.
 * Do not close this scanner: it wraps System.in for the lifetime of the application.
 */
public final class ConsoleInput {
    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }

    public static Scanner scanner() {
        return SCANNER;
    }
}
