package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.model.Dado;
import com.example.juegoqwantum.model.FilaDePuntos;
import com.example.juegoqwantum.model.Jugador;

import java.util.ArrayList;

public interface IVista {

    void setControlador(ControladorGui controlador);

    void mostrarMensaje(String mensaje);

    void iniciar();

    //metodos de vista juego
    void actualizarJugador(String nombreJugador);

    void actualizarJugadoresEsperando(ArrayList<Jugador> jugadores, boolean sePuedeComenzar);

    void actualizarTiradas(int cantidadDeTiradas);

    void actualizarPenalizacion(int penalizacion);

    void actualizarDados(ArrayList<Dado> dados);

    void actualizarPlanilla(ArrayList<FilaDePuntos> planillaJugadorActual);

    void actualizarPuntajePorColumna(ArrayList<Integer> puntajePorColumna);

    void mostrarFinDeJuego(ArrayList<Jugador> jugadores, ArrayList<Jugador> ganador);

    // Gestión de estados de turno/controles
    void habilitarTurnoPrincipal(boolean esMiTurno);

    void solicitarDecisionConsulta(boolean debeResponder);

    void mostrarMensajeListos(String mensaje);

    void volver();


    void mostrarConfiguracion();
    void mostrarJuego();
    void mostrarReglas();
}
