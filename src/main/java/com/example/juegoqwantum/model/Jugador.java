package com.example.juegoqwantum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

public class Jugador implements Serializable {

    private String nombre;
    private PlanillaDePuntos planillaDePuntos;

    public Jugador(String nombre){
        this.nombre = nombre;
        this.planillaDePuntos = new PlanillaDePuntos();
    }

    public boolean agregarPuntoAFila(int valor, Color color){
        return planillaDePuntos.agregarPuntoAFila(valor,color);
    }

    public void agregarPenalizacion(){
        planillaDePuntos.marcarPenalizacion();
    }

    public ArrayList<Integer> getPuntajePorColumna(){
         return  planillaDePuntos.getPuntajePorColumna();
    }

    public PlanillaDePuntos getPlanillaDePuntos() {
        return planillaDePuntos;
    }

    public int getPuntajeTotal(){
        return planillaDePuntos.getPuntajeTotal();
    }

    public boolean isPlanillaLLena(){
        return this.planillaDePuntos.isPlanillaLLena();
    }

    public int getPenalizazacion(){
        return this.planillaDePuntos.getPenalizacion();
    }

    public String getNombre(){
        return nombre;
    }

    @Override
    public String toString() {
        return String.format("%-15s %d pts",nombre,getPuntajeTotal());
    }
}
