package com.example.juegoqwantum.model;

public enum Color {
    ROJO("#e33030"),
    AMARILLO("#c7e330"),
    CELESTE("#309be3"),
    VIOLETA("#b773e5");

    private final String color;

    Color(String color){
        this.color = color;
    }

    public String getColor() {
        return color;
    }
}
