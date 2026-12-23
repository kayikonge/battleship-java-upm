package CITIM21_09.controller;

import CITIM21_09.model.Admin;
import CITIM21_09.model.Jugador;
import CITIM21_09.model.JugadorHumano;
import CITIM21_09.model.Menu;
import CITIM21_09.util.ConsoleInput;
import CITIM21_09.view.vistaComandos.ComandosLogin.DarBaja;
import CITIM21_09.view.vistaComandos.ComandosLogin.Jugar;
import CITIM21_09.view.vistaComandos.ComandosLogin.Logout;
import CITIM21_09.view.vistaComandos.ComandosLogin.VerPuntuacion;
import CITIM21_09.view.vistaComandos.ComandosPublicos.ExitVista;
import CITIM21_09.view.vistaComandos.ComandosPublicos.LDAP;
import CITIM21_09.view.vistaComandos.ComandosPublicos.RSS;
import es.upm.etsisi.fis.controller.ControladorPartida;
import es.upm.etsisi.fis.model.IMovimiento;
import es.upm.etsisi.fis.model.IPuntuacion;

import java.util.Random;
import java.util.Scanner;

public class SesionControlador {
    private static SesionControlador instance;
    private final Menu menu;
    private final ICJugador cJugador;
    private Jugador jugadoract;
    private final Scanner scanner;

    private SesionControlador() {
        cJugador = new CJugador();
        scanner = ConsoleInput.scanner();
        jugadoract = null;
        menu = new Menu();
    }

    public static synchronized SesionControlador getInstance() {
        if (instance == null) {
            instance = new SesionControlador();
        }
        return instance;
    }

    public void start() {
        menu.addOptions(new LDAP());
        menu.addOptions(new RSS());
        menu.addOptions(new ExitVista());
        menu.run();
    }

    public Jugador getJugadoract() {
        return jugadoract;
    }

    public void login(String credentialId) {
        if (credentialId == null || credentialId.isBlank()) {
            System.out.println("Inicio de sesión cancelado.");
            return;
        }

        Jugador player = cJugador.getJugador(credentialId);
        if (player == null) {
            String username = askForAvailableUsername();
            if (username == null) {
                return;
            }
            if (cJugador instanceof CJugador && ((CJugador) cJugador).esCredencialAdministradora(credentialId)) {
                player = new Admin(username, credentialId);
            } else {
                player = new JugadorHumano(username, credentialId);
            }
            cJugador.crearJugador(player);
        }

        jugadoract = player;
        logged();
    }

    private String askForAvailableUsername() {
        while (true) {
            System.out.print("Nombre de usuario (3-10 caracteres alfanuméricos): ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String username = scanner.nextLine().trim();
            if (cJugador.nombreUsable(username)) {
                return username;
            }
            System.out.println("Nombre no disponible. Comprueba longitud, caracteres, lista negra y duplicados.");
        }
    }

    private void logged() {
        System.out.println("Bienvenido " + jugadoract.getNombre());
        menu.removeOptions();
        menu.addOptions(new Jugar());
        menu.addOptions(new VerPuntuacion());
        if (!jugadoract.isAdmin()) {
            menu.addOptions(new DarBaja());
        }
        menu.addOptions(new Logout());
        menu.addOptions(new ExitVista());
    }

    public void logout() {
        jugadoract = null;
        menu.restoreOptions();
        System.out.println("Sesión cerrada.");
    }

    public void exit() {
        menu.exitRequest();
    }

    public void jugar() {
        if (jugadoract == null) {
            System.out.println("Debes iniciar sesión para jugar.");
            return;
        }
        long gameId = new Random().nextLong();
        IPuntuacion score = jugadoract.getNewPuntuacion(gameId);
        IMovimiento movement = jugadoract.getNewMovimientos(gameId);

        System.out.println("Iniciando partida para " + jugadoract.getNombre() + "...");
        try {
            // The same Scanner is shared with the menu and the IJugador callbacks.
            ControladorPartida.getInstance(scanner).crearPartida(jugadoract, score, movement);
            System.out.println("Partida finalizada para " + jugadoract.getNombre() + ".");
            cJugador.actualizarPuntuacionesJugador(jugadoract);
        } catch (RuntimeException ex) {
            System.err.println("La partida no pudo completarse: " + ex.getMessage());
        }
    }

    public void darBaja() {
        if (jugadoract == null || jugadoract.isAdmin()) {
            System.out.println("No hay una cuenta de jugador que pueda darse de baja.");
            return;
        }
        System.out.print("¿Confirmas que quieres eliminar tu cuenta y sus puntuaciones? (si/no): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String confirmation = scanner.nextLine().trim();
        if (confirmation.equalsIgnoreCase("si") || confirmation.equalsIgnoreCase("sí")
                || confirmation.equalsIgnoreCase("s") || confirmation.equalsIgnoreCase("yes")
                || confirmation.equalsIgnoreCase("y")) {
            cJugador.eliminar(jugadoract);
            logout();
        } else {
            System.out.println("Operación cancelada. La sesión sigue activa.");
        }
    }

    public void verPuntuacion() {
        if (jugadoract != null) {
            jugadoract.abstractverPuntos(cJugador.getJugadores());
        }
    }
}
