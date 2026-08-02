package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.model.Jugador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class VistaGUIConfig {

    ControladorGui controladorGUIConfig;

    @FXML
    private ListView<Jugador> listaGanadores;

    @FXML
    private ListView<String> listaJugadoresEnEspera;

    @FXML
    private TextField etNomnreJugador;

    @FXML
    private Button btnComenzar, btnAgregar;

    @FXML
    public void onAgregarJugador() throws RemoteException {
        String nombre = etNomnreJugador.getText();

        if (nombre.isEmpty()) {
            etNomnreJugador.requestFocus();
            return;
        }

        controladorGUIConfig.agregarJugador(nombre.toUpperCase());
        etNomnreJugador.clear();
        etNomnreJugador.requestFocus();
        bloquearButonAgregarJugador(true);
    }

    public void mostrarRanking() {
        try {
            if (controladorGUIConfig != null) {
                ArrayList<Jugador> ganadores = controladorGUIConfig.cargar();
                listaGanadores.getItems().addAll(ganadores);

            }
        } catch (RuntimeException | RemoteException e) {
            System.err.println("No se pudo cargar el ranking remoto.");
        }
    }

    @FXML
    public void initialize() {
        mostrarRanking();
    }

    @FXML
    public void onComenzarJuego() throws RemoteException {
        controladorGUIConfig.comenzarJuego();
    }

    @FXML
    public void onComoSeJuega() {
        controladorGUIConfig.comoSeJuega();
    }

    public void actualizarJugadores(ArrayList<Jugador> jugadores) {
        listaJugadoresEnEspera.getItems().clear();

        for (int i = 0; i < jugadores.size(); i++) {
            listaJugadoresEnEspera.getItems().add((i+1) + " - " + jugadores.get(i).getNombre());
        }
    }

    public void bloquearButonAgregarJugador(boolean estado) {
        btnAgregar.setDisable(estado);
        etNomnreJugador.setDisable(estado);
    }

    public void inhabilitarButonComenzar(boolean estado) {
        btnComenzar.setDisable(estado);
    }

    public void setControlador(ControladorGui controlador) {
        this.controladorGUIConfig = controlador;
    }
}
