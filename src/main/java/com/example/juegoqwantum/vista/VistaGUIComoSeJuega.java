package com.example.juegoqwantum.vista;

import com.example.juegoqwantum.controlador.ControladorGui;
import javafx.fxml.FXML;

public class VistaGUIComoSeJuega {

    ControladorGui controladorGuiComoSeJuega;

    @FXML
    public void onVolver(){
        controladorGuiComoSeJuega.volver();
    }

    public void setControlador(ControladorGui controlador) {
        this.controladorGuiComoSeJuega = controlador;
    }
}
