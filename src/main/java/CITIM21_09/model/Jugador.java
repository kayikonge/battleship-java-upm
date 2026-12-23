package CITIM21_09.model;

import CITIM21_09.util.ConsoleInput;
import es.upm.etsisi.fis.model.IJugador;
import es.upm.etsisi.fis.model.IMovimiento;
import es.upm.etsisi.fis.model.IPuntuacion;
import es.upm.etsisi.fis.model.TBarcoAccionComplementaria;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Base domain model for an authenticated Battleship player. */
public abstract class Jugador implements IJugador {
    private final String id;
    private final String nombre;
    private final List<IMovimiento> movimientos;
    private List<IPuntuacion> puntuaciones;

    protected Jugador(String nombre, String credentialId) {
        if (nombre == null || nombre.isBlank() || credentialId == null || credentialId.isBlank()) {
            throw new IllegalArgumentException("Player name and LDAP credential id are required");
        }
        this.id = credentialId.trim();
        this.nombre = nombre.trim();
        this.movimientos = new ArrayList<>();
        this.puntuaciones = new ArrayList<>();
    }

    public abstract void abstractverPuntos(List<Jugador> jugadores);

    public abstract boolean isAdmin();

    public IPuntuacion getNewPuntuacion(long gameId) {
        return new Puntuacion(gameId, 0);
    }

    public IMovimiento getNewMovimientos(long gameId) {
        // Initial state for the course Battleship API; the game library updates it during play.
        return new Movimientos(gameId, 0, 0, 0);
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean aceptarAccionComplementaria(TBarcoAccionComplementaria action, int available) {
        if (available <= 0) {
            return false;
        }
        Scanner scanner = ConsoleInput.scanner();
        System.out.println("Se puede activar la habilidad especial del barco " + action
                + ". ¿Quieres utilizarla ahora? (si/no): ");
        while (scanner.hasNextLine()) {
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("si") || answer.equalsIgnoreCase("sí")
                    || answer.equalsIgnoreCase("s") || answer.equalsIgnoreCase("yes")
                    || answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("no") || answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Respuesta no válida. Escribe si o no:");
        }
        return false;
    }

    @Override
    public int[] realizaTurno(char[][] tablero) {
        Scanner scanner = ConsoleInput.scanner();
        System.out.println("Fila (x):");
        int row = readCoordinate(scanner, "fila");
        System.out.println("Columna (y):");
        int column = readCoordinate(scanner, "columna");
        return new int[]{row, column};
    }

    private int readCoordinate(Scanner scanner, String label) {
        while (scanner.hasNextLine()) {
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0 && value <= 9) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Print the same validation message for non-numeric and out-of-range values.
            }
            System.out.println("La " + label + " debe ser un número entre 0 y 9. Inténtalo de nuevo:");
        }
        throw new IllegalStateException("No hay más entrada disponible para seleccionar coordenadas.");
    }

    @Override
    public void addMovimiento(IMovimiento movimiento) {
        if (movimiento != null) {
            movimientos.add(movimiento.cloneMovimiento());
        }
    }

    @Override
    public void addPuntuacion(IPuntuacion puntuacion) {
        if (puntuacion != null) {
            // Keep the same instance: the Battleship library updates this score during the match.
            puntuaciones.add(puntuacion);
        }
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public List<IMovimiento> getMovimientos() {
        return movimientos;
    }

    @Override
    public List<IPuntuacion> getPuntuaciones() {
        return puntuaciones;
    }

    public void setPuntuacionesList(List<IPuntuacion> loadedPuntuaciones) {
        this.puntuaciones = loadedPuntuaciones == null
                ? new ArrayList<>()
                : loadedPuntuaciones.stream().filter(Objects::nonNull)
                    .map(IPuntuacion::clonePuntuacion).collect(Collectors.toCollection(ArrayList::new));
    }

    protected List<IPuntuacion> getTop10Puntuacion(List<IPuntuacion> scores) {
        if (scores == null) {
            return List.of();
        }
        return scores.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingLong(IPuntuacion::getPuntos).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }
}
