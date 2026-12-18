package com.example.juegoqwantum.model;

import java.io.Serializable;
import java.util.Random;

public class DadoColor extends Dado implements Serializable {
    private Color colorCara;
    private boolean disponible;

    public DadoColor() {
        super();
        this.disponible = true;

    }


    @Override
    public void tirar() {
        if(this.disponible){
            super.tirar();
            Color[] colores = Color.values();
            Random numeroAleatorio = new Random();
            int indice = numeroAleatorio.nextInt(colores.length);
            this.colorCara = colores[indice];

        }
    }

    @Override
    public int getValorCara(Color color){
        if(this.disponible && this.colorCara == color){
            return this.getValorCara();
        }

        return 0;
    }


    public Color getColorCara() {
        return colorCara;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
