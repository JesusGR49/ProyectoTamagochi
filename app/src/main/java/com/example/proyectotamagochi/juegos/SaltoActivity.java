package com.example.proyectotamagochi.juegos;

import android.view.View;

/**
 * Minijuego 4: "Brinca el recreo". Subir de plataforma en plataforma.
 */
public class SaltoActivity extends JuegoBaseActivity {

    public static final int COSTO_ENERGIA = 14;
    public static final int NIVEL_MINIMO = 3;

    @Override
    protected String tituloJuego() {
        return "Brinca el recreo";
    }

    @Override
    protected String instrucciones() {
        return "1. Tu mascota rebota sola: tú solo la mueves de lado.\n"
                + "2. Arrastra el dedo a izquierda o derecha para apuntar.\n"
                + "3. Cae sobre las tablas verdes para seguir subiendo.\n"
                + "4. Los resortes rosas te avientan mucho más alto.\n"
                + "5. Las tablas azules se mueven solas.\n\n"
                + "Si sales por un lado apareces por el otro. "
                + "Ganas al llegar a 50 metros; pierdes si te caes.";
    }

    @Override
    protected View crearVistaJuego() {
        SaltoView vista = new SaltoView(this);
        vista.configurar(motor.getPartida());
        return vista;
    }

    @Override
    protected String claveJuego() {
        return "salto";
    }

    @Override
    protected int monedasBase(boolean gano, int puntaje) {
        return gano ? 45 + puntaje / 25 : Math.max(1, puntaje / 30);
    }

    @Override
    protected int xpBase(boolean gano, int puntaje) {
        return gano ? 45 : Math.max(1, puntaje / 30);
    }

    @Override
    protected String detalleResultado(boolean gano, int puntaje) {
        return (puntaje / 10) + " metros";
    }

    @Override
    protected int recordActual() {
        return motor.getPartida() == null ? 0 : motor.getPartida().getRecordSalto();
    }
}
