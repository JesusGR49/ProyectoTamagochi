package com.example.proyectotamagochi.juegos;

/**
 * Contrato comun de los minijuegos que corren sobre un lienzo propio.
 *
 * <p>La vista del juego solo se encarga de jugar y avisar; quien reparte
 * premios y guarda records es la actividad, a traves de {@link Escucha}.
 */
public interface MiniJuego {

    void iniciar();

    void detener();

    boolean estaJugando();

    void setEscucha(Escucha escucha);

    interface Escucha {
        /** Marcadores en vivo para la barra de datos. */
        void alActualizar(String dato1, String dato2, String dato3);

        /** El juego termino: la actividad reparte el premio y guarda. */
        void alTerminar(boolean gano, int puntaje, String motivo);
    }
}
