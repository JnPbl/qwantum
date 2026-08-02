package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VistaConsola {
    private Scanner sc = new Scanner(System.in);

    public void mostarMenu() {

        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                      QWANTUM                            --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("--                MENU DE CONFIGURACION                    --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("--                      OPCIONES                           --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("-- 1) - AGREGAR JUGADOR                                    --");
        System.out.println("-- 2) - COMENZAR JUEGO                                     --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("-- 3) - COMO SE JUEGA?                0) - SALIR DEL JUEGO --");
        System.out.println("-------------------------------------------------------------");
    }

    public void mostrarMenuComenzarJuego(String nombre) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                      QWANTUM                            --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("--Turno jugador: " + nombre.toUpperCase() + "                             --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("--                      OPCIONES                           --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("-- 1) - TIRAR TODOS LOS DADOS                              --");
        System.out.println("-- 2) - TIRAR DADOS ELEGIDOS                               --");
        System.out.println("-- 3) - ELEGIR COMBINACION DE COLOR                        --");
        System.out.println("-- 4) - NO ELEGIR NINGUN COLOR                             --");
        System.out.println("-------------------------------------------------------------");
        System.out.println("-- 0) - SALIR DEL JUEGO                                    --");
        System.out.println("-------------------------------------------------------------");

    }

    public void mostrarDadosTirados(ArrayList<Dado> dados) {
        System.out.println("-------------------------------------------------------------");
        System.out.println("--                    DADOS TIRADOS                          --");
        System.out.println("---------------------------------------------------------------");

        System.out.println("1 - Dado Comun: " + ((Dado) dados.get(0)).getValorCara() + "\n");
        for (int i = 1; i < dados.size(); i++) {
            DadoColor d = (DadoColor) dados.get(i) ;
            if(d.isDisponible()){
                System.out.println(i + 1 + " - Dado Color: " + ((DadoColor) dados.get(i)).getValorCara() + " " + ((DadoColor) dados.get(i)).getColorCara());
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

    public void mostrarPlanilla(ArrayList<FilaDePuntos> planillaJugadorActual) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    PLANILLA DE PUNTAJE                    --");
        System.out.println("---------------------------------------------------------------");
        for (FilaDePuntos f : planillaJugadorActual) {
            Color colorFila = f.getColorFila();
            System.out.printf("%s : ",colorFila.toString());
            ArrayList<Integer> valoresDeLaFila = f.getFila();
            int casillasMostradas = 0;
            for (Integer valor : valoresDeLaFila) {
                System.out.printf("%d | ", valor);
                casillasMostradas++;
            }

            int casillasFaltantes = 6 - casillasMostradas;
            for (int i = 0; i < casillasFaltantes; i++) {
                System.out.printf("%d | ", 0) ;
            }

            System.out.println();
        }
        System.out.println("---------------------------------------------------------------");


    }

    public void mostrarPenalizacion(String dato){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    PENALIZACION: " + dato + "                  --");
        System.out.println("---------------------------------------------------------------");
    }

    public int elegirCombinaciondeDados(){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                     COLORES                               --");
        System.out.println("---------------------------------------------------------------");

        System.out.println("--   1 - ROJO    2 - AMARILLO    3 - CELESTE    4 - VIOLETA  --");
        System.out.println("--                   0 - volver                              --");
        return obtenerOpcion();
    }

    public void mostrarPuntajePorColuman(ArrayList<Integer> puntajes){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    PUNTAJE POR COLUMNA                    --");
        System.out.println("---------------------------------------------------------------");
        for(Integer p : puntajes){
            System.out.printf("%d | ", p);
        }
        System.out.println();
    }

    public void mostrarFinDeJuego(ArrayList<Jugador> jugadores, ArrayList<Jugador> ganador){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                    FIN DE JUEGO                           --");
        System.out.println("---------------------------------------------------------------");
        for (Jugador j : jugadores){
            System.out.printf("%s :       TOTAL de Puntos: %d\n",j.getNombre(),j.getPuntajeTotal());
        }

        System.out.println("---------------------------------------------------------------\n");
        if(ganador.size() >1){
            System.out.print("EMPATE: ");
            for (Jugador j : ganador){
                System.out.printf(" %s |",j.getNombre());
            }
            System.out.println();
        }else{
            System.out.printf("--            GANADOR: %s  !!!                 --\n",ganador.get(0).getNombre());
        }
    }

    public List<Integer> solicitarIndicesDadosParaVolverATirar() {
        List<Integer> indices = new ArrayList<>();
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

        return indices;
    }

    public int mostrarVistaParaELegir(){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                     OPCIONES                              --");
        System.out.println("---------------------------------------------------------------");

        System.out.println("--                  1 - SI   2 - NO                          --");
        return obtenerOpcion();
    }

    public void mostrarVistaParaVOlverAJugar(){
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("--                  Quieres volver a jugar ??                --");
        System.out.println("---------------------------------------------------------------");

        System.out.println("--                  1 - SI   2 - NO                          --");

    }

    private int validarEntrada(Scanner sc) {
        int opcion;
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
        return opcion;
    }

    public int obtenerOpcion() {
        System.out.print("\nSeleccione una opción: ");
        return validarEntrada(sc);
    }

    public String solicitarDato(String nombreDelDato) {
        System.out.print(nombreDelDato);
        sc.nextLine();
        return sc.nextLine();
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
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
