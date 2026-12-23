package CITIM21_09;

import CITIM21_09.Persistencia.JugadorPersistencia;
import CITIM21_09.controller.CJugador;
import CITIM21_09.model.Admin;
import CITIM21_09.model.Jugador;
import CITIM21_09.model.JugadorHumano;
import CITIM21_09.model.Puntuacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CJugadorTest {
    @TempDir
    Path tempDirectory;

    @Test
    void validatesUsernamesAndRejectsDuplicates() {
        CJugador controller = newController();
        assertTrue(controller.nombreUsable("player7"));
        assertFalse(controller.nombreUsable("ab"));
        assertFalse(controller.nombreUsable("name_with_symbols"));
        assertFalse(controller.nombreUsable("admin"));

        controller.crearJugador(new JugadorHumano("player7", "ldap-user-7"));
        assertFalse(controller.nombreUsable("PLAYER7"));
        assertNotNull(controller.getJugador("ldap-user-7"));
    }

    @Test
    void persistsPlayerAndScoresAndCanLoadThemAgain() {
        CJugador controller = newController();
        Jugador player = new JugadorHumano("pilot01", "ldap-token-1");
        player.addPuntuacion(new Puntuacion(1L, 240L));
        player.addPuntuacion(new Puntuacion(2L, 510L));
        controller.crearJugador(player);
        controller.actualizarPuntuacionesJugador(player);

        CJugador reloaded = newController();
        Jugador loadedPlayer = reloaded.getJugador("ldap-token-1");

        assertNotNull(loadedPlayer);
        assertEquals("pilot01", loadedPlayer.getNombre());
        assertEquals(2, loadedPlayer.getPuntuaciones().size());
        assertEquals(510L, loadedPlayer.getPuntuaciones().get(1).getPuntos());
    }

    @Test
    void onlyAllowListedCredentialCanCreateAnAdministrator() {
        CJugador controller = newController();
        Admin admin = new Admin("staff01", "trusted-admin-token");
        controller.crearJugador(admin);

        CJugador reloaded = newController();
        assertTrue(reloaded.getJugador("trusted-admin-token").isAdmin());
        assertThrows(SecurityException.class,
                () -> new CJugador(new JugadorPersistencia(tempDirectory.resolve("other")), Set.of())
                        .crearJugador(new Admin("staff02", "untrusted-token")));
    }

    @Test
    void deletingPlayerAlsoDeletesItsScoreFile() throws Exception {
        CJugador controller = newController();
        Jugador player = new JugadorHumano("pilot02", "ldap-token-2");
        player.addPuntuacion(new Puntuacion(1L, 100L));
        controller.crearJugador(player);
        controller.actualizarPuntuacionesJugador(player);

        Path scoreFile = tempDirectory.resolve("scores/pilot02.txt");
        assertTrue(Files.exists(scoreFile));
        controller.eliminar(player);
        assertFalse(Files.exists(scoreFile));
        assertNull(controller.getJugador("ldap-token-2"));
    }

    private CJugador newController() {
        return new CJugador(new JugadorPersistencia(tempDirectory), Set.of("trusted-admin-token"));
    }
}
