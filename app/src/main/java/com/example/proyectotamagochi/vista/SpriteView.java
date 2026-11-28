package com.example.proyectotamagochi.vista;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Vista que pinta un {@link PixelGrid} con escalado entero y sin suavizado,
 * para que los pixeles se vean cuadrados como en una consola vieja.
 *
 * <p>Soporta varios cuadros de animacion que se alternan solos.
 */
public class SpriteView extends View {

    private Bitmap[] cuadros;
    private int cuadroActual;
    private long intervalo = 420L;
    private boolean animando;

    private final Paint pincel = new Paint();
    private final Rect destino = new Rect();

    private final Runnable latido = new Runnable() {
        @Override public void run() {
            if (!animando || cuadros == null || cuadros.length <= 1) return;
            cuadroActual = (cuadroActual + 1) % cuadros.length;
            invalidate();
            postDelayed(this, intervalo);
        }
    };

    public SpriteView(Context context) {
        this(context, null);
    }

    public SpriteView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        pincel.setAntiAlias(false);
        pincel.setFilterBitmap(false);
        pincel.setDither(false);
    }

    /** Un solo cuadro, sin animacion. */
    public void setSprite(PixelGrid grid) {
        detener();
        cuadros = grid == null ? null : new Bitmap[]{ grid.aBitmap() };
        cuadroActual = 0;
        invalidate();
    }

    /** Varios cuadros; arranca la animacion si hay mas de uno. */
    public void setCuadros(PixelGrid... grids) {
        detener();
        if (grids == null || grids.length == 0) {
            cuadros = null;
        } else {
            cuadros = new Bitmap[grids.length];
            for (int i = 0; i < grids.length; i++) {
                cuadros[i] = grids[i] == null ? null : grids[i].aBitmap();
            }
        }
        cuadroActual = 0;
        invalidate();
        if (cuadros != null && cuadros.length > 1) iniciar();
    }

    public void setIntervalo(long ms) {
        this.intervalo = Math.max(60L, ms);
    }

    public void iniciar() {
        if (animando || cuadros == null || cuadros.length <= 1) return;
        animando = true;
        postDelayed(latido, intervalo);
    }

    public void detener() {
        animando = false;
        removeCallbacks(latido);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        iniciar();
    }

    @Override
    protected void onDetachedFromWindow() {
        detener();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (cuadros == null) return;
        Bitmap bmp = cuadros[Math.min(cuadroActual, cuadros.length - 1)];
        if (bmp == null) return;

        int dispW = getWidth() - getPaddingLeft() - getPaddingRight();
        int dispH = getHeight() - getPaddingTop() - getPaddingBottom();
        if (dispW <= 0 || dispH <= 0) return;

        // Escala entera para que no se deformen los pixeles.
        int escala = Math.min(dispW / bmp.getWidth(), dispH / bmp.getHeight());
        if (escala < 1) escala = 1;

        int w = bmp.getWidth() * escala;
        int h = bmp.getHeight() * escala;
        int left = getPaddingLeft() + (dispW - w) / 2;
        int top = getPaddingTop() + (dispH - h) / 2;

        destino.set(left, top, left + w, top + h);
        canvas.drawBitmap(bmp, null, destino, pincel);
    }
}
