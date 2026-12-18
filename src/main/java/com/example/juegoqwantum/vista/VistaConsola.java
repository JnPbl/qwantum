package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.model.*;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class VistaConsola implements IVista {
    private ControladorGui controlador;
    private Scanner sc = new Scanner(System.in);
    private final AtomicBoolean menuTurnoActivo = new AtomicBoolean(false);
    private volatile boolean terminarTurno = false;

    @Override
    public void setControlador(ControladorGui controlador) {
        this.controlador = controlador;
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void actualizarJugador(String nombreJugador) {
        System.out.println("\n=============================================================");
        System.out.println("                JUGADOR: " + nombreJugador.toUpperCase());
        System.out.println("=============================================================");
    }

    @Override
    public void actualizarJugadoresEsperando(ArrayList<Jugador> jugadores, boolean sePuedeComenzar) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                      SALA DE ESPERA                     --");
        System.out.println("-------------------------------------------------------------");

        for (Jugador j : jugadores) {
            System.out.println("              * " + j.getNombre());
        }

        if (sePuedeComenzar) {
            System.out.println("\n[+] Hay suficientes jugadores.");
        }

        System.out.println("\n");
        System.out.println("\n");
    }

    @Override
    public void actualizarTiradas(int cantidadDeTiradas) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                   TIRADAS: " + cantidadDeTiradas + "/2                         --");
        System.out.println("-------------------------------------------------------------");
    }

    @Override
    public void actualizarPenalizacion(int penalizacion) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    PENALIZACION: " + penalizacion + "                      --");
        System.out.println("-------------------------------------------------------------");
    }

    @Override
    public void actualizarDados(ArrayList<Dado> dados) {
        System.out.println("---------------------------------------------------------------");
        System.out.println("--                    DADOS TIRADOS                          --");
        System.out.println("---------------------------------------------------------------");

        if (dados == null || dados.isEmpty()) {
            System.out.println("No hay dados tirados en la mesa.");
            return;
        }

        System.out.println("1 - Dado Comun: " + (dados.get(0)).getValorCara() + "\n");
        System.out.println("- Dados de Color: ");
        for (int i = 1; i < dados.size(); i++) {
            DadoColor d = (DadoColor) dados.get(i);
            if (d.isDisponible()) {
                String nombreColor = String.valueOf(((DadoColor) dados.get(i)).getColorCara());
                String numeroYColor = (dados.get(i)).getValorCara() + " " + nombreColor;
                System.out.println(i + 1 + ") - " + colorearTexto(numeroYColor, nombreColor));
            }
        }
        System.out.println("--------------------------------------------------------------");
    }

    @Override
    public void actualizarPlanilla(ArrayList<FilaDePuntos> planillaJugadorActual) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                   PLANILLA DE PUNTAJE                   --");
        System.out.println("-------------------------------------------------------------");
        for (FilaDePuntos f : planillaJugadorActual) {
            Color colorFila = f.getColorFila();
            String nombreFilaPintado = colorearTexto(colorFila.toString(), colorFila.toString());
            System.out.printf("%s : ", nombreFilaPintado);

            ArrayList<Integer> valoresDeLaFila = f.getFila();
            int casillasMostradas = 0;
            for (Integer valor : valoresDeLaFila) {
                System.out.printf("%d | ", valor);
                casillasMostradas++;
            }

            int casillasFaltantes = 6 - casillasMostradas;
            for (int i = 0; i < casillasFaltantes; i++) {
                System.out.printf("%d | ", 0);
            }

            System.out.println();
        }
        System.out.println("-------------------------------------------------------------");


    }

    @Override
    public void actualizarPuntajePorColumna(ArrayList<Integer> puntajes) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    PUNTAJE POR COLUMNA                  --");
        System.out.println("-------------------------------------------------------------");
        for (Integer p : puntajes) {
            System.out.printf("%d | ", p);
        }
        System.out.println();
    }

    @Override
    public void mostrarFinDeJuego(ArrayList<Jugador> jugadores, ArrayList<Jugador> ganador) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    FIN DE JUEGO                           --");
        System.out.println("---------------------------------------------------------------");
        for (Jugador j : jugadores) {
            System.out.printf("%s :       TOTAL de Puntos: %d\n", j.getNombre(), j.getPuntajeTotal());
        }

        System.out.println("---------------------------------------------------------------\n");
        if (ganador.size() > 1) {
            System.out.print("EMPATE: ");
            for (Jugador j : ganador) {
                System.out.printf(" %s |", j.getNombre());
            }
            System.out.println();
        } else {
            System.out.printf("--            GANADOR: %s  !!!                 --\n", ganador.get(0).getNombre());
        }
        try {
            controlador.confirmarResultados();
        } catch (RemoteException e) {
            mostrarMensaje("Error al confirmar resultados: " + e.getMessage());
        }
    }

    @Override
    public void habilitarTurnoPrincipal(boolean esMiTurno) {
        if (esMiTurno) {
            terminarTurno = false;
            if (menuTurnoActivo.compareAndSet(false, true)) {
                new Thread(() -> {
                    try {
                        mostrarMenuComenzarJuego();
                    } finally {
                        menuTurnoActivo.set(false);
                    }
                }).start();
            }
        } else {
            terminarTurno = true;
            menuTurnoActivo.set(false);
            System.out.println("\nEsperando a que el otro jugador complete su turno...");
        }
    }

    @Override
    public void solicitarDecisionConsulta(boolean debeResponder) {
        if (debeResponder) {
            new Thread(() -> {
                boolean decisionTomada = false;
                while (!decisionTomada) {
                    int desicion = mostrarVistaParaELegirAJugadorConsultado();
                    try {
                        if (desicion == 1) {
                            int color = elegirCombinaciondeDados();
                            if (controlador.elegirColor(color)) {
                                decisionTomada = true;
                            }
                        } else if (desicion == 2) {
                            controlador.pasar();
                            decisionTomada = true;
                        }
                    } catch (RemoteException e) {
                        mostrarMensaje("Error: " + e.getMessage());
                        decisionTomada = true;
                    }
                }
            }).start();
        }

    }

    @Override
    public void mostrarMensajeListos(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void volver() {
        mostrarConfiguracion();
    }

    @Override
    public void mostrarConfiguracion() {
        new Thread(this::mostarMenuConfiguracion).start();
    }

    @Override
    public void mostrarJuego() {

    }

    @Override
    public void mostrarReglas() {
        mostrarReglasDeJuego();
    }

    public void iniciar() {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                      QWANTUM                            --");
        System.out.println("-------------------------------------------------------------");
        mostrarRankig();
        mostrarConfiguracion();
    }

    private void mostrarRankig() {
        System.out.println("-------------------------------------------------------------");
        System.out.println("--                      RANKING                            --");
        System.out.println("-------------------------------------------------------------");

        try {
            if (controlador != null) {
                ArrayList<Jugador> ganadores = controlador.cargar();
                if (ganadores.isEmpty()) {
                    System.out.println("--                 * no haydatos *                         --");
                } else {
                    for (Jugador j : ganadores) {
                        System.out.println("-- -" + j.getNombre() + " " + j.getPuntajeTotal() + " pts");
                    }
                }
            }
        } catch (RuntimeException | RemoteException e) {
            System.err.println("No se pudo cargar el ranking remoto.");
        }
    }


    public void mostarMenuConfiguracion() {
        boolean enMenu = true;
        boolean jugadorAgregado = false;


        while (enMenu) {
            System.out.println("\n-------------------------------------------------------------");
            System.out.println("--                MENU DE CONFIGURACION                    --");
            System.out.println("-------------------------------------------------------------");
            System.out.println("--                      OPCIONES                           --");
            System.out.println("-------------------------------------------------------------");
            if (!jugadorAgregado) {
                System.out.println("-- 1) - AGREGAR JUGADOR                                    --");
            }
            System.out.println("-- 2) - COMENZAR JUEGO                                     --");
            System.out.println("-------------------------------------------------------------");
            System.out.println("-- 3) - COMO SE JUEGA?                0) - SALIR DEL JUEGO --");
            System.out.println("-------------------------------------------------------------");

            int opcion = obtenerOpcion();
            try {
                switch (opcion) {
                    case 1:
                        String nombre = solicitarDato("Ingrese nombre de Jugador: ");
                        if (!nombre.isBlank()) {
                            controlador.agregarJugador(nombre.toUpperCase());
                            jugadorAgregado = true;
                        }
                        break;
                    case 2:
                        controlador.comenzarJuego();
                        enMenu = false;
                        break;
                    case 3:
                        controlador.comoSeJuega();
                        break;
                    case 0:
                        mostrarMensaje("Hasta luego!");
                        enMenu = false;
                        return;
                    default:
                        mostrarMensaje("Opción no válida.");

                }
            } catch (RemoteException e) {
                mostrarMensaje("Error: " + e.getMessage());
            }
        }
    }

    public void mostrarMenuComenzarJuego() {
        boolean enjuego = true;

        while (enjuego && !terminarTurno) {
            int tiradasActuales = 0;
            try {
                tiradasActuales = controlador.getCantidadDeTiradas();
            } catch (RemoteException e) {
                mostrarMensaje("Error al consultar tiradas: " + e.getMessage());
            }
            System.out.println("\n------------------------------------------------------------");
            System.out.println("--                      OPCIONES                           --");
            System.out.println("-------------------------------------------------------------");
            if (tiradasActuales < 2) {
                System.out.println("-- 1) - TIRAR TODOS LOS DADOS                              --");
                System.out.println("-- 2) - TIRAR DADOS ELEGIDOS                               --");
            }
            System.out.println("-- 3) - ELEGIR COMBINACION DE COLOR                        --");
            System.out.println("-- 4) - PENALIZAR                                          --");
            System.out.println("-------------------------------------------------------------");
            System.out.println("-- 0) - SALIR DEL JUEGO                                    --");
            System.out.println("-------------------------------------------------------------");

            int opcion = obtenerOpcion();
            if (terminarTurno) {
                break;
            }
            try {
                switch (opcion) {
                    case 1:
                        if (tiradasActuales < 2) {
                            controlador.tirarDados();
                        } else {
                            mostrarMensaje("Ya realizaste las 2 tiradas permitidas. Debes elegir color o penalizar.");
                        }

                        break;
                    case 2:
                        if (tiradasActuales < 2) {
                            List<Integer> dados = solicitarIndicesDadosParaVolverATirar();
                            if (!dados.isEmpty()) {
                                controlador.tirarDadosElegidos(dados);
                            }
                        } else {
                            mostrarMensaje("Ya realizaste las 2 tiradas permitidas. Debes elegir color o penalizar.");
                        }
                        break;
                    case 3:
                        int color = elegirCombinaciondeDados();
                        if (color != -1) {
                            if (controlador.elegirColor(color)) {
                                enjuego = false;
                            }
                        }
                        break;
                    case 4:
                        if (controlador.penalizar()) {
                            enjuego = false;
                        }

                        break;
                    case 0:
                        mostrarMensaje("Hasta luego!");
                        enjuego = false;
                        return;
                    default:
                        mostrarMensaje("Opción no válida.");

                }
            } catch (RemoteException e) {
                mostrarMensaje("Error: " + e.getMessage());
            }

        }
    }


    public String obtenerCodigoColorParaTerminal(String color) {
        String resultado;
        switch (color) {
            case "ROJO":
                resultado = "\u001B[31m";
                break;
            case "AMARILLO":
                resultado = "\u001B[33m";
                break;
            case "CELESTE":
                resultado = "\u001B[34m";
                break;
            case "VIOLETA":
                resultado = "\u001B[35m";
                break;
            default:
                resultado = "\u001B[0m";
        }
        return resultado;
    }

    public String colorearTexto(String texto, String color) {
        if (texto == null) {
            return "";
        }
        return obtenerCodigoColorParaTerminal(color) + texto + "\u001B[0m";
    }


    public int elegirCombinaciondeDados() throws RemoteException {
        if (controlador.getCantidadDeTiradas() == 0) {
            mostrarMensaje("Debe tirar los dados primero");
            return -1;
        }
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                     COLORES                               --");
        System.out.println("---------------------------------------------------------------");

        System.out.println("--   "
                + colorearTexto("0 - ROJO", "ROJO") + "    "
                + colorearTexto("1 - AMARILLO", "AMARILLO") + "    "
                + colorearTexto("2 - CELESTE", "CELESTE") + "    "
                + colorearTexto("3 - VIOLETA", "VIOLETA")
                + "  --");
        System.out.println("---------------------------------------------------------------");
        return obtenerOpcion();
    }


    public List<Integer> solicitarIndicesDadosParaVolverATirar() throws RemoteException {
        List<Integer> indices = new ArrayList<>();
        if (controlador.getCantidadDeTiradas() == 0) {
            mostrarMensaje("Debe tirar los dados primero");
        } else if (controlador.getCantidadDeTiradas() == 1) {

            int indiceSeleccionado;

            System.out.println("\n-------------------------------------------------------------");
            System.out.println("--                 SELECCIÓN DE DADOS                        --");
            System.out.println("---------------------------------------------------------------");

            do {
                System.out.print("\nIngrese el número del dado a volver a tirar (1-7, o 0 para finalizar): ");
                indiceSeleccionado = obtenerOpcion();

                if (indiceSeleccionado > 0) {
                    if (indiceSeleccionado <= 7) {
                        indices.add(indiceSeleccionado - 1);
                        System.out.println("\nDado " + indiceSeleccionado + " marcado para volver a tirar.");
                    } else {
                        System.out.println("\nÍndice fuera del rango válido (1-7).");
                    }
                }
            } while (indiceSeleccionado != 0);


        } else {
            mostrarMensaje("NO se puede seguir tirando");
        }
        return indices;
    }

    public int mostrarVistaParaELegirAJugadorConsultado() {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                     OPCIONES                              --");
        System.out.println("---------------------------------------------------------------");
        System.out.println("-- 1) - Elegir combinacion de Color                          --");
        System.out.println("-- 2) - PASAR                                                --");
        System.out.println("---------------------------------------------------------------");
        return obtenerOpcion();
    }

    private int validarEntrada(Scanner sc) {
        int opcion;
        synchronized (sc) {
            do {
                while (!sc.hasNextInt()) {
                    System.out.println("\nValor no válido");
                    sc.next();
                    System.out.print("\nIntroduce un número entero positivo: ");
                }
                opcion = sc.nextInt();
                if (opcion < 0) {
                    System.out.println("\nValor no válido");
                }
            } while (opcion < 0);
            sc.nextLine();
        }
        return opcion;
    }

    public int obtenerOpcion() {
        System.out.print("\nSeleccione una opción: ");
        return validarEntrada(sc);
    }

    public String solicitarDato(String nombreDelDato) {
        System.out.print(nombreDelDato);
        return sc.nextLine();
    }


    public void mostrarReglasDeJuego() {
        System.out.print("\nQWANTUM es un juego de dados y estrategia en el que se debe completar la combinacion de ");
        System.out.print("\ncolores en su hoja de puntuacion.");
        System.out.print("\nPara iniciar se necesita minimo 2 jugadores. ");
        System.out.print("\nEn cada turno el jugador tiene hasta 2 oportunidades para tirar los dados:");
        System.out.print("\n1era tirada OBLIGATORIA y la 2da es opcional.");
        System.out.print("\nEn la segunda tirada puede tirar TODOS los dados o elegir solo algunos para volver a tirar");
        System.out.print("\nLuego el jugador debe elegir el color que se sumara con el dado comun y que se anotara en ");
        System.out.print("\nla planilla del jugador, si un color no aparece solo se toma el valor del dado comun. ");
        System.out.print("\nEn caso de que el jugador no quiera elegir, se penalizara con 1 punto. Luego los demas jugadores ");
        System.out.print("\npueden elegir una combinacion en caso de no elegir no se penaliza.");
        System.out.print("\nCuando se elige un mismo color las primeras 4 veces la suma debe ser mayor al numero anterior");
        System.out.print("\ny la 5ta y 6ta vez deben ser menor. ");
        System.out.print("\nCuando una columna se completa se anota en la planilla de puntaje el 2do valor mas bajo de la columna.");
        System.out.print("\nEl juego termina cuando algun jugador complete la planilla o alcanze a 5 puntos de penalizacion.");
        System.out.print("\nEl ganador sera el tenga mayor puntaje\n ");


    }


}
