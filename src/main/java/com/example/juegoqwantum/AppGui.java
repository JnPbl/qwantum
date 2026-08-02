package com.example.juegoqwantum;


import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.utils.Paths;
import com.example.juegoqwantum.utils.Sonido;
import com.example.juegoqwantum.vista.VistaGUIComoSeJuega;
import com.example.juegoqwantum.vista.VistaGUIConfig;
import com.example.juegoqwantum.vista.VistaGui;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppGui extends Application {

    public static AppGui appGui;
    private Stage stageWindows;

    private static ControladorGui controlador;

    public static void setControlador(ControladorGui controladorPrincipal) {
        controlador = controladorPrincipal;
    }




    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
       /*
        vista.setControlador(controlador);

        FXMLLoader fxmlLoader = new FXMLLoader(AppGui.class.getResource("main-view.fxml"));
        fxmlLoader.setController(vista);

        Scene scene = new Scene(fxmlLoader.load(), 850, 680);

        stage.setTitle("QWANTUM");
        stage.setScene(scene);
        stage.show();*/

        //------agregue esto---------
        Sonido.cargarEfecto("tirarDados", "/com/example/juegoqwantum/sonidos/dados_tirados.mp3");
        Sonido.cargarEfecto("penalizar", "/com/example/juegoqwantum/sonidos/penalizacion.mp3");
        Sonido.cargarEfecto("finDeJuego", "/com/example/juegoqwantum/sonidos/finDeJuego.mp3");
        Sonido.cargarEfecto("elegirColor", "/com/example/juegoqwantum/sonidos/elegircolor.mp3");
        Sonido.cargarEfecto("pasar", "/com/example/juegoqwantum/sonidos/pasar.mp3");

        //Sonido.playMusicaFondo("/com/example/juegoqwantum/sonidos/musicaFondo.mp3");

        appGui = this;
        stageWindows = stage;

        setScene(Paths.CONFIG);
    }


    public void setScene(String path) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(AppGui.class.getResource(path));

            if (path.equals(Paths.CONFIG)) {
                VistaGUIConfig vista = new VistaGUIConfig();
                vista.setControlador(controlador);
                controlador.setVistaConfig(vista);

                fxmlLoader.setController(vista);

            }else if (path.equals(Paths.JUEGO)) {
                VistaGui vista = new VistaGui();
                vista.setControlador(controlador);

                controlador.setVistaJuego(vista);
                fxmlLoader.setController(vista);

            }else if (path.equals(Paths.COMOJUEGO)) {
                VistaGUIComoSeJuega vista = new VistaGUIComoSeJuega();
                vista.setControlador(controlador);
                controlador.setVistaReglas(vista);
                fxmlLoader.setController(vista);
            }


                Scene scene = new Scene(fxmlLoader.load(), 850, 680);
                stageWindows.setTitle("QWANTUM");
                stageWindows.setScene(scene);
                stageWindows.show();

            } catch (Exception e) {

                e.printStackTrace();
            }

    }
}

