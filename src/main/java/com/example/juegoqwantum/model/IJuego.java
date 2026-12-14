package com.example.juegoqwantum.model;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public interface IJuego extends IObservableRemoto {
    void iniciarJuego() throws RemoteException;

    void reiniciarJuego() throws RemoteException;

    void comenzarJuego(String nombreJugador) throws RemoteException;

    void salirDelJuego(String nombre) throws RemoteException;

    void agregarJugador(String nombre) throws RemoteException;

    boolean tirarTodosLosDados() throws RemoteException;

    void tirarDadosSeleccionados(List<Integer> indices) throws RemoteException;

    boolean elegirColor(int color, String nombreJugador) throws RemoteException;

    boolean elegirCombinacionAJugadorActual(int color) throws RemoteException;

    boolean elegirCOombinacionAJugadorNoActivo(Jugador jugador, int color) throws RemoteException;

    void pasar(String nombreJugador) throws RemoteException;

    void cambiarASiguienteJugador() throws RemoteException;

    void agregarPenalizacion() throws RemoteException;

    ArrayList<Jugador> getJugadoresNoActivos() throws RemoteException;

    ArrayList<Dado> getDados() throws RemoteException;

    int getCantidadDeTiradas() throws RemoteException;

    Jugador getJugadorActual() throws RemoteException;

    Eventos getEstadoActual() throws RemoteException;

    ArrayList<Jugador> getJugadores() throws RemoteException;

    ArrayList<Jugador> getJugadoresQuePuedenElegir() throws RemoteException;

    int getCantidadJugadores() throws RemoteException;

    PlanillaDePuntos getPlanillaJugador(String jugador) throws RemoteException;

    int getPenalizacion(String nombreJugador) throws RemoteException;

    ArrayList<Integer> getPuntajePorColumna(String nombreJugador) throws RemoteException;

    Jugador getJugadorConsultado() throws RemoteException;

    PlanillaDePuntos getPlanilla(Jugador j) throws RemoteException;

    ArrayList<Jugador> getGanador() throws RemoteException;

    boolean guardar(ArrayList<Jugador> ganadores) throws RemoteException;

    ArrayList<Jugador> cargar() throws RemoteException;

    int getCantidadJugadoresListos()throws RemoteException;
    void confirmarResultados(String nombreJugador) throws RemoteException;
}
