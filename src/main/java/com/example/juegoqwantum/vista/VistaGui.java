package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.controlador.ControladorGui;
import com.example.juegoqwantum.model.Dado;
import com.example.juegoqwantum.model.DadoColor;
import com.example.juegoqwantum.model.FilaDePuntos;
import com.example.juegoqwantum.model.Jugador;
import com.example.juegoqwantum.utils.Sonido;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;


import java.net.URL;
import java.rmi.RemoteException;
import java.util.*;

public class VistaGui {

    ControladorGui controlador;

    //---- label de borderPane botton -----------

    @FXML
    private Label mensaje;

    //---- label de borderPane top -----------

    @FXML
    private Label lbJugador;
    @FXML
    private Label lbTiradas;
    @FXML
    private Label lbPenalizar;


    //---- label de borderPane left ( PLANILLA ) -----------

    @FXML
    private Label lbVioleta1,lbVioleta2,lbVioleta3,lbVioleta4,lbVioleta5,lbVioleta6;

    @FXML
    private Label lbCeleste1,lbCeleste2,lbCeleste3,lbCeleste4,lbCeleste5,lbCeleste6;

    @FXML
    private Label lbRojo1,lbRojo2,lbRojo3,lbRojo4,lbRojo5,lbRojo6;

    @FXML
    private Label lbAmarillo1,lbAmarillo2,lbAmarillo3,lbAmarillo4,lbAmarillo5,lbAmarillo6;

    @FXML
    private Label lbTotalColumna1,lbTotalColumna2,lbTotalColumna3,lbTotalColumna4,lbTotalColumna5,lbTotalColumna6;


    //---- label de borderPane center ( GRIDPANE ) -----------

    @FXML
    private Label lbDadoComun;

    @FXML
    private Label lbDadoColor1,lbDadoColor2,lbDadoColor3,lbDadoColor4,lbDadoColor5,lbDadoColor6;
    @FXML
    private Rectangle recDadoComun,rectDadoColor1,rectDadoColor2,rectDadoColor3,rectDadoColor4,rectDadoColor5,rectDadoColor6;

    @FXML
    private StackPane spDadoComun,spDadoColor1,spDadoColor2,spDadoColor3,spDadoColor4,spDadoColor5,spDadoColor6 ;

    @FXML
    private GridPane gridPaneDados;


    //---- buttons de borderPane right -----------

    @FXML
    private Button btnPasar,btnTirarTodosLosDados,btnTirarDadosElegidos,btnPenalizar ;

    @FXML MenuButton btnElegirColor;




    private Label[] labelsDados;
    private Rectangle[] rectangles;
    private Label[] filaVioleta;
    private Label[] filaCeleste;
    private Label[] filaRojo;
    private Label[] filaAmarillo;
    private Map<com.example.juegoqwantum.model.Color,Label[]> mapaFilas;
    private  Label[] totalColumna;
    private Set<StackPane> dadosSeleccionados;
    private Map<StackPane, Integer> indicePorDado;
    private StackPane[] spDados;



    @FXML
    public void initialize() {
        labelsDados = new Label[]{lbDadoComun, lbDadoColor1, lbDadoColor2, lbDadoColor3, lbDadoColor4, lbDadoColor5, lbDadoColor6};
        rectangles = new Rectangle[]{recDadoComun,rectDadoColor1,rectDadoColor2,rectDadoColor3,rectDadoColor4,rectDadoColor5,rectDadoColor6};
        filaVioleta = new Label[]{lbVioleta1,lbVioleta2,lbVioleta3,lbVioleta4,lbVioleta5,lbVioleta6};
        filaAmarillo = new Label[]{lbAmarillo1,lbAmarillo2,lbAmarillo3,lbAmarillo4,lbAmarillo5,lbAmarillo6};
        filaRojo = new Label[]{lbRojo1,lbRojo2,lbRojo3,lbRojo4,lbRojo5,lbRojo6};
        filaCeleste = new Label[]{lbCeleste1,lbCeleste2,lbCeleste3,lbCeleste4,lbCeleste5,lbCeleste6};
        totalColumna = new Label[]{lbTotalColumna1,lbTotalColumna2,lbTotalColumna3,lbTotalColumna4,lbTotalColumna5,lbTotalColumna6};
        spDados = new StackPane[]{spDadoComun,spDadoColor1,spDadoColor2,spDadoColor3,spDadoColor4,spDadoColor5,spDadoColor6 };

        mapaFilas = new HashMap<>();
        mapaFilas.put(com.example.juegoqwantum.model.Color.CELESTE,filaCeleste);
        mapaFilas.put(com.example.juegoqwantum.model.Color.AMARILLO,filaAmarillo);
        mapaFilas.put(com.example.juegoqwantum.model.Color.VIOLETA,filaVioleta);
        mapaFilas.put(com.example.juegoqwantum.model.Color.ROJO,filaRojo);

        dadosSeleccionados = new HashSet<>();
        indicePorDado = new HashMap<>();
        indicePorDado.put(spDadoComun, 0);
        indicePorDado.put(spDadoColor1, 1);
        indicePorDado.put(spDadoColor2, 2);
        indicePorDado.put(spDadoColor3, 3);
        indicePorDado.put(spDadoColor4, 4);
        indicePorDado.put(spDadoColor5, 5);
        indicePorDado.put(spDadoColor6, 6);
    }

    public void setControlador(ControladorGui controlador) {
        this.controlador = controlador;
    }

    public void mostrarMensaje(String mensaje) {
        this.mensaje.setText(mensaje);
    }

    @FXML
    public void tirarTodoLosDados() {
        limpiarSeleccionDadosStyle();
        MediaPlayer media = Sonido.playEfecto("tirarDados");
        if (media != null){
            media.setOnEndOfMedia(()-> {
                Platform.runLater(() -> {
                try {
                    this.controlador.tirarDados();
                } catch (RemoteException e) {

                    throw new RuntimeException(e);
                }
            });
            });
        }else{
            try { this.controlador.tirarDados();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void tirarDadosElegidos() {

        if(dadosSeleccionados.isEmpty()){
            mostrarMensaje("Debe elegir por lo menos 1 dado para tirar");
            return;
        }

        List<Integer> indices = new ArrayList<>();
        for (StackPane dado : dadosSeleccionados) {
            indices.add(indicePorDado.get(dado));

        }

        limpiarSeleccionDadosStyle();
        MediaPlayer media = Sonido.playEfecto("tirarDados");
        if (media != null){
            media.setOnEndOfMedia(()-> {
                Platform.runLater(() -> {
                    try {
                        this.controlador.tirarDadosElegidos(indices);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                });
            });
        }else{
            try { this.controlador.tirarDados();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }

    }

    @FXML
    public void penalizar() throws RemoteException {
        this.controlador.penalizar();
        Sonido.playEfecto("penalizar");
    }

    @FXML
    public void elegirRojo() {
        try{
            Sonido.playEfecto("elegirColor");
            this.controlador.elegirColor(0);
        } catch (RemoteException e) {
            mostrarMensaje("Error de red al elegir color.");
        }

    }

    @FXML
    public void elegirAmarillo() {
        try{
            Sonido.playEfecto("elegirColor");
            this.controlador.elegirColor(1);

        } catch (RemoteException e) {
            mostrarMensaje("Error de red al elegir color.");
        }
    }

    @FXML
    public void elegirCeleste() {
        try{
            Sonido.playEfecto("elegirColor");
            this.controlador.elegirColor(2);

        }catch (RemoteException e){
            mostrarMensaje("Error de red al elegir color.");
        }
    }

    @FXML
    public void elegirVioleta(){
        try {
            Sonido.playEfecto("elegirColor");
            this.controlador.elegirColor(3);

        } catch (RemoteException e) {
            mostrarMensaje("Error de red al elegir color.");
        }
    }



    @FXML
    public void jugadorDijoQueNo()  {
        try {
            this.controlador.pasar();
            Sonido.playEfecto("pasar");
        }catch (RemoteException e){
            mostrarMensaje("Error de red al pasar el turno.");
        }
    }

    @FXML
    public void onDadoSeleccionado(MouseEvent event){
        StackPane dadoSeleccionado = (StackPane) event.getSource();
        agregarSeleccion(dadoSeleccionado);
    }

    private void limpiarSeleccionDadosStyle(){
        for (StackPane sp : spDados) {
            sp.getStyleClass().remove("dado-seleccionado");
        }
        dadosSeleccionados.clear();
    }

    public void ocultarVistaButton(boolean estado){
        this.btnPasar.setVisible(estado);
    }

    public void inhabilitarButones(boolean estado){
        this.btnTirarTodosLosDados.setDisable(estado);
        this.btnPenalizar.setDisable(estado);
        this.btnTirarDadosElegidos.setDisable(estado);
        this.btnElegirColor.setDisable(estado);
    }

    public void habilitarButtonColor(boolean estado){
        this.btnElegirColor.setDisable(estado);
    }

    private void agregarSeleccion(StackPane dado) {
        if(dadosSeleccionados.contains(dado)){
           dadosSeleccionados.remove(dado);
           dado.getStyleClass().remove("dado-seleccionado");
        }else{
            dadosSeleccionados.add(dado);
            dado.getStyleClass().add("dado-seleccionado");
        }
    }

    public void actualizarDados(ArrayList<Dado> dados) {
        if (dados.size() != labelsDados.length) {
            System.err.println("Error: El número de dados no coincide.");
            return;
        }

        gridPaneDados.setVisible(true);

        Label label = labelsDados[0];
        label.setText(String.valueOf(dados.get(0).getValorCara()));

        for (int i = 1; i < dados.size(); i++) {
            DadoColor dadoActual = (DadoColor) dados.get(i);
            StackPane stackPaneActual = spDados[i];

            if(dadoActual.isDisponible()){
                stackPaneActual.setVisible(true);
                Label labelActual = labelsDados[i];
                Rectangle rectangleActual = rectangles[i];


                String colorDadoActual = dadoActual.getColorCara().getColor();
                Color colorJFX = Color.web(colorDadoActual);

                labelActual.setText(String.valueOf(dadoActual.getValorCara()));
                labelActual.setTextFill(colorJFX);

                rectangleActual.setFill(colorJFX);
            }else {
                stackPaneActual.setVisible(false);
            }

        }
    }

    // muestra los puntos de la planilla del jugador en los labels
    public void actualizarPlanilla(ArrayList<FilaDePuntos> planillaJugadorActual){

        limpiarPLanillaLabel();

        for (FilaDePuntos fila: planillaJugadorActual){
            com.example.juegoqwantum.model.Color colorFila = fila.getColorFila();

            Label[] labelActualFila = mapaFilas.get(colorFila);

            ArrayList<Integer> valoresDeLaFila = fila.getFila();

            for (int i = 0; i < valoresDeLaFila.size(); i++) {
                Integer valor = valoresDeLaFila.get(i);

                labelActualFila[i].setText(valor.toString());
            }
        }

    }

    private void limpiarPLanillaLabel(){
        for ( Label[] filas : mapaFilas.values()){
            for (Label label : filas){
                label.setText("0");
            }
        }
    }

    public void actualizarPuntajePorColumna(ArrayList<Integer> puntajePorColumna){
        for (int i = 0; i < puntajePorColumna.size(); i++) {
            Integer valor = puntajePorColumna.get(i);
            totalColumna[i].setText(valor.toString());
        }
    }

    public void actualizarPenalizacion(int penalizazacion) {
        this.lbPenalizar.setText("PENALIZACION: " + penalizazacion);
    }

    public void actualizarJugador(String nombre) {
        this.lbJugador.setText("TURNO : " + nombre);
        this.gridPaneDados.setVisible(false);
    }

    public void actualizarTiradas(int cantidadDeTiradas) {
        this.lbTiradas.setText("TIRADAS : " + cantidadDeTiradas + "/2");
    }

    public void mostrarFinDeJuego(ArrayList<Jugador> jugadores, ArrayList<Jugador> ganador) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        DialogPane dialogPane = alert.getDialogPane();

        dialogPane.getStylesheets().add(
                getClass().getResource("/com/example/juegoqwantum/estilos/estilo.css").toExternalForm()
        );

        alert.setTitle("Fin del juego");

        StringBuilder contenido = new StringBuilder();

        contenido.append("RESULTADOS FINALES\n\n");

        for (Jugador j : jugadores) {
            contenido.append(j.getNombre())
                    .append(" | Puntaje: ")
                    .append(j.getPuntajeTotal())
                    .append("\n");
        }

        contenido.append("\n");

        if (ganador.size() > 1) {
            alert.setHeaderText("EMPATE");
            contenido.append("Ganadores:\n");

            for (Jugador j : ganador) {
                contenido.append("- ")
                        .append(j.getNombre())
                        .append("\n");
            }
        } else {
            alert.setHeaderText("Tenemos un GANADOR !!");
            contenido.append("Ganador:\n")
                    .append(ganador.get(0).getNombre());
        }

        alert.setContentText(contenido.toString());

        ButtonType btnAceptar = new ButtonType("ACEPTAR");


        alert.getButtonTypes().setAll(btnAceptar);

        alert.showAndWait();
                try {
                    volverAjugar();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }


    }

    private void volverAjugar() throws RemoteException {
        this.controlador.volverAJugar();
    }
}
