package com.example.proyectotamagochi.juegos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.proyectotamagochi.arte.Animador;
import com.example.proyectotamagochi.arte.ArtistaPersonaje;
import com.example.proyectotamagochi.arte.Aspecto;
import com.example.proyectotamagochi.arte.Pincel;
import com.example.proyectotamagochi.arte.Pose;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Partida;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Minijuego 3: "Lonchera voladora".
 *
 * <p>Caen cosas del cielo y hay que moverse con el dedo para atrapar la comida
 * y esquivar la basura. Tres vidas, 60 segundos, y se gana con 250 puntos.
 *
 * <p>La dificultad sube sola: cada 10 segundos caen mas seguido y mas rapido.
 */
public class AtraparView extends View implements MiniJuego {

    // Tipos que caen
    private static final int SANDWICH = 0;
    private static final int PALETA   = 1;
    private static final int LECHE    = 2;
    private static final int BASURA   = 3;
    private static final int ZAPATO   = 4;
    private static final int TIPOS_BUENOS = 3;

    private static final long DURACION = 60000L;
    private static final int VIDAS = 3;
    private static final int META = 250;
    /** Altura relativa donde la lonchera atrapa las cosas. */
    private static final float LINEA_ATRAPE = 0.86f;

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private final Animador animador = new Animador();

    private Aspecto aspecto = new Aspecto();
    private Escucha escucha;

    private boolean jugando;
    private long ultimoCuadro;
    private long inicioMs;
    private long proximoSuelto;

    /** Posicion del jugador de 0 a 1 y hacia donde se mueve. */
    private float jugadorX = 0.5f;
    private float destinoX = 0.5f;

    private int puntos;
    private int vidas;
    private int combo;
    private int comboMaximo;
    private int atrapados;

    private final List<Cosa> cosas = new ArrayList<>();

    /** Mensajes flotantes de "+10" o "fallaste". */
    private final List<Aviso> avisos = new ArrayList<>();

    private static class Cosa {
        float x;        // 0..1
        float y;        // pixeles
        float vel;      // pixeles por segundo
        float giro;
        float giroVel;
        int tipo;
    }

    private static class Aviso {
        float x, y;
        float vida;     // segundos restantes
        String texto;
        int color;
    }

    public AtraparView(Context context) {
        this(context, null);
    }

    public AtraparView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        pincel.setAntiAlias(true);
    }

    public void configurar(Partida partida) {
        if (partida != null) {
            aspecto = Aspecto.de(partida);
        }
        invalidate();
    }

    // ==================================================================
    //  Ciclo del juego
    // ==================================================================

    @Override
    public void setEscucha(Escucha escucha) {
        this.escucha = escucha;
    }

    @Override
    public boolean estaJugando() {
        return jugando;
    }

    @Override
    public void iniciar() {
        cosas.clear();
        avisos.clear();
        puntos = 0;
        vidas = VIDAS;
        combo = 0;
        comboMaximo = 0;
        atrapados = 0;
        jugadorX = 0.5f;
        destinoX = 0.5f;
        inicioMs = SystemClock.uptimeMillis();
        ultimoCuadro = inicioMs;
        proximoSuelto = inicioMs + 500;
        jugando = true;
        avisarDatos();
        invalidate();
    }

    @Override
    public void detener() {
        jugando = false;
    }

    @Override
    protected void onDetachedFromWindow() {
        detener();
        super.onDetachedFromWindow();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent evento) {
        if (!jugando) return false;
        int accion = evento.getActionMasked();
        if (accion == MotionEvent.ACTION_DOWN || accion == MotionEvent.ACTION_MOVE) {
            destinoX = Math.max(0.08f, Math.min(0.92f, evento.getX() / Math.max(1f, getWidth())));
            return true;
        }
        return super.onTouchEvent(evento);
    }

    // ==================================================================
    //  Dibujo y simulacion
    // ==================================================================

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        long ahora = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, (ahora - ultimoCuadro) / 1000f);
        ultimoCuadro = ahora;

        fondo(canvas, w, h);

        if (jugando) {
            simular(dt, ahora, w, h);
        }

        for (Cosa c : cosas) {
            dibujarCosa(canvas, c.tipo, c.x * w, c.y, h * 0.045f, c.giro);
        }

        dibujarJugador(canvas, w, h, ahora);
        dibujarAvisos(canvas, w, h, dt);

        if (jugando) postInvalidateOnAnimation();
    }

    private void simular(float dt, long ahora, int w, int h) {
        // El jugador persigue al dedo con suavidad.
        jugadorX = Pincel.lerp(jugadorX, destinoX, Math.min(1f, dt * 11f));

        float transcurrido = (ahora - inicioMs) / 1000f;
        float dificultad = 1f + transcurrido / 22f;

        // Soltar cosas nuevas
        if (ahora >= proximoSuelto) {
            soltar(h, dificultad);
            long espera = (long) (640 / dificultad);
            proximoSuelto = ahora + Math.max(220L, espera) + rnd.nextInt(180);
        }

        float lineaAtrape = h * LINEA_ATRAPE;
        float radio = h * 0.045f;

        Iterator<Cosa> it = cosas.iterator();
        while (it.hasNext()) {
            Cosa c = it.next();
            c.y += c.vel * dt;
            c.giro += c.giroVel * dt;

            boolean enLinea = c.y >= lineaAtrape - radio && c.y <= lineaAtrape + radio * 1.6f;
            if (enLinea && Math.abs(c.x - jugadorX) < 0.085f) {
                atrapar(c, w, h);
                it.remove();
                continue;
            }
            if (c.y > h + radio * 2f) {
                if (c.tipo < TIPOS_BUENOS) {
                    combo = 0;      // se escapo comida: se pierde el combo
                }
                it.remove();
            }
        }

        if (vidas <= 0) {
            terminar(false, "Te quedaste sin vidas.");
            return;
        }
        if (puntos >= META) {
            terminar(true, "Llegaste a " + META + " puntos.");
            return;
        }
        if (ahora - inicioMs >= DURACION) {
            terminar(puntos >= META, "Se acabo el tiempo.");
        }
    }

    private void soltar(int h, float dificultad) {
        Cosa c = new Cosa();
        c.x = 0.10f + rnd.nextFloat() * 0.80f;
        c.y = -h * 0.06f;
        c.vel = h * (0.42f + rnd.nextFloat() * 0.18f) * dificultad;
        c.giroVel = (rnd.nextFloat() - 0.5f) * 140f;
        // Una de cada cuatro cosas es basura.
        c.tipo = rnd.nextInt(100) < 22
                ? (BASURA + rnd.nextInt(2))
                : rnd.nextInt(TIPOS_BUENOS);
        cosas.add(c);
    }

    private void atrapar(Cosa c, int w, int h) {
        if (c.tipo < TIPOS_BUENOS) {
            combo++;
            comboMaximo = Math.max(comboMaximo, combo);
            atrapados++;
            int ganado = 10 + Math.min(20, combo * 2);
            puntos += ganado;
            aviso(c.x * w, c.y, "+" + ganado, 0xFF4CD964);
            com.example.proyectotamagochi.vista.Retro.vibrar(getContext(), 12);
            animador.pedirGesto(Animador.Comportamiento.BRINCAR);
        } else {
            vidas--;
            combo = 0;
            puntos = Math.max(0, puntos - 15);
            aviso(c.x * w, c.y, "¡Basura!", 0xFFE8463A);
            com.example.proyectotamagochi.vista.Retro.error(getContext());
        }
        avisarDatos();
    }

    private void terminar(boolean gano, String motivo) {
        if (!jugando) return;
        jugando = false;
        if (escucha != null) escucha.alTerminar(gano, puntos, motivo);
    }

    private void avisarDatos() {
        if (escucha == null) return;
        long restante = Math.max(0, DURACION - (SystemClock.uptimeMillis() - inicioMs));
        escucha.alActualizar(
                "Puntos " + puntos + "/" + META,
                "Vidas " + Math.max(0, vidas) + "/" + VIDAS,
                "Tiempo " + (restante / 1000) + "s");
    }

    private void aviso(float x, float y, String texto, int color) {
        Aviso a = new Aviso();
        a.x = x;
        a.y = y;
        a.vida = 0.9f;
        a.texto = texto;
        a.color = color;
        avisos.add(a);
    }

    // ==================================================================
    //  Pintura
    // ==================================================================

    private void fondo(Canvas c, int w, int h) {
        float suelo = h * 0.93f;
        pincel.reset();
        pincel.setAntiAlias(true);
        pincel.setShader(Pincel.vertical(new RectF(0, 0, w, suelo), 0xFF6FC3EC, 0xFFCDEFFB));
        c.drawRect(0, 0, w, suelo, pincel);
        pincel.setShader(null);

        pincel.setShader(Pincel.vertical(new RectF(0, suelo, w, h), 0xFF6CB760, 0xFF3F8246));
        c.drawRect(0, suelo, w, h, pincel);
        pincel.setShader(null);

        // Nubecitas de adorno
        pincel.setColor(0x88FFFFFF);
        c.drawCircle(w * 0.18f, h * 0.12f, h * 0.045f, pincel);
        c.drawCircle(w * 0.24f, h * 0.11f, h * 0.035f, pincel);
        c.drawCircle(w * 0.78f, h * 0.20f, h * 0.038f, pincel);

        // Linea de atrape, a la altura de la lonchera
        pincel.setColor(0x33FFFFFF);
        c.drawRect(0, h * LINEA_ATRAPE, w, h * LINEA_ATRAPE + Math.max(1.5f, h * 0.003f), pincel);
    }

    private void dibujarJugador(Canvas c, int w, int h, long ahora) {
        EstadoAnimo animo = vidas <= 1 ? EstadoAnimo.TRISTE : EstadoAnimo.FELIZ;
        Pose pose = animador.actualizar(ahora, animo);
        // En el juego no camina sola: la mueve el jugador.
        pose.x = 0f;
        pose.direccion = 1f;

        float escala = (h * 0.25f) / ArtistaPersonaje.ALTO;
        ArtistaPersonaje.dibujar(c, pincel, pose, aspecto, jugadorX * w, h * 0.95f, escala);

        // Lonchera abierta entre las manos
        float lw = h * 0.105f;
        float lh = h * 0.042f;
        float lx = jugadorX * w;
        float ly = h * LINEA_ATRAPE;
        Pincel.bloque(c, pincel, new RectF(lx - lw / 2f, ly - lh * 0.4f, lx + lw / 2f, ly + lh * 0.6f),
                lh * 0.3f, 0xFFE8554A, 0xFF9E2419);
        Pincel.bloque(c, pincel, new RectF(lx - lw * 0.56f, ly - lh * 0.55f, lx + lw * 0.56f, ly - lh * 0.2f),
                lh * 0.2f, 0xFFF9F2E2, 0xFFD6C9B0);
    }

    private void dibujarAvisos(Canvas c, int w, int h, float dt) {
        pincel.reset();
        pincel.setAntiAlias(true);
        pincel.setTextAlign(Paint.Align.CENTER);
        pincel.setFakeBoldText(true);
        pincel.setTextSize(h * 0.045f);

        Iterator<Aviso> it = avisos.iterator();
        while (it.hasNext()) {
            Aviso a = it.next();
            a.vida -= dt;
            if (a.vida <= 0f) {
                it.remove();
                continue;
            }
            a.y -= h * 0.35f * dt;
            pincel.setColor(Pincel.conAlfa(a.color, Math.min(1f, a.vida * 1.4f)));
            c.drawText(a.texto, a.x, a.y, pincel);
        }
        pincel.setTextAlign(Paint.Align.LEFT);
        pincel.setFakeBoldText(false);
    }

    /** Dibuja una cosa que cae, girando un poco. */
    private void dibujarCosa(Canvas c, int tipo, float cx, float cy, float r, float giro) {
        c.save();
        c.translate(cx, cy);
        c.rotate(giro);

        switch (tipo) {
            case SANDWICH:
                Pincel.bloque(c, pincel, new RectF(-r, -r * 0.62f, r, -r * 0.12f), r * 0.22f,
                        0xFFF2CE87, 0xFFCFA256);
                Pincel.bloque(c, pincel, new RectF(-r, -r * 0.14f, r, r * 0.12f), r * 0.1f,
                        0xFF72C765, 0xFF479B45);
                Pincel.bloque(c, pincel, new RectF(-r, r * 0.08f, r, r * 0.30f), r * 0.1f,
                        0xFFE8956E, 0xFFBF6A47);
                Pincel.bloque(c, pincel, new RectF(-r, r * 0.26f, r, r * 0.74f), r * 0.22f,
                        0xFFF2CE87, 0xFFCFA256);
                break;

            case PALETA:
                Pincel.capsula(c, pincel, new RectF(-r * 0.14f, r * 0.15f, r * 0.14f, r * 0.95f),
                        0xFFC89A5E, 0x44140F1C);
                Pincel.bloque(c, pincel, new RectF(-r * 0.6f, -r * 0.95f, r * 0.6f, r * 0.25f),
                        r * 0.3f, 0xFF5BE0D4, 0xFF17A99C);
                Pincel.bloque(c, pincel, new RectF(-r * 0.6f, -r * 0.95f, r * 0.6f, -r * 0.45f),
                        r * 0.3f, 0xFFFF86B4, 0xFFD2457E);
                break;

            case LECHE: {
                Path techo = new Path();
                techo.moveTo(-r * 0.55f, -r * 0.45f);
                techo.lineTo(0f, -r * 0.95f);
                techo.lineTo(r * 0.55f, -r * 0.45f);
                techo.close();
                Pincel.relleno(c, pincel, techo, 0xFF6FA8E8);
                Pincel.bloque(c, pincel, new RectF(-r * 0.55f, -r * 0.45f, r * 0.55f, r * 0.85f),
                        r * 0.12f, 0xFFFAFAFF, 0xFFCBD2E0);
                Pincel.bloque(c, pincel, new RectF(-r * 0.4f, -r * 0.1f, r * 0.4f, r * 0.42f),
                        r * 0.08f, 0xFF6FA8E8, 0xFF3C77BC);
                break;
            }

            case ZAPATO: {
                Path z = new Path();
                z.moveTo(-r * 0.8f, r * 0.5f);
                z.lineTo(-r * 0.6f, -r * 0.4f);
                z.lineTo(-r * 0.1f, -r * 0.45f);
                z.cubicTo(r * 0.3f, -r * 0.4f, r * 0.9f, r * 0.0f, r * 0.9f, r * 0.5f);
                z.close();
                Pincel.rellenoDegradado(c, pincel, z,
                        Pincel.vertical(new RectF(-r, -r * 0.5f, r, r * 0.6f), 0xFF8A6A4A, 0xFF4E3621));
                Pincel.bloque(c, pincel, new RectF(-r * 0.85f, r * 0.42f, r * 0.95f, r * 0.68f),
                        r * 0.1f, 0xFF3A2A1C, 0xFF241A11);
                break;
            }

            case BASURA:
            default: {
                Path bolsa = new Path();
                bolsa.moveTo(-r * 0.65f, r * 0.8f);
                bolsa.cubicTo(-r * 0.95f, -r * 0.2f, -r * 0.4f, -r * 0.85f, 0f, -r * 0.8f);
                bolsa.cubicTo(r * 0.4f, -r * 0.85f, r * 0.95f, -r * 0.2f, r * 0.65f, r * 0.8f);
                bolsa.close();
                Pincel.rellenoDegradado(c, pincel, bolsa,
                        Pincel.vertical(new RectF(-r, -r, r, r), 0xFF5D6470, 0xFF2E3440));
                pincel.reset();
                pincel.setAntiAlias(true);
                pincel.setColor(0x66FFFFFF);
                c.drawCircle(-r * 0.25f, -r * 0.2f, r * 0.12f, pincel);
                c.drawCircle(r * 0.2f, r * 0.25f, r * 0.09f, pincel);
                break;
            }
        }

        c.restore();
    }
}
