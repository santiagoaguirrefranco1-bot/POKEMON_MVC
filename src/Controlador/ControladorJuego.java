package Controlador;

import Modelo.OyentePartida;
import Vista.VistaJuego;
import Vista.VistaJuego.Accion;

// CONTROLADOR del MVC.
// Es el intermediario entre la Vista y el Modelo.
// La vista avisa lo que hizo el usuario y este controlador decide que pedirle al modelo.
public class ControladorJuego implements OyentePartida {
    private final VistaJuego vista;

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

    // Todavia no se inicia la partida: este es el primer avance.
    private void alIniciar() {
        vista.mostrarError("El controlador esta en construccion.");
    }

    private void alContinuar() {
        // Se completa en el siguiente avance.
    }

    private void alAccion(Accion accion) {
        // Se completa en el siguiente avance.
    }
}
