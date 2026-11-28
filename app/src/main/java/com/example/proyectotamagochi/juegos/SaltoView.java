package com.example.proyectotamagochi.juegos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.proyectotamagochi.arte.ArtistaPersonaje;
import com.example.proyectotamagochi.arte.Aspecto;
import com.example.proyectotamagochi.arte.Pincel;
import com.example.proyectotamagochi.arte.Pose;
import com.example.proyectotamagochi.modelo.Partida;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Minijuego 4: "Brinca el recreo".
 *
 * <p>La mascota rebota sola; el jugador solo la mueve de lado arrastrando el
 * dedo. Hay que subir saltando de plataforma en plataforma sin caerse.
 *
 * <p>El mundo usa coordenadas donde <b>menos y es mas alto</b>, igual que la
 * pantalla, y una camara que sigue al personaje cuando pasa del tercio superior.
 */
public class SaltoView extends View implements MiniJuego {

    private static final float META_METROS = 50f;
    /** Cuantos pixeles de mundo mide un metro, en proporcion a la altura. */
    private static final float PIXELES_POR_METRO = 0.10f;

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private final Pose pose = new Pose();

    private Aspecto aspecto = new Aspecto();
    private Escucha escucha;

    private boolean jugando;
    private long ultimoCuadro;

    // Jugador en coordenadas de mundo
    private float jugadorX;     // 0..1 del ancho
    private float jugadorY;     // pixeles de mundo
    private float velY;
    private float destinoX = 0.5f;
    private float camara;

    private float alturaMaxima;     // en pixeles de mundo, positivo hacia arriba
    private int metros;
    private int saltos;
    private float aplastar;         // 0..1, para el squash al rebotar

    private final List<Plataforma> plataformas = new ArrayList<>();
    private float ultimaPlataformaY;

    private static class Plataforma {
        float x;        // centro, 0..1
        float ancho;    // fraccion del ancho
        float y;        // mundo
        boolean resorte;
        boolean movil;
        float velX;
    }

    public SaltoView(Context context) {
        this(context, null);
    }

    public SaltoView(Context context, @Nullable AttributeSet attrs) {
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
        int h = Math.max(1, getHeight());

        plataformas.clear();
        jugadorX = 0.5f;
        destinoX = 0.5f;
        jugadorY = 0f;
        velY = 0f;
        camara = -h * 0.6f;
        alturaMaxima = 0f;
        metros = 0;
        saltos = 0;
        aplastar = 0f;

        // Plataforma de arranque justo debajo del personaje
        Plataforma base = new Plataforma();
        base.x = 0.5f;
        base.ancho = 0.34f;
        base.y = h * 0.10f;
        plataformas.add(base);
        ultimaPlataformaY = base.y;

        // Se llena la pantalla inicial
        generarHastaArriba(h);

        ultimoCuadro = SystemClock.uptimeMillis();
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
            destinoX = Math.max(0f, Math.min(1f, evento.getX() / Math.max(1f, getWidth())));
            return true;
        }
        return super.onTouchEvent(evento);
    }

    // ==================================================================

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        long ahora = SystemClock.uptimeMillis();
        float dt = Math.min(0.045f, (ahora - ultimoCuadro) / 1000f);
        ultimoCuadro = ahora;

        cielo(canvas, w, h);

        if (jugando) simular(dt, w, h);

        for (Plataforma p : plataformas) {
            float py = p.y - camara;
            if (py < -h * 0.1f || py > h * 1.1f) continue;
            dibujarPlataforma(canvas, p, w, h, py);
        }

        dibujarJugador(canvas, w, h);
        marcador(canvas, w, h);

        if (jugando) postInvalidateOnAnimation();
    }

    private void simular(float dt, int w, int h) {
        float gravedad = h * 3.2f;
        float impulso = -h * 1.45f;
        float impulsoResorte = -h * 2.05f;

        // Movimiento lateral: sigue al dedo
        jugadorX = Pincel.lerp(jugadorX, destinoX, Math.min(1f, dt * 9f));
        if (jugadorX < 0f) jugadorX += 1f;
        if (jugadorX > 1f) jugadorX -= 1f;

        float antesY = jugadorY;
        velY += gravedad * dt;
        jugadorY += velY * dt;

        // Rebote al caer sobre una plataforma
        if (velY > 0f) {
            float radio = w * 0.085f;
            for (Plataforma p : plataformas) {
                float mitad = p.ancho * w / 2f;
                float dx = Math.abs((jugadorX - p.x) * w);
                boolean cruzo = antesY <= p.y && jugadorY >= p.y;
                if (cruzo && dx < mitad + radio * 0.35f) {
                    jugadorY = p.y;
                    velY = p.resorte ? impulsoResorte : impulso;
                    aplastar = 1f;
                    saltos++;
                    com.example.proyectotamagochi.vista.Retro.vibrar(getContext(),
                            p.resorte ? 26 : 10);
                    break;
                }
            }
        }

        aplastar = Math.max(0f, aplastar - dt * 4.5f);

        // Plataformas moviles
        for (Plataforma p : plataformas) {
            if (!p.movil) continue;
            p.x += p.velX * dt;
            if (p.x < p.ancho / 2f + 0.03f || p.x > 1f - p.ancho / 2f - 0.03f) {
                p.velX = -p.velX;
                p.x = Math.max(p.ancho / 2f + 0.03f, Math.min(1f - p.ancho / 2f - 0.03f, p.x));
            }
        }

        // La camara sube cuando el personaje pasa del tercio superior
        float limite = jugadorY - h * 0.42f;
        if (limite < camara) camara = limite;

        float subido = -jugadorY;
        if (subido > alturaMaxima) {
            alturaMaxima = subido;
            int nuevos = (int) (alturaMaxima / (h * PIXELES_POR_METRO));
            if (nuevos != metros) {
                metros = nuevos;
                avisarDatos();
            }
        }

        generarHastaArriba(h);
        limpiarAbajo(h);

        if (metros >= META_METROS) {
            terminar(true, "Subiste " + metros + " metros.");
            return;
        }
        // Se cayo fuera de la pantalla
        if (jugadorY - camara > h * 1.08f) {
            terminar(false, "Te caíste.");
        }
    }

    /** Crea plataformas nuevas arriba de la camara conforme se sube. */
    private void generarHastaArriba(int h) {
        float techo = camara - h * 0.35f;
        while (ultimaPlataformaY > techo) {
            float separacion = h * (0.15f + rnd.nextFloat() * 0.09f);
            ultimaPlataformaY -= separacion;

            Plataforma p = new Plataforma();
            p.ancho = 0.20f + rnd.nextFloat() * 0.14f;
            p.x = p.ancho / 2f + 0.04f + rnd.nextFloat() * (1f - p.ancho - 0.08f);
            p.y = ultimaPlataformaY;
            p.resorte = rnd.nextInt(100) < 16;

            // A partir de cierta altura algunas se mueven
            float subido = -ultimaPlataformaY;
            if (subido > h * 1.6f && rnd.nextInt(100) < 22) {
                p.movil = true;
                p.velX = (rnd.nextBoolean() ? 1f : -1f) * (0.07f + rnd.nextFloat() * 0.07f);
            }
            plataformas.add(p);
        }
    }

    private void limpiarAbajo(int h) {
        Iterator<Plataforma> it = plataformas.iterator();
        while (it.hasNext()) {
            if (it.next().y - camara > h * 1.4f) it.remove();
        }
    }

    private void terminar(boolean gano, String motivo) {
        if (!jugando) return;
        jugando = false;
        if (escucha != null) escucha.alTerminar(gano, metros * 10, motivo);
    }

    private void avisarDatos() {
        if (escucha == null) return;
        escucha.alActualizar(
                "Altura " + metros + " m",
                "Meta " + (int) META_METROS + " m",
                "Saltos " + saltos);
    }

    // ==================================================================
    //  Pintura
    // ==================================================================

    private void cielo(Canvas c, int w, int h) {
        // El cielo se va oscureciendo conforme se sube.
        float t = Math.min(1f, alturaMaxima / (h * 5f));
        int arriba = Pincel.mezclar(0xFF6FC3EC, 0xFF2A2E6B, t);
        int abajo = Pincel.mezclar(0xFFCDEFFB, 0xFF6A5FA8, t);

        pincel.reset();
        pincel.setAntiAlias(true);
        pincel.setShader(Pincel.vertical(new RectF(0, 0, w, h), arriba, abajo));
        c.drawRect(0, 0, w, h, pincel);
        pincel.setShader(null);

        // Nubes que se desplazan con la camara
        pincel.setColor(Pincel.conAlfa(0xFFFFFFFF, 0.55f - 0.35f * t));
        for (int i = 0; i < 5; i++) {
            float mundoY = -i * h * 0.75f - h * 0.3f;
            float y = mundoY - camara;
            y = ((y % (h * 3.75f)) + h * 3.75f) % (h * 3.75f) - h * 0.4f;
            float x = w * (0.15f + 0.19f * i);
            c.drawCircle(x, y, h * 0.040f, pincel);
            c.drawCircle(x + h * 0.035f, y + h * 0.010f, h * 0.030f, pincel);
            c.drawCircle(x - h * 0.034f, y + h * 0.012f, h * 0.026f, pincel);
        }

        // Estrellitas cuando ya se subio alto
        if (t > 0.35f) {
            pincel.setColor(Pincel.conAlfa(0xFFFFFFFF, (t - 0.35f) * 1.3f));
            for (int i = 0; i < 14; i++) {
                float x = w * ((i * 37 % 100) / 100f);
                float y = ((i * 53 % 100) / 100f) * h;
                c.drawCircle(x, y, h * 0.004f, pincel);
            }
        }
    }

    private void dibujarPlataforma(Canvas c, Plataforma p, int w, int h, float py) {
        float mitad = p.ancho * w / 2f;
        float grosor = h * 0.022f;
        float cx = p.x * w;

        RectF caja = new RectF(cx - mitad, py - grosor / 2f, cx + mitad, py + grosor / 2f);

        int claro = p.movil ? 0xFF8FA8E8 : 0xFF7ACB6B;
        int oscuro = p.movil ? 0xFF4F66B8 : 0xFF3F8246;
        Pincel.bloque(c, pincel, caja, grosor * 0.5f, claro, oscuro);

        // Filo de luz arriba
        Pincel.brillo(c, pincel, cx - mitad * 0.35f, py - grosor * 0.22f,
                mitad * 0.42f, grosor * 0.14f, 0.35f, 0f);

        if (p.resorte) {
            float rw = h * 0.030f;
            float rh = h * 0.030f;
            pincel.reset();
            pincel.setAntiAlias(true);
            pincel.setStyle(Paint.Style.STROKE);
            pincel.setStrokeWidth(Math.max(2f, h * 0.006f));
            pincel.setColor(0xFFC9CEDA);
            for (int i = 0; i < 3; i++) {
                float y = py - grosor / 2f - rh * (0.22f + i * 0.26f);
                c.drawLine(cx - rw * 0.42f, y, cx + rw * 0.42f, y + rh * 0.12f, pincel);
            }
            Pincel.bloque(c, pincel,
                    new RectF(cx - rw * 0.55f, py - grosor / 2f - rh, cx + rw * 0.55f,
                            py - grosor / 2f - rh * 0.72f),
                    rh * 0.12f, 0xFFFF6FA5, 0xFFC02E78);
        }
    }

    private void dibujarJugador(Canvas c, int w, int h) {
        pose.reiniciar();

        // Squash al tocar plataforma, stretch al subir
        float s = aplastar;
        pose.escalaX = 1f + s * 0.22f - (velY < 0 ? 0.06f : 0f);
        pose.escalaY = 1f - s * 0.22f + (velY < 0 ? 0.08f : 0f);

        boolean subiendo = velY < 0;
        pose.brazoIzq = subiendo ? -118f : -32f;
        pose.brazoDer = subiendo ? -118f : -32f;
        pose.pasoIzq = subiendo ? 9f : -5f;
        pose.pasoDer = subiendo ? -9f : 5f;
        pose.boca = 0.9f;
        pose.bocaAbierta = subiendo ? 0.5f : 0.2f;
        pose.aperturaOjos = 1f;
        pose.rubor = 0.7f;
        pose.miradaY = subiendo ? -0.4f : 0.3f;
        pose.direccion = destinoX >= jugadorX ? 1f : -1f;

        float escala = (h * 0.185f) / ArtistaPersonaje.ALTO;
        float py = jugadorY - camara;
        float px = jugadorX * w;

        ArtistaPersonaje.dibujar(c, pincel, pose, aspecto, px, py, escala);

        // Copia en el otro borde, para que el cruce de pantalla se vea claro
        if (px < w * 0.12f) {
            ArtistaPersonaje.dibujar(c, pincel, pose, aspecto, px + w, py, escala);
        } else if (px > w * 0.88f) {
            ArtistaPersonaje.dibujar(c, pincel, pose, aspecto, px - w, py, escala);
        }
    }

    private void marcador(Canvas c, int w, int h) {
        pincel.reset();
        pincel.setAntiAlias(true);
        pincel.setColor(0x55000000);
        c.drawRect(0, 0, w, h * 0.065f, pincel);

        pincel.setColor(0xFFFFFFFF);
        pincel.setFakeBoldText(true);
        pincel.setTextSize(h * 0.040f);
        c.drawText(metros + " m", w * 0.03f, h * 0.048f, pincel);

        // Barra de avance hacia la meta
        float ancho = w * 0.45f;
        float x0 = w - ancho - w * 0.03f;
        float y0 = h * 0.022f;
        pincel.setColor(0x66FFFFFF);
        c.drawRect(x0, y0, x0 + ancho, y0 + h * 0.018f, pincel);
        pincel.setColor(0xFF4CD964);
        c.drawRect(x0, y0, x0 + ancho * Math.min(1f, metros / META_METROS),
                y0 + h * 0.018f, pincel);
        pincel.setFakeBoldText(false);
    }
}
