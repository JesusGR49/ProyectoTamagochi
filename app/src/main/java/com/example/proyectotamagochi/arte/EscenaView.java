package com.example.proyectotamagochi.arte;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.RutaEvolucion;

/**
 * La vista donde vive la mascota: dibuja el escenario y encima al personaje
 * animado, cuadro a cuadro.
 *
 * <p>El escenario se guarda en un bitmap de cache porque no cambia casi nunca;
 * solo se redibuja al cambiar el tamano, el fondo o la decoracion. Lo unico que
 * se vuelve a dibujar en cada cuadro es el personaje, que es barato.
 */
public class EscenaView extends View {

    /** NINGUNO deja el fondo transparente: sirve para retratos y fichas. */
    public enum Fondo { PATIO, CUARTO, NINGUNO }

    /** Que tanto de la altura ocupa el personaje. */
    private static final float ALTURA_PERSONAJE = 0.60f;

    /** Pincel que usa el artista; queda sucio despues de cada figura. */
    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    /**
     * Pincel aparte y siempre limpio para pegar el escenario. Compartirlo con el
     * artista hacia que el fondo heredara el alfa del ultimo contorno dibujado
     * y se viera lavado.
     */
    private final Paint pincelFondo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Animador animador = new Animador();

    private Aspecto aspecto = new Aspecto();
    private EstadoAnimo estado = EstadoAnimo.NORMAL;
    private Fondo fondo = Fondo.PATIO;
    private Partida partida;

    private Bitmap cacheFondo;
    private boolean cacheSucio = true;
    private boolean activo;
    private boolean pausado;
    private float blanco;
    private float proporcionPersonaje = ALTURA_PERSONAJE;

    public EscenaView(Context context) {
        this(context, null);
    }

    public EscenaView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        pincel.setAntiAlias(true);
        pincelFondo.setAntiAlias(true);
        pincelFondo.setFilterBitmap(true);
        pincelFondo.setDither(true);
    }

    // ==================================================================
    //  Configuracion
    // ==================================================================

    public void configurar(Partida partida, EstadoAnimo estado) {
        this.partida = partida;
        this.estado = estado == null ? EstadoAnimo.NORMAL : estado;
        if (partida != null) {
            this.aspecto = Aspecto.de(partida);
        }
        invalidate();
    }

    /** Para retratos y fichas, donde no hay partida cargada. */
    public void configurarAspecto(Personaje personaje, int etapa, RutaEvolucion ruta,
                                  EstadoAnimo estado) {
        this.aspecto = Aspecto.de(personaje, etapa, ruta);
        this.estado = estado == null ? EstadoAnimo.NORMAL : estado;
        invalidate();
    }

    /** Congela la animacion en un cuadro: util para listas de retratos. */
    public void setPausado(boolean pausado) {
        this.pausado = pausado;
        invalidate();
    }

    /**
     * Blanquea al personaje, de 0 a 1. Se usa en el evento de evolucion para
     * convertirlo en silueta antes de revelar la forma nueva.
     */
    public void setBlanco(float blanco) {
        this.blanco = Math.max(0f, Math.min(1f, blanco));
        invalidate();
    }

    /** Que tanto de la altura ocupa el personaje (1 = toda). */
    public void setProporcionPersonaje(float proporcion) {
        this.proporcionPersonaje = Math.max(0.15f, Math.min(0.95f, proporcion));
        invalidate();
    }

    public void setFondo(Fondo nuevo) {
        if (nuevo != null && nuevo != fondo) {
            fondo = nuevo;
            cacheSucio = true;
            invalidate();
        }
    }

    public Fondo getFondo() {
        return fondo;
    }

    /** Hay que llamarlo cuando cambia la decoracion equipada. */
    public void refrescarEscenario() {
        cacheSucio = true;
        invalidate();
    }

    /** Dispara un gesto puntual, por ejemplo al darle de comer. */
    public void gesto(Animador.Comportamiento comportamiento) {
        animador.pedirGesto(comportamiento);
    }

    // ==================================================================
    //  Ciclo de vida
    // ==================================================================

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        activo = true;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        activo = false;
        soltarCache();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        activo = visibility == VISIBLE;
        if (activo) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        soltarCache();
        cacheSucio = true;
    }

    private void soltarCache() {
        if (cacheFondo != null) {
            cacheFondo.recycle();
            cacheFondo = null;
        }
    }

    // ==================================================================
    //  Dibujo
    // ==================================================================

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (fondo != Fondo.NINGUNO) dibujarEscenario(canvas, w, h);
        dibujarPersonaje(canvas, w, h);

        if (activo && !pausado) postInvalidateOnAnimation();
    }

    private void dibujarEscenario(Canvas canvas, int w, int h) {
        if (cacheFondo == null || cacheSucio
                || cacheFondo.getWidth() != w || cacheFondo.getHeight() != h) {
            soltarCache();
            try {
                cacheFondo = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError sinMemoria) {
                cacheFondo = null;
            }
            if (cacheFondo != null) {
                Canvas lienzo = new Canvas(cacheFondo);
                pintarEscenario(lienzo, w, h);
                cacheSucio = false;
            }
        }

        if (cacheFondo != null) {
            canvas.drawBitmap(cacheFondo, 0f, 0f, pincelFondo);
        } else {
            // Sin memoria para el cache: se dibuja directo.
            pintarEscenario(canvas, w, h);
        }
    }

    private void pintarEscenario(Canvas lienzo, int w, int h) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (fondo == Fondo.CUARTO) {
            FondoCuarto.dibujar(lienzo, p, w, h, partida);
        } else {
            FondoPatio.dibujar(lienzo, p, w, h);
        }
    }

    private void dibujarPersonaje(Canvas canvas, int w, int h) {
        Pose pose = animador.actualizar(SystemClock.uptimeMillis(), estado);

        float escala = (h * proporcionPersonaje) / ArtistaPersonaje.ALTO;
        float suelo;
        switch (fondo) {
            case CUARTO:  suelo = h * FondoCuarto.PISO_PERSONAJE; break;
            case NINGUNO: suelo = h * 0.98f; break;
            default:      suelo = h * 0.90f; break;
        }

        if (blanco > 0f) {
            int capa = canvas.saveLayer(0f, 0f, w, h, null);
            ArtistaPersonaje.dibujar(canvas, pincel, pose, aspecto, w / 2f, suelo, escala);
            canvas.drawColor(android.graphics.Color.argb(
                    (int) (255 * blanco), 255, 255, 255), PorterDuff.Mode.SRC_ATOP);
            canvas.restoreToCount(capa);
        } else {
            ArtistaPersonaje.dibujar(canvas, pincel, pose, aspecto, w / 2f, suelo, escala);
        }
    }
}
