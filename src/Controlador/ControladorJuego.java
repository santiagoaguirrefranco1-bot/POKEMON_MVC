package Controlador;

import Modelo.ClaseCarta;
import Modelo.ClasePokemon;
import Modelo.FabricaCartas;
import Modelo.Jugador;
import Modelo.Mazo;
import Modelo.OyentePartida;
import Modelo.Partida;
import Vista.VistaJuego;
import Vista.VistaJuego.Accion;

import java.util.ArrayList;
import java.util.List;

// CONTROLADOR del MVC.
// Es el intermediario entre la Vista y el Modelo.
// La vista avisa lo que hizo el usuario y este controlador decide que pedirle al modelo.
public class ControladorJuego implements OyentePartida {
    private final VistaJuego vista;
    private Partida partida;

    public ControladorJuego(VistaJuego vista) {
        this.vista = vista;
        // La vista avisa por estos oyentes; el controlador decide que hacer.
        vista.setOyenteIniciar(this::alIniciar);
        vista.setOyenteContinuar(this::alContinuar);
        vista.setOyenteAccion(this::alAccion);
    }

    public void iniciar() {
        vista.mostrarInicio();
        vista.abrir();
    }

    // Observer: el modelo avisa y el controlador lo manda al registro de la vista.
    @Override
    public void alOcurrirEvento(String mensaje) {
        vista.agregarLog(mensaje);
    }

    // Inicio de la partida

    private void alIniciar() {
        String nombre1 = vista.getNombre1();
        String nombre2 = vista.getNombre2();

        if (nombre1.isEmpty() || nombre2.isEmpty()) {
            vista.mostrarError("Los dos entrenadores deben tener nombre");
            return;
        }

        // El combo de la vista empieza en 0 y crearMazo empieza en 1.
        Mazo mazo1 = FabricaCartas.crearMazo(vista.getMazo1() + 1);
        Mazo mazo2 = FabricaCartas.crearMazo(vista.getMazo2() + 1);

        if (!mazo1.esValido() || !mazo2.esValido()) {
            vista.mostrarError("Alguno de los mazos no es valido");
            return;
        }

        iniciarPartida(new Jugador(nombre1, mazo1), new Jugador(nombre2, mazo2));
    }

    private void iniciarPartida(Jugador j1, Jugador j2) {
        partida = new Partida(j1, j2);
        partida.agregarOyente(this);
        vista.limpiarLog();
        vista.agregarLog("Comienza el duelo: " + j1.getNombre() + " vs " + j2.getNombre());

        prepararJugador(j1, j2);
        prepararJugador(j2, j1);

        siguienteTurno();
    }

    // Cada jugador prepara su campo por separado para no ver la mano del otro.
    private void prepararJugador(Jugador j, Jugador rival) {
        vista.mostrarInfo("Preparacion", j.getNombre() + ", prepara tu campo. Que "
                + rival.getNombre() + " no mire la pantalla");
        partida.repartirManoInicial(j);

        List<ClasePokemon> basicos = partida.getBasicosEnMano(j);
        int i = vista.pedirOpcion(j.getNombre() + ": elige tu Pokemon activo", nombres(basicos), false);
        partida.colocarActivoInicial(j, basicos.get(i));

        while (partida.puedeColocarMasEnBancoInicial(j)) {
            basicos = partida.getBasicosEnMano(j);
            i = vista.pedirOpcion(j.getNombre() + ": colocas un Pokemon en el banco?", nombres(basicos), true);
            if (i < 0) break;
            partida.colocarEnBancoInicial(j, basicos.get(i));
        }
    }

    // Transicion entre turnos

    private void siguienteTurno() {
        vista.mostrarTransicion(partida.getJugadorActual().getNombre());
    }

    private void alContinuar() {
        partida.comenzarTurno();
        if (partida.hayGanador()) {
            anunciarFin();
            return;
        }
        refrescar();
        vista.mostrarTablero();
    }

    private void anunciarFin() {
        vista.anunciarGanador(partida.getGanador(), partida.getMotivo());
        if (vista.preguntarOtraPartida()) {
            vista.mostrarInicio();
        } else {
            vista.cerrar();
        }
    }

    // Acciones del tablero
    // En este avance solo se avisa que falta conectarlas.

    private void alAccion(Accion accion) {
        vista.mostrarError("La accion " + accion.getTexto() + " se completa en el siguiente avance.");
    }

    // Actualizar la vista con el estado del modelo

    private void refrescar() {
        vista.pintarTablero(partida.getJugadorActual(), partida.getRival(),
                partida.getTurno(), partida.getPremiosParaGanar());
        actualizarBotones();
    }

    // Habilita cada boton segun lo que diga Partida; si no se puede, el motivo sale como tooltip.
    private void actualizarBotones() {
        configurar(Accion.ENERGIA, partida.validarAdjuntarEnergia());
        configurar(Accion.BANCO, partida.validarColocarEnBanco());
        configurar(Accion.RETIRAR, partida.validarRetirar());
        configurar(Accion.EVOLUCIONAR, partida.validarEvolucionar());
        configurar(Accion.ATACAR, partida.validarAtacar());
        vista.configurarAccion(Accion.ENTRENADOR, true, null);
        vista.configurarAccion(Accion.PASAR, true, null);
    }

    private void configurar(Accion accion, Partida.Resultado resultado) {
        vista.configurarAccion(accion, resultado.exito(), resultado.mensaje());
    }

    // Utilidades

    private List<String> nombres(List<? extends ClaseCarta> cartas) {
        List<String> nombres = new ArrayList<>();
        for (ClaseCarta c : cartas) nombres.add(c.getNombre());
        return nombres;
    }

    // Nombre y PS de cada Pokemon.
    private List<String> etiquetas(List<ClasePokemon> pokemones) {
        List<String> etiquetas = new ArrayList<>();
        for (ClasePokemon p : pokemones) {
            etiquetas.add(p.getNombre() + " (" + p.getPsActual() + "/" + p.getPsMax() + " PS)");
        }
        return etiquetas;
    }
}
