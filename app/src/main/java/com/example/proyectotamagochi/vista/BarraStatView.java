package com.example.proyectotamagochi.vista;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Barra segmentada estilo consola: casillas cuadradas que se llenan,
 * no una barra lisa. Parpadea en rojo cuando el valor es critico.
 */
public class BarraStatView extends View {

    private static final int SEGMENTOS = 20;

    private float valor = 70f;
    private int color = 0xFF4CD964;
    private boolean critico;
    /**
     * Solo las barras de bienestar avisan en rojo cuando van bajas. La barra de
     * experiencia y las de avance de misiones empiezan vacias por naturaleza,
     * asi que no deben pintarse de rojo.
     */
    private boolean avisaCritico = true;

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float densidad;

    public BarraStatView(Context context) {
        this(context, null);
    }

    public BarraStatView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        densidad = getResources().getDisplayMetrics().density;
        pincel.setStyle(Paint.Style.FILL);
    }

    public void setValor(float v) {
        float nuevo = Math.max(0f, Math.min(100f, v));
        if (nuevo != valor) {
            valor = nuevo;
            invalidate();
        }
        setCritico(avisaCritico && nuevo < 20f);
    }

    /** Apaga el aviso rojo: para la barra de XP y las de misiones. */
    public void setAvisaCritico(boolean avisa) {
        this.avisaCritico = avisa;
        setCritico(avisa && valor < 20f);
    }

    public void setColor(int c) {
        if (c != color) {
            color = c;
            invalidate();
        }
    }

    private void setCritico(boolean c) {
        if (c != critico) {
            critico = c;
            invalidate();
        }
    }

    public float getValor() { return valor; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int alto = (int) (14 * densidad);
        int w = resolveSize((int) (120 * densidad), widthMeasureSpec);
        int h = resolveSize(alto, heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float borde = Math.max(2f, 2 * densidad);

        // Marco oscuro
        pincel.setColor(0xFF07080F);
        canvas.drawRect(0, 0, w, h, pincel);

        // Fondo hundido
        pincel.setColor(0xFF141733);
        canvas.drawRect(borde, borde, w - borde, h - borde, pincel);

        float areaW = w - borde * 2;
        float areaH = h - borde * 2;
        if (areaW <= 0 || areaH <= 0) return;

        float hueco = Math.max(1f, densidad);
        float anchoSeg = (areaW - hueco * (SEGMENTOS - 1)) / SEGMENTOS;
        if (anchoSeg <= 0) return;

        int llenos = (int) Math.ceil(valor / 100f * SEGMENTOS);
        if (valor > 0 && llenos == 0) llenos = 1;

        int colorRelleno = critico ? 0xFFE8463A : color;

        for (int i = 0; i < SEGMENTOS; i++) {
            float x = borde + i * (anchoSeg + hueco);
            if (i < llenos) {
                pincel.setColor(colorRelleno);
                canvas.drawRect(x, borde, x + anchoSeg, h - borde, pincel);
                // Brillo arriba
                pincel.setColor(aclarar(colorRelleno));
                canvas.drawRect(x, borde, x + anchoSeg, borde + areaH * 0.33f, pincel);
            } else {
                pincel.setColor(0xFF1E2244);
                canvas.drawRect(x, borde, x + anchoSeg, h - borde, pincel);
            }
        }
    }

    private static int aclarar(int c) {
        int a = (c >>> 24) & 0xFF;
        int r = Math.min(255, ((c >> 16) & 0xFF) + 60);
        int g = Math.min(255, ((c >> 8) & 0xFF) + 60);
        int b = Math.min(255, (c & 0xFF) + 60);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
