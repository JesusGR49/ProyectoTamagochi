package com.example.proyectotamagochi.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.arte.EscenaView;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Evolucion;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.Retro;

/**
 * Evento visual de evolucion: la mascota parpadea cada vez mas rapido, se
 * convierte en una silueta blanca y reaparece ya transformada con su ventaja.
 */
public class EvolucionActivity extends AppCompatActivity {

    private static final long PASO_PARPADEO = 150L;
    private static final int PARPADEOS = 12;
    /** A partir de este paso ya se ve la silueta de la forma nueva. */
    private static final int PASO_CAMBIO = PARPADEOS - 4;

    private MotorJuego motor;
    private EscenaView escena;
    private TextView textoSubtitulo;
    private TextView textoNombre;
    private TextView textoMotivo;
    private TextView textoVentaja;
    private View botonContinuar;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private RutaEvolucion rutaDestino;
    private int paso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evolucion);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            finish();
            return;
        }

        escena = findViewById(R.id.escena);
        escena.setFondo(EscenaView.Fondo.PATIO);
        escena.setProporcionPersonaje(0.70f);

        textoSubtitulo = findViewById(R.id.textoSubtitulo);
        textoNombre = findViewById(R.id.textoNombre);
        textoMotivo = findViewById(R.id.textoMotivo);
        textoVentaja = findViewById(R.id.textoVentaja);
        botonContinuar = findViewById(R.id.botonContinuar);
        botonContinuar.setOnClickListener(v -> finish());

        Partida p = motor.getPartida();

        if (!motor.puedeEvolucionar()) {
            // Ya evoluciono o todavia no cumple: solo se muestra el estado.
            escena.configurarAspecto(p.getPersonaje(), p.getEtapa(), p.getRuta(),
                    EstadoAnimo.NORMAL);
            textoSubtitulo.setText(p.yaEvoluciono()
                    ? "Esta evolución ya ocurrió." : "Todavía no cumple los requisitos.");
            textoNombre.setText(p.nombreForma());
            textoMotivo.setText(Evolucion.requisitosPendientes(p));
            textoVentaja.setText(p.yaEvoluciono() ? p.getRuta().getVentaja() : "");
            revelar();
            return;
        }

        // La ruta se calcula con la regla, no se elige.
        rutaDestino = Evolucion.calcularRuta(p);
        escena.configurarAspecto(p.getPersonaje(), 1, RutaEvolucion.NINGUNA, EstadoAnimo.NORMAL);

        handler.postDelayed(this::animar, 600L);
    }

    /** Parpadeo que acelera; a mitad del camino ya se ve la silueta nueva. */
    private void animar() {
        paso++;
        Partida p = motor.getPartida();

        if (paso <= PARPADEOS) {
            if (paso == PASO_CAMBIO) {
                escena.configurarAspecto(p.getPersonaje(), 2, rutaDestino, EstadoAnimo.FELIZ);
            }
            escena.setBlanco(paso % 2 == 1 ? 1f : (paso >= PASO_CAMBIO ? 0.55f : 0f));
            Retro.vibrar(this, 16);
            handler.postDelayed(this::animar, Math.max(55L, PASO_PARPADEO - paso * 8L));
            return;
        }

        // Fin de la animacion: aqui se aplica y se guarda la evolucion.
        RutaEvolucion ruta = motor.evolucionar();
        escena.setBlanco(0f);

        if (ruta == null) {
            textoSubtitulo.setText("No se pudo completar la evolución.");
            escena.configurarAspecto(p.getPersonaje(), p.getEtapa(), p.getRuta(),
                    EstadoAnimo.NORMAL);
            revelar();
            return;
        }

        escena.configurarAspecto(p.getPersonaje(), 2, ruta, EstadoAnimo.FELIZ);

        textoSubtitulo.setText("¡" + p.getNombreMascota() + " evolucionó!");
        textoNombre.setText(p.getPersonaje().nombreRuta(ruta));
        textoMotivo.setText(ruta.getMotivo());
        textoVentaja.setText(ruta.getVentaja() + "\n+120 XP de regalo");
        revelar();
        Retro.premio(this);
    }

    private void revelar() {
        textoNombre.setVisibility(View.VISIBLE);
        textoMotivo.setVisibility(View.VISIBLE);
        textoVentaja.setVisibility(View.VISIBLE);
        botonContinuar.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
