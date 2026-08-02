package com.example.juegoqwantum.cliente;


import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import com.example.juegoqwantum.AppGui;
import com.example.juegoqwantum.controlador.ControladorGui;
import javafx.application.Application;

import javax.swing.*;
import java.util.ArrayList;

public class AppCliente {
    private static Cliente cliente;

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

        try {

            cliente = new Cliente(ip, Integer.parseInt(port), ipServidor, Integer.parseInt(portServidor));
            ControladorGui controlador = new ControladorGui();
            cliente.iniciar(controlador);
            AppGui.setControlador(controlador);
            Application.launch(AppGui.class, args);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
