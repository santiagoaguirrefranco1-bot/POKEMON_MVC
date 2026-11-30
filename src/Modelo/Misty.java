package Modelo;

import java.util.ArrayList;
import java.util.List;
//se reescribe todo misty porque ya no puede pedir una eleccion 
//la carta ahora dice qué objetivos admite y el controlador se encarga de preguntar
public class Misty extends Soporte {
    public Misty() {
        super("Misty");
    }

    @Override
    public boolean requiereObjetivo() { return true; }

    @Override
    public List<ClasePokemon> objetivosPosibles(Jugador jugador) {
        List<ClasePokemon> aguas = new ArrayList<>();
        for (ClasePokemon p : jugador.getPokemonEnJuego()) {
            if (p.getTipo() == ClaseTipo.AGUA) aguas.add(p);
        }
        return aguas;
    }

    @Override
    public boolean activar(Jugador jugador, Partida partida, ClasePokemon objetivo) {
        if (objetivo == null) return false;
        for (int k = 0; k < 3; k++) objetivo.adjuntarEnergia(ClaseTipo.AGUA);
        partida.agregarMensaje("Misty adjunta 3 energias de Agua a " + objetivo.getNombre());
        return true;
    }
}