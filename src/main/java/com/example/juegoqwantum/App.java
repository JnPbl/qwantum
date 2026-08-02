package com.example.juegoqwantum;

import com.example.juegoqwantum.controlador.ControladorConsola;
import com.example.juegoqwantum.model.Juego;
import com.example.juegoqwantum.vista.VistaConsola;

public class App {
    public static void main(String[] args) {
        Juego modelo = new Juego();

        VistaConsola vista = new VistaConsola();

        //ControladorConsola controlador = new ControladorConsola(modelo,vista);

       // controlador.iniciar();
    }
}

