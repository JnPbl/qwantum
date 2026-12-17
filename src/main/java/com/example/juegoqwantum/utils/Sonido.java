package com.example.juegoqwantum.utils;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
import java.util.Map;
import java.net.URL;

public class Sonido {

    private static final Map<String, Media> efectos = new HashMap<>();
    private static MediaPlayer musicPlayer;
    private static boolean efectosHabilitados = true;
    private static boolean musicaHabilitada = false;
    private static String rutaMusicalActual;
    private static double volumenMusicaFondo = 0.2;


    public static void setEfectosHabilitados(boolean habilitados) {
        efectosHabilitados = habilitados;
    }

    public static void setMusicaHabilitados(boolean habilitados){
        musicaHabilitada = habilitados;
        if(musicPlayer != null){
            if(habilitados){
                musicPlayer.play();
            }else {
                musicPlayer.pause();
            }
        }else if(habilitados && rutaMusicalActual != null){
            playMusicaFondo(rutaMusicalActual);
        }
    }

    public static boolean isEfectosHabilitados() {
        return efectosHabilitados;
    }

    public static void cargarEfecto(String nombre, String path){
        URL url = Sonido.class.getResource(path);
        if (url == null) {
            System.out.println("No se encontró el sonido");
            return;
        }
        efectos.put(nombre, new Media(url.toExternalForm()));
    }

    public static MediaPlayer playEfecto(String nombre) {
        if (!efectosHabilitados) {
            return null;
        }
        Media media = efectos.get(nombre);
        if (media == null) return null;

        MediaPlayer player = new MediaPlayer(media);
        player.stop();
        player.play();
        return player;
    }

    public static void playMusicaFondo(String path) {
        rutaMusicalActual = path;
        if (!musicaHabilitada) {
            return ;
        }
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
        musicPlayer.setVolume(volumenMusicaFondo);
        musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        musicPlayer.play();
    }

    public static void setVolumenMusicaFondo(double volumen){
        volumenMusicaFondo= volumen;
        if(musicPlayer != null){
            musicPlayer.setVolume((volumenMusicaFondo));
        }
    }
}
