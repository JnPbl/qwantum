package com.example.juegoqwantum;


import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.utils.Sonido;
import com.example.juegoqwantum.vista.VistaGui;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AppGui extends Application {

    static VistaGui manejadorVista;
    private static ControladorGui controlador;
    public static void setControlador(ControladorGui controladorPrincipal) {
        controlador = controladorPrincipal;
    }

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {


        //------sonido para los botones---------
        Sonido.cargarEfecto("tirarDados", "/com/example/juegoqwantum/sonidos/dados_tirados.mp3");
        Sonido.cargarEfecto("penalizar", "/com/example/juegoqwantum/sonidos/penalizacion.mp3");
        Sonido.cargarEfecto("finDeJuego", "/com/example/juegoqwantum/sonidos/finDeJuego.mp3");
        Sonido.cargarEfecto("elegirColor", "/com/example/juegoqwantum/sonidos/elegircolor.mp3");
        Sonido.cargarEfecto("pasar", "/com/example/juegoqwantum/sonidos/pasar.mp3");

        //Sonido.playMusicaFondo("/com/example/juegoqwantum/sonidos/musicaFondo.mp3");

        //Levanta el archivo FXML y lo convierte en una escena
        FXMLLoader fxmlLoader = new FXMLLoader(AppGui.class.getResource("/com/example/juegoqwantum/main-view.fxml"));
        // Recuerden que lo que JavaFX llama controlador es una clase de Java que contiene el código
        // manejador de los eventos y los métodos necesarios para manejar la escena.
        System.out.println(AppGui.manejadorVista);
        fxmlLoader.setController(AppGui.manejadorVista);
        Scene scene = new Scene(fxmlLoader.load(), 850, 680);

        // Configuración básica del escenario y le asignamos la escena
        stage.setTitle("QWANTUM");
        stage.setScene(scene);

        // Aprovechamos y solicitamos el estado actual del servidor
        controlador.iniciar();

        stage.show();

    }


    public static void lanzar(VistaGui manejadorVista, String[] args) {
        // 1. Asignamos el objeto a nuestro campo estático
        AppGui.manejadorVista = manejadorVista;

        // 2. Llamamos al método launch() estático de JavaFX
        launch(args);
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        if (controlador != null) {
            try {
                // Le decimos a RMI que deje de exportar este objeto.
                // Esto liberará el hilo de escucha.
                UnicastRemoteObject.unexportObject(controlador, true);
                System.out.println("Controlador des-exportado del registro RMI.");
            } catch (RemoteException e) {
                System.err.println("Error al des-exportar el controlador: " + e.getMessage());
            }
        }
        System.exit(0); // un seguro extra de que termina la app
    }
}

