package com.example.juegoqwantum.controlador;


import com.example.juegoqwantum.model.Color;
import com.example.juegoqwantum.model.Eventos;
import com.example.juegoqwantum.model.Juego;
import com.example.juegoqwantum.model.Jugador;
import com.example.juegoqwantum.observer.Observador;
import com.example.juegoqwantum.vista.VistaConsola;

import java.util.ArrayList;
import java.util.List;

public class ControladorConsola //implements Observador
{/*
    private Juego modelo;
    private VistaConsola vista;

    public ControladorConsola(Juego modelo, VistaConsola vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.modelo.agregarObservador(this);
    }

    public void iniciar() {
        actualizar();
        boolean b = true;

        while (b) {
            int opcion = vista.obtenerOpcion();

            switch (opcion) {
                case 1:
                    agregarNuevoJugador();
                    break;
                case 2:
                    b = inciarJuego();
                    break;

                case 3:
                    mostrarComoSeJuega();
                    break;
                case 0:
                    vista.mostrarMensaje("Hasta luego!");
                    return;
            }
        }
    }

    private void mostrarComoSeJuega() {
        vista.mostrarReglasDeJuego();
        vista.mostarMenu();

    }

    private void comenzarJuego() {
        while (modelo.getEstadoActual() != Eventos.JUEGO_FINALIZADO) {
            int opcion = vista.obtenerOpcion();
            switch (opcion) {
                case 1:
                    tirarDados();
                    break;
                case 2:
                    tirarDadosElegidos();
                    break;

                case 3:
                    elegirCombinacionColor();
                    break;

                case 4:
                    penalizar();
                    break;
                case 0:
                    vista.mostrarMensaje("Hasta luego!");
                    return;
                default:
                    vista.mostrarMensaje("Numero invalido");
                    break;
            }
        }

    }

    private void tirarDados() {
        boolean resultado = modelo.tirarTodosLosDados();
        if (!resultado) {
            vista.mostrarMensaje("NO se puede seguir tirando");
        } else {
            vista.mostrarMensaje("Puede elegir tirar todos los dados otra vez, ó elegir solo algunos para volver a tirar");
        }
    }

    private void tirarDadosElegidos() {
        if (modelo.getCantidadDeTiradas() == 0) {
            vista.mostrarMensaje("Debe tirar los dados primero");
        } else if (modelo.getCantidadDeTiradas() == 1) {
            List<Integer> dados;
            dados = vista.solicitarIndicesDadosParaVolverATirar();
            modelo.tirarDadosSeleccionados(dados);

        } else {
            vista.mostrarMensaje("NO se puede seguir tirando");
        }
    }

    private void elegirCombinacionColor() {
        if (modelo.getCantidadDeTiradas() == 0) {
            vista.mostrarMensaje("Debe tirar los dados primero");
        } else {
            boolean resultado;
            boolean volver = false;
            do {

                int colorElegido = vista.elegirCombinaciondeDados();
                if (colorElegido == 0) {
                    volver = true;
                    vista.mostrarMensaje("\nVolviendo...");
                    break;
                }
                resultado = modelo.elegirCombinacionAJugadorActual(colorElegido - 1);
                if (!resultado) {
                    vista.mostrarMensaje("\nNo se puede agregar este color.\n");
                }

            } while (!resultado);
            if (!volver && modelo.getEstadoActual() != Eventos.JUEGO_FINALIZADO) {
                darAElegirAlosDemasJugadores();
            }
        }
    }

    private void penalizar() {
        if (modelo.getCantidadDeTiradas() == 0) {
            vista.mostrarMensaje("Debe tirar los dados primero");
        } else {
            modelo.agregarPenalizacion();
            if (modelo.getEstadoActual() != Eventos.JUEGO_FINALIZADO) {
                darAElegirAlosDemasJugadores();
            }
        }
    }

    private void darAElegirAlosDemasJugadores() {
        ArrayList<Jugador> jugadores = modelo.getJugadores();
        for (Jugador jugador : jugadores) {
            if (jugador != modelo.getJugadorActual()) {
                vista.mostrarMensaje("\nQuiere el jugador " + jugador.getNombre() + " elegir una combinacion?");
                boolean entradaValida = false;
                do {
                    int opcion = vista.mostrarVistaParaELegir();
                    switch (opcion) {
                        //si
                        case 1:
                            vista.mostrarPlanilla(modelo.getPlanilla(jugador).getPlanilla());
                            boolean resultado;
                            boolean volver = false;
                            do {
                                int colorElegido = vista.elegirCombinaciondeDados();
                                if (colorElegido == 0) {
                                    volver = true;
                                    vista.mostrarMensaje("\nVolviendo...");
                                    break;
                                }
                                resultado = modelo.elegirCOombinacionAJugadorNoActivo(jugador, colorElegido - 1);
                                if (!resultado) {
                                    vista.mostrarMensaje("\nNo se puede agregar este color.\n");
                                }
                            } while (!resultado);
                            if (!volver) {
                                entradaValida = true;
                            }
                            break;
                        //no
                        case 2:
                            entradaValida = true;
                            break;
                        default:
                            vista.mostrarMensaje("Opcion incorrecta");

                    }
                } while (!entradaValida);
            }
        }
        if (modelo.getEstadoActual() != Eventos.JUEGO_FINALIZADO) {
            modelo.cambiarASiguienteJugador();
        }
    }

    private void agregarNuevoJugador() {
        String nombre = vista.solicitarDato("Ingrese nombre de Jugador: ");
        modelo.agregarJugador(nombre);
        vista.mostrarMensaje("Jugador agregado con exito.");
    }

    private boolean inciarJuego() {
        if (modelo.getCantidadJugadores() > 1) {
            modelo.iniciarJuego();
            comenzarJuego();
            return false;
        } else {
            if (modelo.getCantidadJugadores() == 0) {
                vista.mostrarMensaje("\nSe debe agregar un Jugador primero.");
            } else {
                vista.mostrarMensaje("\nSe debe agregar otro Jugador para poder comenzar");
            }
        }
        return true;
    }

    @Override
    public void actualizar() {

        switch (modelo.getEstadoActual()) {
            case JUEGO_CONFIG:
                vista.mostarMenu();
                break;
            case JUEGO_INICIADO:
                vista.mostrarMenuComenzarJuego(modelo.getJugadorActual().getNombre());
                break;
            case DADOS_TIRADOS:
                vista.mostrarDadosTirados(modelo.getDados());
                vista.mostrarPlanilla(modelo.getPlanillaJugadorActual().getPlanilla());
                vista.mostrarPenalizacion(Integer.toString(modelo.getJugadorActual().getPenalizazacion()));
                vista.mostrarPuntajePorColuman(modelo.getJugadorActual().getPuntajePorColumna());
                vista.mostrarMenuComenzarJuego(modelo.getJugadorActual().getNombre());
                break;
            case JUGADA_ELEGIDA:
                vista.mostrarDadosTirados(modelo.getDados());

                break;

            case PENALIZACION:
                vista.mostrarDadosTirados(modelo.getDados());
                break;
            case JUEGO_FINALIZADO:
                vista.mostrarFinDeJuego(modelo.getJugadores(), modelo.getGanador());
                break;
        }
    }*/
}
