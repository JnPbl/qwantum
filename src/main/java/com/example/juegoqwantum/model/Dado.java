package com.example.juegoqwantum.model;

import java.io.Serializable;
import java.util.Random;

public class Dado implements Serializable {

    private int valorCara;
    private Random numeroAleatorio;

    public Dado() {
        this.numeroAleatorio = new Random();
    }

    public void tirar() {
        this.valorCara = numeroAleatorio.nextInt(6) + 1;
    }

    public int getValorCara() {
        return valorCara;
    }

    public int getValorCara(Color color){
        return this.getValorCara();
    }
}
