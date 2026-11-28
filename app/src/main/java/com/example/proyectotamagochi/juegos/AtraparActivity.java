package com.example.proyectotamagochi.juegos;

import android.view.View;

/**
 * Minijuego 3: "Lonchera voladora". Atrapar comida y esquivar basura.
 */
public class AtraparActivity extends JuegoBaseActivity {

    public static final int COSTO_ENERGIA = 12;
    public static final int NIVEL_MINIMO = 1;

    @Override
    protected String tituloJuego() {
        return "Lonchera voladora";
    }

    @Override
    protected String instrucciones() {
        return "1. Arrastra el dedo para mover a tu mascota de lado a lado.\n"
                + "2. Atrapa la comida: sándwich, paleta y leche suman puntos.\n"
                + "3. Esquiva la basura y los zapatos viejos: te quitan una vida.\n"
                + "4. Tienes 3 vidas y 60 segundos. Ganas con 250 puntos.\n\n"
                + "Cada atrapada seguida sube el combo y vale más puntos. "
                + "Si dejas caer comida, el combo se reinicia.";
    }

    @Override
    protected View crearVistaJuego() {
        AtraparView vista = new AtraparView(this);
        vista.configurar(motor.getPartida());
        return vista;
    }

    @Override
    protected String claveJuego() {
        return "atrapar";
    }

    @Override
    protected int monedasBase(boolean gano, int puntaje) {
        return gano ? 30 + puntaje / 10 : Math.max(1, puntaje / 20);
    }

    @Override
    protected int xpBase(boolean gano, int puntaje) {
        return gano ? 35 + puntaje / 20 : Math.max(1, puntaje / 25);
    }

    @Override
    protected int recordActual() {
        return motor.getPartida() == null ? 0 : motor.getPartida().getRecordAtrapar();
    }
}
