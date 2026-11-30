package Modelo;

public class Pocion extends Objeto {
    public Pocion() {
        super("Pocion");
    }

    @Override
    public boolean activar(Jugador jugador, Partida partida, ClasePokemon objetivo) {
        ClasePokemon activo = jugador.getActivo();
        if (activo == null) return false;
        activo.curar(20);
        partida.agregarMensaje(activo.getNombre() + " recupera 20 PS (" + activo.getPsActual() + "/" + activo.getPsMax() + ")");
        return true;
    }
}