package com.example.juegoqwantum.controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import com.example.juegoqwantum.AppGui;
import com.example.juegoqwantum.model.Eventos;
import com.example.juegoqwantum.model.IJuego;
import com.example.juegoqwantum.model.Jugador;
import com.example.juegoqwantum.utils.Paths;
import com.example.juegoqwantum.vista.VistaGUIComoSeJuega;
import com.example.juegoqwantum.vista.VistaGUIConfig;
import com.example.juegoqwantum.vista.VistaGui;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ControladorGui implements IControladorRemoto {
    private IJuego modelo;

    private VistaGui vistaJuego;
    private VistaGUIConfig vistaConfig;
    private VistaGUIComoSeJuega vistaReglas;

    private String nombreJugador;

    public ControladorGui() {
    }


    public void setVistaConfig(VistaGUIConfig vista) {
        this.vistaConfig = vista;
        vistaJuego = null;
        vistaReglas = null;
    }

    public void setVistaJuego(VistaGui vista) {
        this.vistaJuego = vista;
        vistaConfig = null;
        vistaReglas = null;
    }

    public void setVistaReglas(VistaGUIComoSeJuega vista) {
        this.vistaReglas = vista;
        vistaJuego = null;
        vistaConfig = null;
    }

    //------------metodos vista Juego----------------------------


    public void tirarDados() throws RemoteException {
        if (this.modelo == null) {
            vistaJuego.mostrarMensaje("Estableciendo conexión remota con el servidor Qwantum... Espere un momento.");
            return;
        }
        boolean resultado = modelo.tirarTodosLosDados();
        if (!resultado) {
            vistaJuego.mostrarMensaje("NO se puede seguir tirando");
        } else {
            if (modelo.getCantidadDeTiradas() == 1) {
                vistaJuego.mostrarMensaje(" Puede elegir tirar todos los dados otra vez, ó elegir solo algunos para volver a tirar ");
            }
        }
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

    public void elegirColor(int colorElegido) throws RemoteException {
        if (modelo.getCantidadDeTiradas() == 0) {
            vistaJuego.mostrarMensaje("Debe tirar los dados primero");
        } else {
            boolean resultado;
            resultado = modelo.elegirColor(colorElegido, nombreJugador);
            if (!resultado) {
                vistaJuego.mostrarMensaje("No se puede agregar este color.");
            }
        }
    }


    public void penalizar() throws RemoteException {
        if (modelo.getCantidadDeTiradas() == 0) {
            vistaJuego.mostrarMensaje("Debe tirar los dados primero");
        } else {
            modelo.agregarPenalizacion();

        }
    }

    private boolean puedeElegir() throws RemoteException {
        for (Jugador j : modelo.getJugadoresQuePuedenElegir()) {
            if (j.getNombre().equals(nombreJugador)) {
                return true;
            }
        }
        return false;
    }


    public void pasar() throws RemoteException {
        modelo.pasar(nombreJugador);
    }


    public void reiniciarJuego() throws RemoteException {
        modelo.reiniciarJuego();
        AppGui.appGui.setScene(Paths.CONFIG);
    }

    public void salir() throws RemoteException {
        modelo.salirDelJuego(nombreJugador);
        Platform.exit();
        System.exit(0);
    }

    public void volverAJugar()throws RemoteException {
        modelo.reiniciarJuego();
        AppGui.appGui.setScene(Paths.CONFIG);
    }

/*
    @Override
    public void actualizar() {
        switch (modelo.getEstadoActual()) {
            case JUEGO_INICIADO:
                vista.mostrarMensaje("Es tu turno " + modelo.getJugadorActual().getNombre());
                vista.actualizarJugador(modelo.getJugadorActual().getNombre());
                vista.actualizarTiradas(modelo.getCantidadDeTiradas());
                vista.actualizarPenalizacion(modelo.getJugadorActual().getPenalizazacion());
                vista.actualizarPlanilla(modelo.getPlanillaJugadorActual().getPlanilla());
                vista.actualizarPuntajePorColumna(modelo.getJugadorActual().getPuntajePorColumna());
                break;
            case DADOS_TIRADOS:
                vista.mostrarMensaje(" ");
                vista.actualizarDados(modelo.getDados());
                vista.actualizarTiradas(modelo.getCantidadDeTiradas());
                vista.actualizarPenalizacion(modelo.getJugadorActual().getPenalizazacion());

                break;
            case JUGADA_ELEGIDA:
                //vista.mostrarDadosTirados(modelo.getDados());
                vista.actualizarDados(modelo.getDados());
                break;

            case PENALIZACION:
                vista.actualizarPenalizacion(modelo.getJugadorActual().getPenalizazacion());
                break;
            case JUEGO_FINALIZADO:
                vista.mostrarFinDeJuego(modelo.getJugadores(), modelo.getGanador());
                break;
        }
    }
*/
//------------metodos vista COnfig-----------------

    public void agregarJugador(String nombre) throws RemoteException {
        modelo.agregarJugador(nombre);
        nombreJugador = nombre;
    }

    public void comenzarJuego() throws RemoteException {

        AppGui.appGui.setScene(Paths.JUEGO);
        modelo.iniciarJuego();

    }

    public void comoSeJuega() {
        AppGui.appGui.setScene(Paths.COMOJUEGO);
    }

    public ArrayList<Jugador> cargar() throws RemoteException {
        return modelo.cargar();
    }


// -----------metodos vista Como se juega----------

    public void volver() {
        AppGui.appGui.setScene(Paths.CONFIG);
    }


    //-----------------------------------------------------

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.modelo = (IJuego) modeloRemoto;
    }

    @Override
    public void actualizar(IObservableRemoto iObservableRemoto, Object estado) throws RemoteException {
        Platform.runLater(() -> {
            try {
                Eventos evento = (Eventos) estado;
                if (vistaConfig != null) {
                    vistaConfig.actualizarJugadores(modelo.getJugadores());
                    if (modelo.getCantidadJugadores() >= 2 && nombreJugador != null) {
                        vistaConfig.inhabilitarButonComenzar(false);
                    } else {
                        vistaConfig.inhabilitarButonComenzar(true);
                    }

                    return;
                }

                if (vistaJuego != null) {

                    switch (evento) {
                        case JUEGO_INICIADO:
                            vistaJuego.actualizarJugador(nombreJugador);

                            if (modelo.getJugadorActual().getNombre().equals(nombreJugador)) {
                                vistaJuego.mostrarMensaje("Es tu turno de jugar");
                                vistaJuego.actualizarTiradas(modelo.getCantidadDeTiradas());
                                vistaJuego.inhabilitarButones(false);
                                vistaJuego.ocultarVistaButton(false);
                            } else {
                                vistaJuego.mostrarMensaje("Es el turno de " + modelo.getJugadorActual().getNombre());
                                vistaJuego.actualizarTiradas(0);
                                vistaJuego.inhabilitarButones(true);
                                vistaJuego.ocultarVistaButton(false);
                            }

                            vistaJuego.actualizarPenalizacion(modelo.getPenalizacion(nombreJugador));
                            vistaJuego.actualizarPlanilla(modelo.getPlanillaJugador(nombreJugador).getPlanilla());
                            vistaJuego.actualizarPuntajePorColumna(modelo.getPuntajePorColumna(nombreJugador));

                            break;
                        case DADOS_TIRADOS:
                            vistaJuego.actualizarDados(modelo.getDados());
                            if (modelo.getJugadorActual().getNombre().equals(nombreJugador)) {
                                vistaJuego.actualizarTiradas(modelo.getCantidadDeTiradas());
                            } else {
                                vistaJuego.actualizarTiradas(0);
                            }

                            break;
                        case JUGADA_ELEGIDA:
                            vistaJuego.mostrarMensaje("Espera....los demas jugadores estan jugando");
                            vistaJuego.actualizarPenalizacion(modelo.getPenalizacion(nombreJugador));
                            vistaJuego.actualizarDados(modelo.getDados());
                            if (modelo.getJugadorActual().getNombre().equals(nombreJugador)) {
                                vistaJuego.inhabilitarButones(true);
                                vistaJuego.ocultarVistaButton(false);
                            }

                            if (modelo.getJugadorConsultado().getNombre().equals(nombreJugador)) {
                                vistaJuego.mostrarMensaje(nombreJugador + " Tienes una oportunidad para elegir una combinacion de DADOS... Quieres elegir ?");
                                vistaJuego.ocultarVistaButton(true);
                                vistaJuego.habilitarButtonColor(false);

                            } else {
                                vistaJuego.ocultarVistaButton(false);
                                vistaJuego.habilitarButtonColor(true);
                            }
                            break;

                        case PENALIZACION:
                            vistaJuego.actualizarPenalizacion(modelo.getJugadorActual().getPenalizazacion());
                            break;
                        case JUEGO_FINALIZADO:
                            vistaJuego.mostrarFinDeJuego(modelo.getJugadores(), modelo.getGanador());
                            break;


                    }
                    return;
                }

            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });


    }
}