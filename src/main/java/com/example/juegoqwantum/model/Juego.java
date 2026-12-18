package com.example.juegoqwantum.model;

import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.io.*;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Juego extends ObservableRemoto implements Serializable, IJuego {
    private final int NUMERO_MAX_PENALIZACIONES = -2;
    private final int CANT_DADOS_COLORES = 6;
    private final int CANT_DADOS_COMUN = 1;
    private final int CANT_DADOS_TOTALES;

    private ArrayList<Jugador> jugadores;
    private ArrayList<Jugador> jugadoresQuePuedenElegir;
    private ArrayList<Jugador> jugadoresListos;
    private ArrayList<Dado> dados;
    private int cantidadDeTiradas;
    private int jugadorActual;
    private Jugador jugadorConsultado;
    private Eventos estadoActual;
    private boolean reinicioRealizado = false;
    private Set<String> jugadoresQueConfirmaronResultados = new HashSet<>();


    public Juego() {
        this.jugadores = new ArrayList<>();
        this.jugadoresQuePuedenElegir = new ArrayList<>();
        this.jugadoresListos = new ArrayList<>();
        this.CANT_DADOS_TOTALES = CANT_DADOS_COLORES + CANT_DADOS_COMUN;
        this.dados = new ArrayList<>(CANT_DADOS_TOTALES);
        agregarDados();
        this.estadoActual = Eventos.JUEGO_CONFIG;
        this.cantidadDeTiradas = 0;
        this.jugadorActual = 0;
    }

    public void sets() {

    }

    @Override
    public void comenzarJuego(String nombreJugador) throws RemoteException {

        Jugador jugador = buscarJugador(nombreJugador);

        if (jugador == null) {
            return;
        }

        if (!jugadoresListos.contains(jugador)) {
            jugadoresListos.add(jugador);
        }

        if (jugadores.size() >= 2 && jugadoresListos.size() == jugadores.size()) {
            iniciarJuego();
        }else {
            notificarObservadores(Eventos.JUGADORES_LISTOS);
        }
    }

    @Override
    public void iniciarJuego() throws RemoteException {
        reinicioRealizado = false;
        this.estadoActual = Eventos.JUEGO_INICIADO;
        notificarObservadores(this.estadoActual);
    }

    @Override
    public synchronized void reiniciarJuego() throws RemoteException {
        if (reinicioRealizado) {
            return;
        }

        reinicioRealizado = true;
        this.cantidadDeTiradas = 0;
        this.jugadorActual = 0;
        for (Jugador j : jugadores) {
            j.getPlanillaDePuntos().reiniciarPlanilla();

        }
        jugadores.clear();

        for (Dado d : dados) {
            if (d instanceof DadoColor) {
                ((DadoColor) d).setDisponible(true);
            }
        }
        jugadoresQuePuedenElegir.clear();
        jugadorConsultado = null;
        jugadoresListos.clear();

        jugadoresQueConfirmaronResultados.clear();
    }

    public void confirmarResultados(String nombreJugador) throws RemoteException {

        boolean debeNotificarReinicio = false;

        synchronized (this) {

            if (reinicioRealizado) {
                return;
            }

            jugadoresQueConfirmaronResultados.add(nombreJugador);

            if (jugadoresQueConfirmaronResultados.size() == jugadores.size()) {

                reiniciarJuego();

                debeNotificarReinicio = true;
            }
        }

        if (debeNotificarReinicio) {
            notificarObservadores(Eventos.JUEGO_REINICIADO);
        }
    }

    @Override
    public void salirDelJuego(String nombre)throws RemoteException{
        Jugador j = buscarJugador(nombre);
        jugadores.remove(j);
    }

    @Override
    public void agregarJugador(String nombre) throws RemoteException {
        Jugador nuevoJugador = new Jugador(nombre);
        this.jugadores.add(nuevoJugador);
        notificarObservadores(Eventos.JUEGO_CONFIG);
    }

    private void agregarDados() {
        this.dados.add(new Dado());
        for (int i = 0; i < CANT_DADOS_COLORES; i++) {
            this.dados.add(new DadoColor());
        }
    }

    @Override
    public boolean tirarTodosLosDados() throws RemoteException {
        if (cantidadDeTiradas < 2) {
            for (Dado dado : dados) {
                dado.tirar();
            }
            ordenarPorColores();
            this.cantidadDeTiradas++;
            this.estadoActual = Eventos.DADOS_TIRADOS;
            notificarObservadores(this.estadoActual);
            return true;
        }
        return false;
    }

    @Override
    public void tirarDadosSeleccionados(List<Integer> indices) throws RemoteException {
        if (cantidadDeTiradas < 2) {
            for (Integer i : indices) {
                dados.get(i).tirar();
            }

            ordenarPorColores();
            this.cantidadDeTiradas++;
            this.estadoActual = Eventos.DADOS_TIRADOS;
            notificarObservadores(this.estadoActual);
        }
    }

    private void ordenarPorColores() {
        Dado dadoComun = dados.get(0);
        List<DadoColor> dadosDeColor = new ArrayList<>();

        for (int i = 1; i < dados.size(); i++) {
            dadosDeColor.add((DadoColor) dados.get(i));
        }
        Comparator<DadoColor> comparador = Comparator.comparing(DadoColor::getColorCara);
        Collections.sort(dadosDeColor, comparador);

        dados.clear();
        dados.add(dadoComun);
        dados.addAll(dadosDeColor);
    }

    @Override
    public boolean elegirColor(int color, String nombreJugador) throws RemoteException {
        Jugador jugador = buscarJugador(nombreJugador);
        if (getJugadorActual().getNombre().equals(nombreJugador)) {
            return elegirCombinacionAJugadorActual(color);
        } else if (jugadoresQuePuedenElegir.contains(jugador)) {
            return elegirCOombinacionAJugadorNoActivo(jugador, color);
        }
        return false;
    }

    private Jugador buscarJugador(String nombre) {
        for (Jugador j : jugadores) {
            if (j.getNombre().equals(nombre)) {
                return j;
            }
        }

        return null;
    }


    @Override
    public boolean elegirCombinacionAJugadorActual(int color) throws RemoteException {
        Color colorElegido = Color.values()[color];

        if (!hayDadoDisponibleDelColor(colorElegido)) {
            return false;
        }

        int sumaTotalDeCaras = 0;
        for (Dado dado : dados) {
            sumaTotalDeCaras += dado.getValorCara(colorElegido);
        }

        boolean resultado = getJugadorActual().agregarPuntoAFila(sumaTotalDeCaras, colorElegido);
        if (resultado) {
            if (verificarFinDeJuego()) {
                registrarNuevoGanador(getGanador());
                this.estadoActual = Eventos.JUEGO_FINALIZADO;
            } else {
                sacarDadosDelColorElegido(colorElegido);
                jugadoresQuePuedenElegir.clear();
                jugadoresQuePuedenElegir.addAll(getJugadoresNoActivos());
                jugadorConsultado = jugadoresQuePuedenElegir.get(0);
                this.estadoActual = Eventos.JUGADA_ELEGIDA;
            }
            notificarObservadores(this.estadoActual);
        }

        return resultado;
    }

    private void sacarDadosDelColorElegido(Color colorElegido) {
        for (Dado d : dados) {
            if (d instanceof DadoColor) {
                DadoColor dadoColor = (DadoColor) d;
                if (dadoColor.getColorCara() == colorElegido) {
                    dadoColor.setDisponible(false);
                }
            }
        }

    }

    private boolean hayDadoDisponibleDelColor(Color color) {
        for (Dado dado : dados) {
            if (dado instanceof DadoColor) {
                DadoColor dadoColor = (DadoColor) dado;

                if (dadoColor.getColorCara() == color) {
                    return dadoColor.isDisponible();
                }
            }
        }

        return true;
    }

    private boolean verificarFinDeJuego() {
        for (Jugador j : jugadores) {
            if (j.isPlanillaLLena() || j.getPenalizazacion() == NUMERO_MAX_PENALIZACIONES) {

                return true;
            }
        }
        return false;
    }

    @Override
    public boolean elegirCOombinacionAJugadorNoActivo(Jugador jugador, int color) throws RemoteException {
        Color colorElegido = Color.values()[color];

        if (!hayDadoDisponibleDelColor(colorElegido)) {
            return false;
        }

        int sumaTotalDeCaras = 0;
        for (Dado dado : dados) {
            sumaTotalDeCaras += dado.getValorCara(colorElegido);
        }

        boolean resultado = jugador.agregarPuntoAFila(sumaTotalDeCaras, colorElegido);
        if (resultado) {
            if (verificarFinDeJuego()) {
                registrarNuevoGanador(getGanador());
                this.estadoActual = Eventos.JUEGO_FINALIZADO;
                notificarObservadores(this.estadoActual);
            } else {
                sacarDadosDelColorElegido(colorElegido);
                jugadoresQuePuedenElegir.remove(jugador);
                if (jugadoresQuePuedenElegir.isEmpty()) {
                    cambiarASiguienteJugador();
                } else {
                    jugadorConsultado = jugadoresQuePuedenElegir.get(0);
                    this.estadoActual = Eventos.JUGADA_ELEGIDA;
                    notificarObservadores(this.estadoActual);
                }
            }
        }

        return resultado;
    }

    @Override
    public void pasar(String nombreJugador) throws RemoteException {
        Jugador jugador = buscarJugador(nombreJugador);
        jugadoresQuePuedenElegir.remove(jugador);
        if (jugadoresQuePuedenElegir.isEmpty()) {
            cambiarASiguienteJugador();
        } else {
            jugadorConsultado = jugadoresQuePuedenElegir.get(0);
            estadoActual = Eventos.JUGADA_ELEGIDA;
            notificarObservadores(estadoActual);
        }
    }

    @Override
    public void cambiarASiguienteJugador() throws RemoteException {
        int totalJugadores = jugadores.size();
        this.jugadorActual = (this.jugadorActual + 1) % totalJugadores;
        this.cantidadDeTiradas = 0;
        this.estadoActual = Eventos.JUEGO_INICIADO;
        for (Dado d : dados) {
            if (d instanceof DadoColor) {
                ((DadoColor) d).setDisponible(true);
            }
        }
        notificarObservadores(this.estadoActual);
    }

    @Override
    public void agregarPenalizacion() throws RemoteException {
        getJugadorActual().agregarPenalizacion();
        if (verificarFinDeJuego()) {
            registrarNuevoGanador(getGanador());
            this.estadoActual = Eventos.JUEGO_FINALIZADO;
            notificarObservadores(this.estadoActual);
        } else {
            jugadoresQuePuedenElegir.clear();
            jugadoresQuePuedenElegir.addAll(getJugadoresNoActivos());
            if (jugadoresQuePuedenElegir.isEmpty()) {
                cambiarASiguienteJugador();
            } else {
                jugadorConsultado = jugadoresQuePuedenElegir.get(0);
                this.estadoActual = Eventos.JUGADA_ELEGIDA;
                notificarObservadores(this.estadoActual);
            }
        }
    }

    @Override
    public ArrayList<Jugador> getJugadoresNoActivos() throws RemoteException {
        ArrayList<Jugador> noActivos = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (j != getJugadorActual()) {
                noActivos.add(j);
            }
        }
        return noActivos;
    }

    @Override
    public ArrayList<Dado> getDados() throws RemoteException {
        return dados;
    }

    @Override
    public int getCantidadDeTiradas() throws RemoteException {
        return cantidadDeTiradas;
    }

    @Override
    public Jugador getJugadorActual() throws RemoteException {
        return this.jugadores.get(this.jugadorActual);
    }

    @Override
    public Eventos getEstadoActual() throws RemoteException {
        return estadoActual;
    }

    @Override
    public ArrayList<Jugador> getJugadores() throws RemoteException {
        return jugadores;
    }

    @Override
    public ArrayList<Jugador> getJugadoresQuePuedenElegir() throws RemoteException {
        return jugadoresQuePuedenElegir;
    }

    @Override
    public int getCantidadJugadores() throws RemoteException {
        return jugadores.size();
    }

    @Override
    public PlanillaDePuntos getPlanillaJugador(String nombreJugador) throws RemoteException {
        Jugador jugador = buscarJugador(nombreJugador);

        return jugador.getPlanillaDePuntos();
    }

    @Override
    public int getPenalizacion(String nombreJugador) throws RemoteException {
        Jugador jugador = buscarJugador(nombreJugador);
        return jugador.getPenalizazacion();
    }

    @Override
    public ArrayList<Integer> getPuntajePorColumna(String nombreJugador) throws RemoteException {
        Jugador jugador = buscarJugador(nombreJugador);
        return jugador.getPuntajePorColumna();
    }

    @Override
    public Jugador getJugadorConsultado()throws RemoteException {
        return jugadorConsultado;
    }

    @Override
    public PlanillaDePuntos getPlanilla(Jugador j) throws RemoteException {
        return j.getPlanillaDePuntos();
    }

    @Override
    public ArrayList<Jugador> getGanador() throws RemoteException {
        int mayorPuntaje = 0;
        ArrayList<Jugador> ganadores = new ArrayList<>();
        int puntajeJugador;
        for (Jugador j : jugadores) {
            puntajeJugador = j.getPuntajeTotal();
            if (mayorPuntaje < puntajeJugador) {
                mayorPuntaje = puntajeJugador;
                ganadores.clear();
                ganadores.add(j);
            } else if (puntajeJugador == mayorPuntaje) {
                ganadores.add(j);
            }
        }

        return ganadores;
    }

    private void registrarNuevoGanador(ArrayList<Jugador> ganadores) throws RemoteException {
        ArrayList<Jugador> listaActualizada = cargar();
        listaActualizada.addAll(ganadores);
        listaActualizada.sort((j1, j2) -> Integer.compare(j2.getPuntajeTotal(), j1.getPuntajeTotal()));
        guardar(listaActualizada);
    }

    public int getCantidadJugadoresListos() throws RemoteException {
        return jugadoresListos.size();
    }

    @Override
    public boolean guardar(ArrayList<Jugador> ganadores) throws RemoteException {
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream("app.dat");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(ganadores);
            oos.close();
            fos.close();
            return true;
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ArrayList<Jugador> cargar() throws RemoteException {
        ArrayList<Jugador> ganadores = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream("app.dat");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            ganadores = (ArrayList<Jugador>) ois.readObject();

        } catch (FileNotFoundException e) {
            System.out.println("El archivo app.dat no existe todavía. Se iniciará con ranking vacío.");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return ganadores;
    }
/*
    @Override
    public void agregarObservador(Observador observador) {
        observadores.add(observador);
    }

    @Override
    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores() {
        for (Observador observador : observadores) {
            observador.actualizar();
        }
    }*/
}
