package com.example.proyectotamagochi.juegos;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.Retro;

/**
 * Armazon comun de los minijuegos de accion: instrucciones, marcadores en vivo,
 * area de juego, panel de resultado y botones de repetir y salir.
 *
 * <p>Las subclases solo ponen la vista del juego y como se calcula el premio.
 */
public abstract class JuegoBaseActivity extends AppCompatActivity implements MiniJuego.Escucha {

    protected MotorJuego motor;

    private View panelInstrucciones;
    private View panelDatos;
    private TextView dato1, dato2, dato3;
    private TextView textoResultado;
    private AppCompatButton botonRepetir;

    private MiniJuego juego;

    // ---- Lo que define cada minijuego ----

    protected abstract String tituloJuego();

    protected abstract String instrucciones();

    /** Crea la vista del juego; debe implementar {@link MiniJuego}. */
    protected abstract View crearVistaJuego();

    /** Clave con la que se guarda el record ("atrapar", "salto", ...). */
    protected abstract String claveJuego();

    protected abstract int monedasBase(boolean gano, int puntaje);

    protected abstract int xpBase(boolean gano, int puntaje);

    /** Texto extra del resultado, por ejemplo el desglose del puntaje. */
    protected String detalleResultado(boolean gano, int puntaje) {
        return "";
    }

    protected abstract int recordActual();

    // ==================================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego_canvas);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.titulo)).setText(tituloJuego());
        ((TextView) findViewById(R.id.textoInstrucciones)).setText(instrucciones());

        panelInstrucciones = findViewById(R.id.panelInstrucciones);
        panelDatos = findViewById(R.id.panelDatos);
        dato1 = findViewById(R.id.dato1);
        dato2 = findViewById(R.id.dato2);
        dato3 = findViewById(R.id.dato3);
        textoResultado = findViewById(R.id.textoResultado);
        botonRepetir = findViewById(R.id.botonRepetir);
        botonRepetir.setVisibility(View.GONE);

        View vista = crearVistaJuego();
        juego = (MiniJuego) vista;
        juego.setEscucha(this);
        ((FrameLayout) findViewById(R.id.contenedorJuego)).addView(vista,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));

        findViewById(R.id.botonIniciar).setOnClickListener(v -> empezar());
        botonRepetir.setOnClickListener(v -> empezar());
        findViewById(R.id.botonSalir).setOnClickListener(v -> finish());
    }

    private void empezar() {
        panelInstrucciones.setVisibility(View.GONE);
        panelDatos.setVisibility(View.VISIBLE);
        textoResultado.setVisibility(View.GONE);
        botonRepetir.setVisibility(View.GONE);
        Retro.exito(this);
        juego.iniciar();
    }

    // ==================================================================
    //  Avisos del juego
    // ==================================================================

    @Override
    public void alActualizar(String d1, String d2, String d3) {
        if (dato1 != null) dato1.setText(d1);
        if (dato2 != null) dato2.setText(d2);
        if (dato3 != null) dato3.setText(d3);
    }

    @Override
    public void alTerminar(boolean gano, int puntaje, String motivo) {
        ResultadoAccion r = motor.terminarMinijuego(claveJuego(), gano, puntaje,
                monedasBase(gano, puntaje), xpBase(gano, puntaje));

        StringBuilder sb = new StringBuilder();
        sb.append(gano ? "¡GANASTE! " : "Perdiste. ").append(motivo).append('\n');
        sb.append("Puntaje: ").append(puntaje);
        String detalle = detalleResultado(gano, puntaje);
        if (!detalle.isEmpty()) sb.append("   ·   ").append(detalle);
        sb.append('\n').append("Récord: ").append(recordActual()).append(" pts\n");

        if (r.getMonedasGanadas() > 0) {
            sb.append("+").append(r.getMonedasGanadas()).append(" monedas   ");
        }
        if (r.getXpGanado() > 0) sb.append("+").append(r.getXpGanado()).append(" XP");

        String cambios = r.resumenCambios();
        if (!cambios.isEmpty()) sb.append('\n').append(cambios);
        if (r.subioNivel()) {
            sb.append("\n¡Subiste al nivel ").append(r.getNivelNuevo()).append("!");
        }
        for (Mision m : r.getMisionesCompletadas()) {
            sb.append("\nMisión lista: ").append(m.getTitulo());
        }

        textoResultado.setText(sb.toString());
        textoResultado.setVisibility(View.VISIBLE);
        botonRepetir.setVisibility(View.VISIBLE);

        if (gano) Retro.premio(this); else Retro.error(this);
    }

    // ==================================================================

    @Override
    protected void onPause() {
        // Se pausa, no se pierde: la energia ya se cobro al entrar.
        if (juego != null) juego.detener();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (juego != null) juego.detener();
        super.onDestroy();
    }
}
