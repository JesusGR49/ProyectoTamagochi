package com.example.proyectotamagochi.juegos;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.Retro;
import com.example.proyectotamagochi.vista.SpriteObjetos;
import com.example.proyectotamagochi.vista.SpriteView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minijuego 1: memoria por parejas.
 *
 * <p>Tablero de 4x4 con 8 símbolos del recreo. Se gana juntando los 8 pares
 * antes de gastar 24 movimientos o 90 segundos. El premio es proporcional:
 * entre menos movimientos y más tiempo sobrante, más monedas.
 */
public class MemoriaActivity extends AppCompatActivity {

    public static final int COSTO_ENERGIA = 10;
    public static final int NIVEL_MINIMO = 1;

    private static final int FILAS = 4;
    private static final int COLUMNAS = 4;
    private static final int TOTAL = FILAS * COLUMNAS;
    private static final int PARES = TOTAL / 2;
    private static final int MAX_MOVIMIENTOS = 24;
    private static final long DURACION = 90000L;

    private MotorJuego motor;

    private LinearLayout tablero;
    private View panelInstrucciones;
    private View panelDatos;
    private TextView textoPares;
    private TextView textoMovimientos;
    private TextView textoTiempo;
    private TextView textoResultado;
    private AppCompatButton botonIniciar;
    private AppCompatButton botonRepetir;

    private final int[] simbolos = new int[TOTAL];
    private final boolean[] encontrada = new boolean[TOTAL];
    private final View[] celdas = new View[TOTAL];
    private final SpriteView[] sprites = new SpriteView[TOTAL];

    private int primera = -1;
    private int segunda = -1;
    private boolean bloqueado;
    private boolean jugando;

    private int movimientos;
    private int paresHechos;
    private int segundosRestantes;
    private CountDownTimer reloj;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memoria);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            finish();
            return;
        }

        tablero = findViewById(R.id.tablero);
        panelInstrucciones = findViewById(R.id.panelInstrucciones);
        panelDatos = findViewById(R.id.panelDatos);
        textoPares = findViewById(R.id.textoPares);
        textoMovimientos = findViewById(R.id.textoMovimientos);
        textoTiempo = findViewById(R.id.textoTiempo);
        textoResultado = findViewById(R.id.textoResultado);
        botonIniciar = findViewById(R.id.botonIniciar);
        botonRepetir = findViewById(R.id.botonRepetir);

        construirTablero();

        botonIniciar.setOnClickListener(v -> empezar());
        botonRepetir.setOnClickListener(v -> empezar());
        findViewById(R.id.botonSalir).setOnClickListener(v -> finish());

        botonRepetir.setVisibility(View.GONE);
    }

    /** Crea las 16 celdas una sola vez; empezar() solo las reinicia. */
    private void construirTablero() {
        float d = getResources().getDisplayMetrics().density;
        int margen = (int) (4 * d);

        for (int f = 0; f < FILAS; f++) {
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            tablero.addView(fila, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            for (int c = 0; c < COLUMNAS; c++) {
                final int indice = f * COLUMNAS + c;

                FrameLayout celda = new FrameLayout(this);
                celda.setBackgroundResource(R.drawable.carta_memoria);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(margen, margen, margen, margen);
                fila.addView(celda, lp);

                SpriteView sv = new SpriteView(this);
                FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT);
                slp.setMargins(margen, margen, margen, margen);
                slp.gravity = Gravity.CENTER;
                celda.addView(sv, slp);

                celda.setOnClickListener(v -> tocar(indice));

                celdas[indice] = celda;
                sprites[indice] = sv;
            }
        }
    }

    private void empezar() {
        // Reparto aleatorio de los 8 pares.
        List<Integer> bolsa = new ArrayList<>();
        for (int s = 0; s < PARES; s++) {
            bolsa.add(s);
            bolsa.add(s);
        }
        Collections.shuffle(bolsa);
        for (int i = 0; i < TOTAL; i++) {
            simbolos[i] = bolsa.get(i);
            encontrada[i] = false;
            tapar(i);
        }

        primera = -1;
        segunda = -1;
        bloqueado = false;
        movimientos = 0;
        paresHechos = 0;
        segundosRestantes = (int) (DURACION / 1000L);
        jugando = true;

        panelInstrucciones.setVisibility(View.GONE);
        panelDatos.setVisibility(View.VISIBLE);
        textoResultado.setVisibility(View.GONE);
        botonRepetir.setVisibility(View.GONE);

        pintarDatos();
        arrancarReloj();
        Retro.exito(this);
    }

    private void arrancarReloj() {
        if (reloj != null) reloj.cancel();
        reloj = new CountDownTimer(DURACION, 1000L) {
            @Override public void onTick(long restante) {
                segundosRestantes = (int) (restante / 1000L);
                pintarDatos();
            }
            @Override public void onFinish() {
                segundosRestantes = 0;
                if (jugando) terminar(false, "Se acabó el tiempo.");
            }
        };
        reloj.start();
    }

    private void tocar(int indice) {
        if (!jugando || bloqueado) return;
        if (encontrada[indice] || indice == primera) return;

        destapar(indice);
        Retro.vibrar(this, 12);

        if (primera < 0) {
            primera = indice;
            return;
        }

        segunda = indice;
        movimientos++;
        bloqueado = true;
        pintarDatos();

        if (simbolos[primera] == simbolos[segunda]) {
            final int a = primera;
            final int b = segunda;
            encontrada[a] = true;
            encontrada[b] = true;
            paresHechos++;
            celdas[a].setBackgroundResource(R.drawable.carta_encontrada);
            celdas[b].setBackgroundResource(R.drawable.carta_encontrada);
            primera = -1;
            segunda = -1;
            bloqueado = false;
            Retro.premio(this);
            pintarDatos();

            if (paresHechos >= PARES) {
                terminar(true, "¡Juntaste los 8 pares!");
            }
        } else {
            final int a = primera;
            final int b = segunda;
            primera = -1;
            segunda = -1;
            tablero.postDelayed(() -> {
                tapar(a);
                tapar(b);
                bloqueado = false;
                if (jugando && movimientos >= MAX_MOVIMIENTOS) {
                    terminar(false, "Gastaste los 24 movimientos.");
                }
            }, 650L);
            Retro.error(this);
        }
    }

    private void destapar(int i) {
        sprites[i].setSprite(SpriteObjetos.simboloMemoria(simbolos[i]));
        celdas[i].setBackgroundResource(R.drawable.carta_encontrada);
    }

    private void tapar(int i) {
        if (encontrada[i]) return;
        sprites[i].setSprite(null);
        celdas[i].setBackgroundResource(R.drawable.carta_memoria);
    }

    private void pintarDatos() {
        textoPares.setText("Pares " + paresHechos + "/" + PARES);
        textoMovimientos.setText("Movs " + movimientos + "/" + MAX_MOVIMIENTOS);
        textoTiempo.setText("Tiempo " + segundosRestantes + "s");
    }

    /** Calcula puntaje y premio proporcional, y lo manda al motor. */
    private void terminar(boolean gano, String motivo) {
        if (!jugando) return;
        jugando = false;
        if (reloj != null) reloj.cancel();

        int movimientosSobrantes = Math.max(0, MAX_MOVIMIENTOS - movimientos);
        int puntaje = paresHechos * 100 + movimientosSobrantes * 25 + segundosRestantes * 2;

        int monedasBase;
        int xpBase;
        if (gano) {
            monedasBase = 25 + movimientosSobrantes * 2 + segundosRestantes / 5;
            xpBase = 30 + paresHechos * 2;
        } else {
            monedasBase = paresHechos * 2;
            xpBase = paresHechos * 2;
        }

        ResultadoAccion r = motor.terminarMinijuego("memoria", gano, puntaje, monedasBase, xpBase);

        StringBuilder sb = new StringBuilder();
        sb.append(gano ? "¡GANASTE! " : "Perdiste. ").append(motivo).append('\n');
        sb.append("Puntaje: ").append(puntaje)
          .append("   (pares ").append(paresHechos).append(" x100 + movimientos sobrantes ")
          .append(movimientosSobrantes).append(" x25 + segundos ")
          .append(segundosRestantes).append(" x2)\n");
        sb.append("Récord: ").append(motor.getPartida().getRecordMemoria()).append(" pts\n");
        if (r.getMonedasGanadas() > 0) sb.append("+").append(r.getMonedasGanadas()).append(" monedas   ");
        if (r.getXpGanado() > 0) sb.append("+").append(r.getXpGanado()).append(" XP");
        String cambios = r.resumenCambios();
        if (!cambios.isEmpty()) sb.append('\n').append(cambios);
        if (r.subioNivel()) sb.append("\n¡Subiste al nivel ").append(r.getNivelNuevo()).append("!");
        for (com.example.proyectotamagochi.modelo.Mision m : r.getMisionesCompletadas()) {
            sb.append("\nMisión lista: ").append(m.getTitulo());
        }

        textoResultado.setText(sb.toString());
        textoResultado.setVisibility(View.VISIBLE);
        botonRepetir.setVisibility(View.VISIBLE);
        botonRepetir.setText(R.string.repetir);

        if (gano) Retro.premio(this); else Retro.error(this);
    }

    @Override
    protected void onDestroy() {
        if (reloj != null) reloj.cancel();
        super.onDestroy();
    }
}
