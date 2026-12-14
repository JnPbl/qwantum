package com.example.juegoqwantum.cliente;


import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import com.example.juegoqwantum.AppGui;
import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.vista.VistaConsola;
import com.example.juegoqwantum.vista.VistaGui;
import javafx.application.Application;

import javax.swing.*;
import java.util.ArrayList;

public class AppCliente {
   // private static Cliente cliente;

    public static void main(String[] args) {

        ArrayList<String> ips = Util.getIpDisponibles();

        String ip = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la que escuchar� peticiones el cliente", "IP del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                ips.toArray(),
                null
        );

        String port = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que escuchar� peticiones el cliente", "Puerto del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                9999
        );

        String ipServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la corre el servidor", "IP del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                null
        );

        String portServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que corre el servidor", "Puerto del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                8888
        );

        Object[] opciones = {"Interfaz Gráfica", "Consola"};
        int eleccion = JOptionPane.showOptionDialog(
                null,
                "Seleccione la interfaz",
                "Modo de Vista",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        Cliente cliente = new Cliente(ip, Integer.parseInt(port), ipServidor, Integer.parseInt(portServidor));

        try {
            if(eleccion == 0){
                // Modo Grafico
                VistaGui vistaGui = new VistaGui();
                ControladorGui controladorGui =new ControladorGui(vistaGui);

                cliente.iniciar(controladorGui);
                AppGui.setControlador(controladorGui);
                AppGui.lanzar(vistaGui,args);
            }else {
                //modo consola
                VistaConsola vistaConsola = new VistaConsola();
                ControladorGui controlador = new ControladorGui(vistaConsola);

                cliente.iniciar(controlador);
                vistaConsola.iniciar();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
