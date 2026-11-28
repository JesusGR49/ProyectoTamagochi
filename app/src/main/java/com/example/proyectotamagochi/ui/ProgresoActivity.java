package com.example.proyectotamagochi.ui;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Evolucion;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Progresion;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.BarraStatView;
import com.example.proyectotamagochi.arte.EscenaView;

/**
 * Pantalla de progreso: nivel, experiencia, desbloqueos, historial de cuidado
 * y la regla de evolución explicada con los números reales de la partida.
 */
public class ProgresoActivity extends AppCompatActivity {

    private MotorJuego motor;

    private TextView textoNivelGrande;
    private TextView textoXp;
    private TextView textoDesbloqueos;
    private TextView textoHistorial;
    private TextView textoFormaActual;
    private TextView textoRegla;
    private TextView textoRequisitos;
    private BarraStatView barraXp;
    private AppCompatButton botonEvolucionar;
    private LinearLayout contenedorRutas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progreso);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            finish();
            return;
        }

        textoNivelGrande = findViewById(R.id.textoNivelGrande);
        textoXp = findViewById(R.id.textoXp);
        textoDesbloqueos = findViewById(R.id.textoDesbloqueos);
        textoHistorial = findViewById(R.id.textoHistorial);
        textoFormaActual = findViewById(R.id.textoFormaActual);
        textoRegla = findViewById(R.id.textoRegla);
        textoRequisitos = findViewById(R.id.textoRequisitos);
        barraXp = findViewById(R.id.barraXp);
        barraXp.setColor(0xFFFFD23F);
        barraXp.setAvisaCritico(false);
        botonEvolucionar = findViewById(R.id.botonEvolucionar);
        contenedorRutas = findViewById(R.id.contenedorRutas);

        construirRutas();

        botonEvolucionar.setOnClickListener(v ->
                startActivity(new Intent(this, EvolucionActivity.class)));

        findViewById(R.id.botonVolver).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        motor.sincronizar();
        pintar();
    }

    private void construirRutas() {
        Partida p = motor.getPartida();
        float d = getResources().getDisplayMetrics().density;
        RutaEvolucion[] rutas = { RutaEvolucion.FUERZA, RutaEvolucion.CUIDADO, RutaEvolucion.REBELDE };

        for (int i = 0; i < rutas.length; i++) {
            RutaEvolucion ruta = rutas[i];

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            col.setBackgroundResource(p.getRuta() == ruta
                    ? R.drawable.carta_seleccionada : R.drawable.carta_tienda);
            col.setPadding((int) (6 * d), (int) (6 * d), (int) (6 * d), (int) (6 * d));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < rutas.length - 1) lp.setMarginEnd((int) (6 * d));
            col.setLayoutParams(lp);

            EscenaView sv = new EscenaView(this);
            sv.setFondo(EscenaView.Fondo.NINGUNO);
            sv.setProporcionPersonaje(0.94f);
            sv.configurarAspecto(p.getPersonaje(), 2, ruta, EstadoAnimo.NORMAL);
            sv.setPausado(true);
            col.addView(sv, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (84 * d)));

            TextView nombre = new TextView(this);
            nombre.setText(p.getPersonaje().nombreRuta(ruta));
            nombre.setTextSize(9f);
            nombre.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            nombre.setTextColor(0xFFF2F4FF);
            nombre.setGravity(Gravity.CENTER);
            col.addView(nombre);

            TextView ventaja = new TextView(this);
            ventaja.setText(ruta.getVentaja());
            ventaja.setTextSize(8f);
            ventaja.setTypeface(Typeface.MONOSPACE);
            ventaja.setTextColor(0xFF2BE0D0);
            ventaja.setGravity(Gravity.CENTER);
            col.addView(ventaja);

            contenedorRutas.addView(col);
        }
    }

    private void pintar() {
        Partida p = motor.getPartida();
        if (p == null) return;

        textoNivelGrande.setText("Nivel " + p.getNivel() + " de " + Progresion.NIVEL_MAXIMO
                + "   ·   " + Progresion.desbloqueoDe(p.getNivel()));

        barraXp.setValor(Progresion.fraccionNivel(p.getXp()) * 100f);
        int sig = Progresion.xpInicioSiguiente(p.getNivel());
        textoXp.setText(sig < 0
                ? "Experiencia total: " + p.getXp() + " (nivel máximo)"
                : "Experiencia total: " + p.getXp()
                  + "   ·   Para el nivel " + (p.getNivel() + 1) + " faltan "
                  + (sig - p.getXp()) + " XP");

        StringBuilder desb = new StringBuilder();
        for (int n = 1; n <= Progresion.NIVEL_MAXIMO; n++) {
            desb.append(p.getNivel() >= n ? "[x] " : "[ ] ")
                .append("Nv.").append(n).append(" · ")
                .append(Progresion.desbloqueoDe(n));
            if (n < Progresion.NIVEL_MAXIMO) desb.append('\n');
        }
        textoDesbloqueos.setText(desb.toString());

        textoHistorial.setText(
                "Partida creada: " + Fechas.fechaHora(p.getCreada()) + "\n"
                + "Alimentada " + p.getContAlimentar() + " veces   ·   "
                + "Jugó " + p.getContJugar() + "   ·   Entrenó " + p.getContEntrenar() + "\n"
                + "Bañada " + p.getContBanar() + "   ·   Curada " + p.getContCurar()
                + "   ·   Durmió " + p.getContDormir() + "\n"
                + "Minijuegos: " + p.getMinijuegosJugados() + " jugados, "
                + p.getMinijuegosGanados() + " ganados\n"
                + "Récords: memoria " + p.getRecordMemoria()
                + " pts · ring " + p.getRecordReflejos() + " pts\n"
                + "Promedio histórico de bienestar: "
                + Math.round(p.promedioHistoricoBienestar()) + " / 100 ("
                + p.getMuestrasBienestar() + " muestras)");

        textoFormaActual.setText("Forma actual: " + p.nombreForma()
                + (p.yaEvoluciono() ? "\n" + p.getRuta().getVentaja() : ""));

        textoRegla.setText(Evolucion.explicacionRegla(p));
        textoRequisitos.setText(Evolucion.requisitosPendientes(p));

        boolean puede = motor.puedeEvolucionar();
        botonEvolucionar.setEnabled(puede);
        botonEvolucionar.setBackgroundResource(
                puede ? R.drawable.btn_magenta : R.drawable.btn_gris);
        botonEvolucionar.setText(p.yaEvoluciono()
                ? "Ya evolucionó" : (puede ? "¡Evolucionar ahora!" : "Evolución bloqueada"));
    }
}
