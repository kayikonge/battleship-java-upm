package CITIM21_09.model;

import CITIM21_09.util.ConsoleInput;
import CITIM21_09.view.MenuVista;
import CITIM21_09.view.vistaComandos.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Console menu with validated, line-based input. */
public class Menu {
    private final List<Command> options = new ArrayList<>();
    private List<Command> originalOptions;
    private final MenuVista vista;
    private final Scanner scanner;
    private boolean exit;

    public Menu() {
        this(ConsoleInput.scanner(), new MenuVista());
    }

    /** Visible for tests and alternative console front ends. */
    public Menu(Scanner scanner, MenuVista vista) {
        if (scanner == null || vista == null) {
            throw new IllegalArgumentException("Scanner and view are required");
        }
        this.scanner = scanner;
        this.vista = vista;
    }

    public void run() {
        vista.printMenu();
        while (!exit) {
            vista.printOpcion(options);
            System.out.print("Seleccione una opción (1-" + options.size() + "): ");

            if (!scanner.hasNextLine()) {
                exit = true;
                break;
            }

            String input = scanner.nextLine().trim();
            final int option;
            try {
                option = Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Entrada inválida. Introduce un número del menú.");
                continue;
            }

            // Menu entries are 1-based. In particular, 0 must never reach List.get().
            if (option < 1 || option > options.size()) {
                System.out.println("Número fuera de rango. Selecciona una opción entre 1 y " + options.size() + ".");
                continue;
            }

            options.get(option - 1).execute();
        }
        System.out.println("Saliendo...");
    }

    public void addOptions(Command command) {
        if (command != null) {
            options.add(command);
        }
    }

    public void restoreOptions() {
        if (originalOptions != null) {
            options.clear();
            options.addAll(originalOptions);
            originalOptions = null;
        }
    }

    public void removeOptions() {
        originalOptions = new ArrayList<>(options);
        options.clear();
    }

    public void exitRequest() {
        exit = true;
    }
}
