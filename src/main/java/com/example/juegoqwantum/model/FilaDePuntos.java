package com.example.juegoqwantum.model;

import java.io.Serializable;
import java.util.ArrayList;

public class FilaDePuntos implements Serializable {

    public static final int TAMANIO_FILA = 6;
    private final int CORTE = 4;

    private ArrayList<Integer> fila;
    private Color colorFila;
    private boolean isllena;

    public FilaDePuntos(Color color) {
        this.fila = new ArrayList<>();
        this.colorFila = color;
        this.isllena = false;
    }

    public void vaciarFila(){
        fila.clear();
    }


    public boolean agregarPunto(int valor) {
        if (isllena) {
            return false;
        }

        if (fila.isEmpty()) {
            fila.add(valor);
            return true;
        }

        int valorAnterior = fila.get(fila.size() - 1);

        if (fila.size() < CORTE && valorAnterior < valor) {
            fila.add(valor);
        } else if (fila.size() >= CORTE && fila.size() < TAMANIO_FILA && valorAnterior > valor) {
            fila.add(valor);
        } else {
            return false;
        }

        if (fila.size() == TAMANIO_FILA) {
            this.isllena = true;
        }

        return true;
    }

    public boolean isLlena() {
        return isllena;
    }

    public Color getColorFila() {
        return colorFila;
    }

    public ArrayList<Integer> getFila() {
        return fila;
    }

    public int getLargoFila(){
        return this.fila.size();
    }

    public int getValorEnIndice(int indice){
        return this.fila.get(indice);
    }
}
