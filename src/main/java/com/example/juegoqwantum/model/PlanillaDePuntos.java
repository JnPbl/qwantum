package com.example.juegoqwantum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

public class PlanillaDePuntos implements Serializable {
    private ArrayList<FilaDePuntos> planilla;
    private int penalizacion;
    private ArrayList<Integer> puntajePorColumna;


    public PlanillaDePuntos() {
        this.planilla = new ArrayList<>();
        this.penalizacion = 0;
        agregarFilas();
        this.puntajePorColumna = new ArrayList<>();
        inicializarPuntajePorColumna();

    }

    public void reiniciarPlanilla(){
        this.penalizacion = 0;
        inicializarPuntajePorColumna();
        for(FilaDePuntos f: planilla){
            f.vaciarFila();
        }
    }

    private void agregarFilas() {
        FilaDePuntos filaRoja = new FilaDePuntos(Color.ROJO);
        FilaDePuntos filaAmarilla = new FilaDePuntos(Color.AMARILLO);
        FilaDePuntos filaCeleste = new FilaDePuntos(Color.CELESTE);
        FilaDePuntos filaVioleta = new FilaDePuntos(Color.VIOLETA);
        this.planilla.add(filaRoja);
        this.planilla.add(filaAmarilla);
        this.planilla.add(filaCeleste);
        this.planilla.add(filaVioleta);
    }

    private void inicializarPuntajePorColumna(){
        puntajePorColumna.clear();
        for (int i = 0; i < FilaDePuntos.TAMANIO_FILA; i++) {
            puntajePorColumna.add(0);
        }
    }

    public boolean agregarPuntoAFila(int valor, Color color) {
        for (FilaDePuntos fila : planilla) {
            if (fila.getColorFila() == color) {
                boolean agregado = fila.agregarPunto(valor);
                if (agregado) {
                    int columanIndice = fila.getLargoFila() - 1;
                    calcularColumna(columanIndice);
                    return true;
                }
            }
        }
        return false;
    }

    private void calcularColumna(int columanIndice) {

        ArrayList<Integer> valoresColumna = new ArrayList<>();
        // me fijo si todas las filas tienen un valor en ese indice
        for (FilaDePuntos fila : planilla) {
            if (fila.getLargoFila() > columanIndice) {
                valoresColumna.add(fila.getValorEnIndice(columanIndice));
            } else {
                return;
            }
        }

        Collections.sort(valoresColumna);
        int segundoPuntajeMasBajo = valoresColumna.get(1);
        this.puntajePorColumna.set(columanIndice, segundoPuntajeMasBajo);

    }

    public void marcarPenalizacion() {
        this.penalizacion -= 1;
    }

    public int getPenalizacion() {
        return penalizacion;
    }

    public ArrayList<Integer> getPuntajePorColumna(){
        return this.puntajePorColumna;
    }

    public int getPuntajeTotal(){
        int total = 0;
        for(Integer puntaje : puntajePorColumna){
            total += puntaje;
        }
        total += this.penalizacion;
        return total;
    }

    public boolean isPlanillaLLena(){
        for(FilaDePuntos f: planilla){
            if(!f.isLlena()){
                return false;
            }
        }
        return true;
    }

    public ArrayList<FilaDePuntos> getPlanilla() {
        return planilla;
    }
}
