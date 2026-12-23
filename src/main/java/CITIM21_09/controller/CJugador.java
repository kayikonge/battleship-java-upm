package CITIM21_09.controller;

import CITIM21_09.Persistencia.IJugadorPersistencia;
import CITIM21_09.Persistencia.JugadorPersistencia;
import CITIM21_09.model.Admin;
import CITIM21_09.model.Jugador;
import CITIM21_09.model.JugadorHumano;
import es.upm.etsisi.fis.model.IPuntuacion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CJugador implements ICJugador {
    private static final List<String> LISTA_NEGRA = cargarListaNegra();

    private final List<Jugador> jugadores;
    private final IJugadorPersistencia persistencia;
    private final Set<String> adminCredentialIds;

    public CJugador() {
        this(new JugadorPersistencia(), configuredAdminIds());
    }

    public CJugador(IJugadorPersistencia persistencia, Set<String> adminCredentialIds) {
        if (persistencia == null) {
            throw new IllegalArgumentException("Persistence implementation is required");
        }
        this.persistencia = persistencia;
        this.adminCredentialIds = new HashSet<>();
        if (adminCredentialIds != null) {
            adminCredentialIds.stream().filter(id -> id != null && !id.isBlank())
                    .map(String::trim).forEach(this.adminCredentialIds::add);
        }
        this.jugadores = new ArrayList<>();
        boolean roleWasNormalized = false;
        for (Jugador loaded : persistencia.cargarTodosLosJugadores()) {
            if (loaded == null) {
                continue;
            }
            // Admin status is tied to an explicitly configured LDAP credential, not only
            // to a writable text-file flag.
            if (loaded.isAdmin() && !this.adminCredentialIds.contains(loaded.getId())) {
                JugadorHumano demoted = new JugadorHumano(loaded.getNombre(), loaded.getId());
                demoted.setPuntuacionesList(loaded.getPuntuaciones());
                this.jugadores.add(demoted);
                roleWasNormalized = true;
            } else {
                this.jugadores.add(loaded);
            }
        }
        if (roleWasNormalized) {
            persistencia.guardarTodosLosJugadores(this.jugadores);
        }
    }

    private static Set<String> configuredAdminIds() {
        String configured = System.getProperty("battleship.adminIds");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("BATTLESHIP_ADMIN_IDS");
        }
        if (configured == null || configured.isBlank()) {
            return Set.of();
        }
        return new HashSet<>(Arrays.asList(configured.split(",")));
    }

    private static List<String> cargarListaNegra() {
        List<String> lista = new ArrayList<>();
        try (InputStream stream = CJugador.class.getResourceAsStream("/Users/list_raw.txt")) {
            if (stream == null) {
                System.err.println("Username blacklist resource /Users/list_raw.txt was not found.");
                return lista;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String value = line.trim().toLowerCase(Locale.ROOT);
                    if (!value.isEmpty() && !value.startsWith("#")) {
                        lista.add(value);
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Could not load username blacklist: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public Jugador getJugador(String ldapId) {
        if (ldapId == null) {
            return null;
        }
        return jugadores.stream().filter(player -> ldapId.equals(player.getId())).findFirst().orElse(null);
    }

    public Jugador getJugadorPorNombreJuego(String username) {
        if (username == null) {
            return null;
        }
        return jugadores.stream().filter(player -> username.equalsIgnoreCase(player.getNombre()))
                .findFirst().orElse(null);
    }

    @Override
    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public boolean esCredencialAdministradora(String credentialId) {
        return credentialId != null && adminCredentialIds.contains(credentialId.trim());
    }

    @Override
    public boolean nombreUsable(String username) {
        if (username == null) {
            return false;
        }
        String candidate = username.trim();
        if (!candidate.matches("[A-Za-z0-9]{3,10}")) {
            return false;
        }
        String normalized = candidate.toLowerCase(Locale.ROOT);
        if (LISTA_NEGRA.contains(normalized)) {
            return false;
        }
        return getJugadorPorNombreJuego(candidate) == null;
    }

    @Override
    public void crearJugador(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        if (jugador.isAdmin() && !esCredencialAdministradora(jugador.getId())) {
            throw new SecurityException("Administrator creation requires an allow-listed LDAP credential");
        }
        if (!nombreUsable(jugador.getNombre())) {
            throw new IllegalArgumentException("The selected game username is unavailable");
        }
        if (getJugador(jugador.getId()) != null) {
            throw new IllegalArgumentException("This LDAP identity is already registered");
        }
        jugadores.add(jugador);
        persistencia.guardarTodosLosJugadores(jugadores);
        System.out.println("Jugador '" + jugador.getNombre() + "' registrado.");
    }

    @Override
    public void eliminar(Jugador jugador) {
        if (jugador == null || jugador.isAdmin()) {
            System.out.println("Acción no permitida.");
            return;
        }
        boolean removed = jugadores.remove(jugador);
        if (removed) {
            persistencia.guardarTodosLosJugadores(jugadores);
            persistencia.eliminarArchivoPuntuaciones(jugador.getNombre());
            System.out.println("Jugador '" + jugador.getNombre() + "' eliminado.");
        }
    }

    @Override
    public void actualizarPuntuacionesJugador(Jugador jugador) {
        if (jugador == null) {
            return;
        }
        List<IPuntuacion> scores = jugador.getPuntuaciones();
        persistencia.guardarPuntuacionesDeUnJugador(jugador.getNombre(), scores);
    }
}
