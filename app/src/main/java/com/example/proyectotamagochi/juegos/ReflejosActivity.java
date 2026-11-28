package com.example.proyectotamagochi.juegos;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.BarraStatView;
import com.example.proyectotamagochi.vista.Paleta;
import com.example.proyectotamagochi.vista.Retro;
import com.example.proyectotamagochi.vista.SpriteObjetos;
import com.example.proyectotamagochi.vista.SpriteView;

import java.util.Random;

/**
 * Minijuego 2: reflejos en el ring.
 *
 * <p>Aparece una flecha y hay que tocar ese botón antes de que se agote la
 * barra. La ventana se acorta con cada acierto. Tres fallos y se termina;
 * con 20 aciertos se gana.
 *
 * <p>Enganche con la mecánica propia: con 50 o más de Fuerza se habilita el
 * "golpe especial", que duplica los puntos del siguiente acierto una vez por
 * partida.
 */
public class ReflejosActivity extends AppCompatActivity {

    public static final int COSTO_ENERGIA = 15;
    public static final int NIVEL_MINIMO = 2;

    private static final int META_ACIERTOS = 20;
    private static final int VIDAS_INICIALES = 3;
    private static final long VENTANA_BASE = 1500L;
    private static final long VENTANA_MINIMA = 420L;
    private static final long PASO_TICK = 40L;
    private static final float FUERZA_PARA_GOLPE = 50f;

    private MotorJuego motor;
    private final Random rnd = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private View panelInstrucciones;
    private View panelDatos;
    private SpriteView spriteFlecha;
    private BarraStatView barraTiempo;
    private TextView textoVidas;
    private TextView textoAciertos;
    private TextView textoCombo;
    private TextView textoPuntos;
    private TextView textoResultado;
    private AppCompatButton botonIniciar;
    private AppCompatButton botonRepetir;
    private AppCompatButton botonGolpe;

    private boolean jugando;
    private boolean esperando;
    private int direccionActual;
    private long inicioRonda;
    private long ventanaTotal;

    private int vidas;
    private int aciertos;
    private int combo;
    private int comboMaximo;
    private int puntos;
    private boolean golpeArmado;
    private boolean golpeUsado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reflejos);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            finish();
            return;
        }

        panelInstrucciones = findViewById(R.id.panelInstrucciones);
        panelDatos = findViewById(R.id.panelDatos);
        spriteFlecha = findViewById(R.id.spriteFlecha);
        barraTiempo = findViewById(R.id.barraTiempo);
        textoVidas = findViewById(R.id.textoVidas);
        textoAciertos = findViewById(R.id.textoAciertos);
        textoCombo = findViewById(R.id.textoCombo);
        textoPuntos = findViewById(R.id.textoPuntos);
        textoResultado = findViewById(R.id.textoResultado);
        botonIniciar = findViewById(R.id.botonIniciar);
        botonRepetir = findViewById(R.id.botonRepetir);
        botonGolpe = findViewById(R.id.botonGolpe);

        barraTiempo.setColor(Paleta.TURQUESA);

        botonIniciar.setOnClickListener(v -> empezar());
        botonRepetir.setOnClickListener(v -> empezar());
        findViewById(R.id.botonSalir).setOnClickListener(v -> finish());

        findViewById(R.id.botonArriba).setOnClickListener(v -> presionar(0));
        findViewById(R.id.botonDerecha).setOnClickListener(v -> presionar(1));
        findViewById(R.id.botonAbajo).setOnClickListener(v -> presionar(2));
        findViewById(R.id.botonIzquierda).setOnClickListener(v -> presionar(3));
        botonGolpe.setOnClickListener(v -> armarGolpe());

        botonRepetir.setVisibility(View.GONE);
        spriteFlecha.setSprite(SpriteObjetos.simboloMemoria(0));
        actualizarBotonGolpe();
    }

    private void empezar() {
        vidas = VIDAS_INICIALES;
        aciertos = 0;
        combo = 0;
        comboMaximo = 0;
        puntos = 0;
        golpeArmado = false;
        golpeUsado = false;
        jugando = true;

        panelInstrucciones.setVisibility(View.GONE);
        panelDatos.setVisibility(View.VISIBLE);
        textoResultado.setVisibility(View.GONE);
        botonRepetir.setVisibility(View.GONE);

        pintarDatos();
        actualizarBotonGolpe();
        Retro.exito(this);
        handler.postDelayed(this::nuevaRonda, 400L);
    }

    private void nuevaRonda() {
        if (!jugando) return;
        direccionActual = rnd.nextInt(4);
        ventanaTotal = Math.max(VENTANA_MINIMA, VENTANA_BASE - aciertos * 50L);
        inicioRonda = SystemClock.uptimeMillis();
        esperando = true;

        spriteFlecha.setSprite(SpriteObjetos.flecha(direccionActual,
                golpeArmado ? Paleta.ORO : Paleta.TURQUESA));
        barraTiempo.setColor(golpeArmado ? Paleta.ORO : Paleta.TURQUESA);
        barraTiempo.setValor(100f);

        handler.postDelayed(this::tick, PASO_TICK);
    }

    private void tick() {
        if (!jugando || !esperando) return;
        long t = SystemClock.uptimeMillis() - inicioRonda;
        if (t >= ventanaTotal) {
            fallar("Se te fue el tiempo.");
            return;
        }
        barraTiempo.setValor(100f * (1f - (float) t / ventanaTotal));
        handler.postDelayed(this::tick, PASO_TICK);
    }

    private void presionar(int direccion) {
        if (!jugando || !esperando) return;
        esperando = false;
        if (direccion == direccionActual) {
            acertar();
        } else {
            fallar("Le picaste al botón equivocado.");
        }
    }

    private void acertar() {
        aciertos++;
        combo++;
        if (combo > comboMaximo) comboMaximo = combo;

        int ganado = 10 + combo * 2;
        if (golpeArmado) {
            ganado *= 2;
            golpeArmado = false;
            golpeUsado = true;
        }
        puntos += ganado;

        pintarDatos();
        actualizarBotonGolpe();
        Retro.exito(this);

        if (aciertos >= META_ACIERTOS) {
            terminar(true, "Llegaste a " + META_ACIERTOS + " aciertos.");
        } else {
            handler.postDelayed(this::nuevaRonda, 160L);
        }
    }

    private void fallar(String motivo) {
        esperando = false;
        vidas--;
        combo = 0;
        barraTiempo.setValor(0f);
        pintarDatos();
        Retro.error(this);

        if (vidas <= 0) {
            terminar(false, motivo + " Te quedaste sin vidas.");
        } else {
            handler.postDelayed(this::nuevaRonda, 450L);
        }
    }

    /** Mecánica propia: solo se habilita con suficiente Fuerza. */
    private void armarGolpe() {
        if (!jugando || golpeUsado || golpeArmado) return;
        if (motor.getPartida().getNecesidades().getFuerza() < FUERZA_PARA_GOLPE) return;
        golpeArmado = true;
        actualizarBotonGolpe();
        Retro.premio(this);
    }

    private void actualizarBotonGolpe() {
        float fuerza = motor.getPartida() == null
                ? 0f : motor.getPartida().getNecesidades().getFuerza();
        boolean disponible = jugando && !golpeUsado && !golpeArmado
                && fuerza >= FUERZA_PARA_GOLPE;

        botonGolpe.setEnabled(disponible);
        if (fuerza < FUERZA_PARA_GOLPE) {
            botonGolpe.setText("Golpe (" + Math.round(fuerza) + "/50)");
            botonGolpe.setBackgroundResource(R.drawable.btn_gris);
        } else if (golpeArmado) {
            botonGolpe.setText("¡Listo x2!");
            botonGolpe.setBackgroundResource(R.drawable.btn_verde);
        } else if (golpeUsado) {
            botonGolpe.setText("Golpe usado");
            botonGolpe.setBackgroundResource(R.drawable.btn_gris);
        } else {
            botonGolpe.setText("Golpe x2");
            botonGolpe.setBackgroundResource(R.drawable.btn_amarillo);
        }
    }

    private void pintarDatos() {
        textoVidas.setText("Vidas " + Math.max(0, vidas) + "/" + VIDAS_INICIALES);
        textoAciertos.setText("Aciertos " + aciertos + "/" + META_ACIERTOS);
        textoCombo.setText("Combo " + combo);
        textoPuntos.setText("Pts " + puntos);
    }

    private void terminar(boolean gano, String motivo) {
        if (!jugando) return;
        jugando = false;
        esperando = false;
        handler.removeCallbacksAndMessages(null);
        barraTiempo.setValor(0f);
        actualizarBotonGolpe();

        int monedasBase = gano ? 35 + aciertos : Math.max(1, aciertos * 2);
        int xpBase = gano ? 40 : Math.max(1, aciertos * 2);

        ResultadoAccion r = motor.terminarMinijuego("reflejos", gano, puntos, monedasBase, xpBase);

        StringBuilder sb = new StringBuilder();
        sb.append(gano ? "¡GANASTE! " : "Perdiste. ").append(motivo).append('\n');
        sb.append("Puntos: ").append(puntos)
          .append("   ·   Aciertos: ").append(aciertos)
          .append("   ·   Combo máximo: ").append(comboMaximo).append('\n');
        sb.append("Récord: ").append(motor.getPartida().getRecordReflejos()).append(" pts\n");
        if (r.getMonedasGanadas() > 0) sb.append("+").append(r.getMonedasGanadas()).append(" monedas   ");
        if (r.getXpGanado() > 0) sb.append("+").append(r.getXpGanado()).append(" XP");
        String cambios = r.resumenCambios();
        if (!cambios.isEmpty()) sb.append('\n').append(cambios);
        if (r.subioNivel()) sb.append("\n¡Subiste al nivel ").append(r.getNivelNuevo()).append("!");
        for (Mision m : r.getMisionesCompletadas()) {
            sb.append("\nMisión lista: ").append(m.getTitulo());
        }

        textoResultado.setText(sb.toString());
        textoResultado.setVisibility(View.VISIBLE);
        botonRepetir.setVisibility(View.VISIBLE);

        if (gano) Retro.premio(this); else Retro.error(this);
    }

    @Override
    protected void onPause() {
        // El combate se pausa, no se pierde: apagar la pantalla o recibir una
        // llamada no debe costar la partida. La energía ya se cobró al entrar.
        esperando = false;
        handler.removeCallbacksAndMessages(null);
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Al volver se reanuda con una ronda nueva, sin castigar al jugador.
        if (jugando && !esperando) {
            handler.postDelayed(this::nuevaRonda, 600L);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
