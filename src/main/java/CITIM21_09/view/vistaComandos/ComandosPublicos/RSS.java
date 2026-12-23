package CITIM21_09.view.vistaComandos.ComandosPublicos;

import CITIM21_09.view.vistaComandos.Command;

public class RSS implements Command {

    private final String name;


    public RSS() {
        name = "RSS (no disponible)";
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void execute() {
        System.out.println("La integración RSS no está implementada en esta versión del proyecto.");
    }

}
