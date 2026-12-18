package com.example.juegoqwantum.controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import com.example.juegoqwantum.model.Eventos;
import com.example.juegoqwantum.model.IJuego;
import com.example.juegoqwantum.model.Jugador;
import com.example.juegoqwantum.vista.IVista;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ControladorGui implements IControladorRemoto {
    private IJuego modelo;
    private IVista vistaJuego;
    private String nombreJugador;

    public ControladorGui(IVista vista) {
        this.vistaJuego = vista;
        this.vistaJuego.setControlador(this);
    }

    //------------metodos vista Juego----------------------------

    public int getCantidadDeTiradas() throws RemoteException {
        return modelo.getCantidadDeTiradas();
    }

    public boolean tirarDados() throws RemoteException {
        boolean resultado = modelo.tirarTodosLosDados();
        if (!resultado) {
            vistaJuego.mostrarMensaje("NO se puede seguir tirando");
        } else {
            if (modelo.getCantidadDeTiradas() == 1) {
                vistaJuego.mostrarMensaje(" Puede elegir tirar todos los dados otra vez, ó elegir solo algunos para volver a tirar ");
            }
        }
        return resultado;
    }

    public void tirarDadosElegidos(List<Integer> dados) throws RemoteException {
        if (modelo.getCantidadDeTiradas() == 0) {
            vistaJuego.mostrarMensaje("Debe tirar los dados primero");
        } else if (modelo.getCantidadDeTiradas() == 1) {
            modelo.tirarDadosSeleccionados(dados);

        } else {
            vistaJuego.mostrarMensaje("NO se puede seguir tirando");
        }
    }

    public boolean elegirColor(int colorElegido) throws RemoteException {
        if (modelo.getCantidadDeTiradas() == 0) {
            vistaJuego.mostrarMensaje("Debe tirar los dados primero");
            return false;
        }
            boolean resultado;
            resultado = modelo.elegirColor(colorElegido, nombreJugador);
            if (!resultado) {
                vistaJuego.mostrarMensaje("No se puede agregar este color.");
            }
        return resultado;
    }


    public boolean penalizar() throws RemoteException {
        if (modelo.getCantidadDeTiradas() == 0) {
            vistaJuego.mostrarMensaje("Debe tirar los dados primero");
            return false;
        }
        modelo.agregarPenalizacion();
        return true;
    }


    public void pasar() throws RemoteException {
        modelo.pasar(nombreJugador);
    }

    public void confirmarResultados() throws RemoteException {
        modelo.confirmarResultados(nombreJugador);
    }


    //------------metodos vista COnfig-----------------

    public void agregarJugador(String nombre) throws RemoteException {
        nombreJugador = nombre;
        modelo.agregarJugador(nombre);
    }

    public void comenzarJuego() throws RemoteException {
        modelo.comenzarJuego(nombreJugador);
    }

    public void comoSeJuega() {
        vistaJuego.mostrarReglas();
    }

    public ArrayList<Jugador> cargar() throws RemoteException {
        return modelo.cargar();
    }


    // -----------metodos vista Como se juega----------

    public void volver() {
        vistaJuego.mostrarConfiguracion();
    }


    //-----------------------------------------------------

    public void iniciar() {
        vistaJuego.iniciar();
    }

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.modelo = (IJuego) modeloRemoto;
    }

    @Override
    public void actualizar(IObservableRemoto iObservableRemoto, Object estado) throws RemoteException {

        Eventos evento = (Eventos) estado;

        switch (evento) {
            case JUEGO_CONFIG:
                ArrayList<Jugador> jugadores = modelo.getJugadores();
                boolean sePuedeComenzar = jugadores.size() >= 2;
                vistaJuego.actualizarJugadoresEsperando(
                        jugadores,
                        sePuedeComenzar
                );
                break;
            case JUGADORES_LISTOS:
                int listos = modelo.getCantidadJugadoresListos();
                int total = modelo.getJugadores().size();

                vistaJuego.mostrarMensajeListos(
                        "Esperando a los demás jugadores... (" +
                                listos + "/" + total + " listos)"
                );

                break;
            case JUEGO_INICIADO:
                vistaJuego.mostrarJuego();
                boolean esMiTurno = modelo.getJugadorActual().getNombre().equals(nombreJugador);
                vistaJuego.actualizarJugador(nombreJugador);
                vistaJuego.actualizarPenalizacion(modelo.getPenalizacion(nombreJugador));
                vistaJuego.actualizarPlanilla(modelo.getPlanillaJugador(nombreJugador).getPlanilla());
                vistaJuego.actualizarPuntajePorColumna(modelo.getPuntajePorColumna(nombreJugador));

                if (esMiTurno) {
                    vistaJuego.mostrarMensaje("Es tu turno de jugar");
                    vistaJuego.actualizarTiradas(modelo.getCantidadDeTiradas());

                } else {
                    vistaJuego.actualizarTiradas(0);
                    vistaJuego.mostrarMensaje("Es el turno de " + modelo.getJugadorActual().getNombre());

                }

                vistaJuego.habilitarTurnoPrincipal(esMiTurno);
                break;
            case DADOS_TIRADOS:
                vistaJuego.actualizarDados(modelo.getDados());
                boolean esMiTurnoDados = modelo.getJugadorActual().getNombre().equals(nombreJugador);
                if (esMiTurnoDados) {
                    int tiradas = modelo.getCantidadDeTiradas();
                    vistaJuego.actualizarTiradas(tiradas);

                }

                break;
            case JUGADA_ELEGIDA:
                vistaJuego.actualizarPenalizacion(modelo.getPenalizacion(nombreJugador));
                vistaJuego.actualizarDados(modelo.getDados());

                boolean soyConsultado = modelo.getJugadorConsultado() != null && modelo.getJugadorConsultado().getNombre().equals(nombreJugador);

                if (soyConsultado) {
                    vistaJuego.mostrarMensaje("\n" + nombreJugador + " Tienes una oportunidad para elegir una combinacion de DADOS... Quieres elegir ?");

                } else {
                    vistaJuego.mostrarMensaje("Espera....los demas jugadores estan jugando");

                }

                vistaJuego.solicitarDecisionConsulta(soyConsultado);
                break;

            case PENALIZACION:
                vistaJuego.actualizarPenalizacion(modelo.getJugadorActual().getPenalizazacion());
                break;
            case JUEGO_FINALIZADO:
                vistaJuego.mostrarFinDeJuego(modelo.getJugadores(), modelo.getGanador());
                break;

            case JUEGO_REINICIADO:
               volver();
                break;
        }
        return;

    }
}