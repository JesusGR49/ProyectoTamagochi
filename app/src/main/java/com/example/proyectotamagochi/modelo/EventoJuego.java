package com.example.proyectotamagochi.modelo;

/**
 * Eventos reales del juego que alimentan el progreso de las misiones.
 *
 * <p>Las misiones nunca avanzan "porque si": el motor dispara uno de estos
 * eventos solo cuando la accion ocurrio de verdad y se guardo.
 */
public enum EventoJuego {
    ALIMENTAR,
    JUGAR,
    DORMIR,
    BANAR,
    CURAR,
    ENTRENAR,
    MINIJUEGO_JUGADO,
    MINIJUEGO_GANADO,
    COMPRA_DECORACION,
    EQUIPAR_DECORACION,
    /** Lleva como valor el nivel alcanzado. */
    NIVEL_ALCANZADO,
    /** Se dispara con valor 1 cuando los cinco indicadores pasan de 70. */
    BIENESTAR_ALTO
}
