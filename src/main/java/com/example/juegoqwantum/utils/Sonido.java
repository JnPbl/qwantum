package com.example.juegoqwantum.utils;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
import java.util.Map;
import java.net.URL;

public class Sonido {

    private static final Map<String, Media> efectos = new HashMap<>();
    private static MediaPlayer musicPlayer;


    public static void cargarEfecto(String nombre, String path){
        URL url = Sonido.class.getResource(path);
        if (url == null) {
            System.out.println("No se encontró el sonido");
            return;
        }
        efectos.put(nombre, new Media(url.toExternalForm()));
    }

    public static MediaPlayer playEfecto(String nombre) {
        Media media = efectos.get(nombre);
        if (media == null) return null;

        MediaPlayer player = new MediaPlayer(media);
        player.stop();
        player.play();
        return player;
    }

    public static void playMusicaFondo(String path) {
        if (musicPlayer != null) {
            musicPlayer.stop();
        }

        URL url = Sonido.class.getResource(path);
        if (url == null) {
            System.out.println("No se encontró la música: " + path);
            return;
        }

        Media media = new Media(url.toExternalForm());
        musicPlayer = new MediaPlayer(media);
        musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        musicPlayer.play();
    }
}
