package CITIM21_09;

import CITIM21_09.model.Menu;
import CITIM21_09.view.MenuVista;
import CITIM21_09.view.vistaComandos.Command;
import org.junit.jupiter.api.Test;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {
    @Test
    void rejectsZeroAndNonNumericInputWithoutExecutingWrongOption() {
        Scanner scanner = new Scanner("0\nabc\n1\n");
        Menu menu = new Menu(scanner, new MenuVista());
        AtomicInteger executions = new AtomicInteger();
        menu.addOptions(new Command() {
            @Override
            public String getName() {
                return "test";
            }

            @Override
            public void execute() {
                executions.incrementAndGet();
            }
        });

        menu.run();

        assertEquals(1, executions.get());
    }

    @Test
    void endOfInputStopsMenuCleanly() {
        Menu menu = new Menu(new Scanner(""), new MenuVista());
        menu.run();
        assertTrue(true); // Reaching this line verifies EOF is handled without an exception.
    }
}
