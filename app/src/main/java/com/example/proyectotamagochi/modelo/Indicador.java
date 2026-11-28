package com.example.proyectotamagochi.modelo;

/**
 * Los cinco indicadores de bienestar obligatorios, mas los dos medidores
 * exclusivos del personaje. Cada uno trae su color para las barras.
 */
public enum Indicador {

    ALIMENTACION("Alimentacion", 0xFFFF8A2B, true),
    FELICIDAD("Felicidad", 0xFFFFD23F, true),
    ENERGIA("Energia", 0xFF2BE0D0, true),
    HIGIENE("Higiene", 0xFF3DA5FF, true),
    SALUD("Salud", 0xFF4CD964, true),

    /** Mecanica exclusiva 1: sube entrenando. */
    FUERZA("Fuerza", 0xFFFF4D8D, false),
    /** Mecanica exclusiva 2: sube con el descuido y bloquea acciones. */
    FURIA("Furia", 0xFFE8463A, false);

    private final String etiqueta;
    private final int color;
    private final boolean bienestar;

    Indicador(String etiqueta, int color, boolean bienestar) {
        this.etiqueta = etiqueta;
        this.color = color;
        this.bienestar = bienestar;
    }

    public String getEtiqueta() { return etiqueta; }
    public int getColor() { return color; }

    /** true para los cinco indicadores que cuentan en el promedio de bienestar. */
    public boolean esBienestar() { return bienestar; }

    /** Los cinco indicadores obligatorios, en orden de pantalla. */
    public static final Indicador[] BIENESTAR = {
            ALIMENTACION, FELICIDAD, ENERGIA, HIGIENE, SALUD
    };
}
