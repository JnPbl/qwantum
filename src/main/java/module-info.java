module com.example.juegoqwantum {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.desktop;
    requires LibreriaRMIMVC;
    requires java.rmi;
    requires jdk.jfr;


    opens com.example.juegoqwantum.vista to javafx.fxml;
    exports com.example.juegoqwantum.model to java.rmi, LibreriaRMIMVC;
    opens com.example.juegoqwantum.model to java.rmi, LibreriaRMIMVC;
    exports com.example.juegoqwantum;
}