package com.example.proyectotamagochi.arte;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.SlotDecoracion;

/**
 * El cuarto de la mascota: pared con tapiz, ventana, piso de duela y una mesa.
 * Encima se colocan las decoraciones equipadas en sus tres lugares fijos.
 */
public final class FondoCuarto {

    /** Altura relativa donde se para el personaje. */
    public static final float PISO_PERSONAJE = 0.90f;

    private static final float PARED_FIN = 0.70f;
    private static final float ZOCLO_FIN = 0.745f;

    // Lugares fijos de la decoracion (proporciones de la vista).
    private static final float PARED_CX = 0.23f, PARED_BASE = 0.45f, PARED_TAM = 0.26f;
    private static final float MESA_CX  = 0.805f, MESA_BASE = 0.695f, MESA_TAM = 0.20f;
    private static final float SUELO_CX = 0.27f, SUELO_BASE = 0.955f, SUELO_TAM = 0.155f;

    private FondoCuarto() { }

    public static void dibujar(Canvas c, Paint p, float w, float h, Partida partida) {
        pared(c, p, w, h);
        ventana(c, p, w, h);
        zoclo(c, p, w, h);
        piso(c, p, w, h);

        if (partida != null) {
            String pared = partida.getInventario().equipadoEn(SlotDecoracion.PARED);
            ArtistaDecoracion.dibujar(c, p, pared, w * PARED_CX, h * PARED_BASE, h * PARED_TAM);

            String suelo = partida.getInventario().equipadoEn(SlotDecoracion.SUELO);
            ArtistaDecoracion.dibujar(c, p, suelo, w * SUELO_CX, h * SUELO_BASE, h * SUELO_TAM);
        }

        mesa(c, p, w, h);

        if (partida != null) {
            String mesa = partida.getInventario().equipadoEn(SlotDecoracion.MESA);
            ArtistaDecoracion.dibujar(c, p, mesa, w * MESA_CX, h * MESA_BASE, h * MESA_TAM);
        }
    }

    // ==================================================================

    private static void pared(Canvas c, Paint p, float w, float h) {
        float fin = h * PARED_FIN;
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(new RectF(0, 0, w, fin), 0xFF6B5FA8, 0xFF4A4080));
        c.drawRect(0, 0, w, fin, p);
        p.setShader(null);

        // Rayas verticales del tapiz
        p.setColor(0x22FFFFFF);
        float paso = w * 0.075f;
        for (float x = 0; x < w; x += paso) {
            c.drawRect(x, 0, x + paso * 0.42f, fin, p);
        }

        // Luz que cae desde la ventana
        p.setShader(Pincel.resplandor(w * 0.80f, h * 0.22f, h * 0.55f, 0xFFFFF0C0, 0.20f));
        c.drawRect(0, 0, w, fin, p);
        p.setShader(null);
    }

    private static void ventana(Canvas c, Paint p, float w, float h) {
        float cx = w * 0.80f;
        float cy = h * 0.24f;
        float ww = w * 0.26f;
        float hh = h * 0.28f;
        RectF marco = new RectF(cx - ww / 2f, cy - hh / 2f, cx + ww / 2f, cy + hh / 2f);

        Pincel.bloque(c, p, marco, h * 0.012f, 0xFF8A6A42, 0xFF5E4428);

        RectF vidrio = new RectF(marco.left + w * 0.015f, marco.top + h * 0.016f,
                marco.right - w * 0.015f, marco.bottom - h * 0.016f);
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(vidrio, 0xFF7FD4F5, 0xFFCDEEFB));
        c.drawRect(vidrio, p);
        p.setShader(null);

        // Nubecita y pasto al fondo
        p.setColor(0xFFFFFFFF);
        c.drawCircle(vidrio.left + vidrio.width() * 0.30f, vidrio.top + vidrio.height() * 0.28f,
                vidrio.height() * 0.11f, p);
        c.drawCircle(vidrio.left + vidrio.width() * 0.46f, vidrio.top + vidrio.height() * 0.24f,
                vidrio.height() * 0.09f, p);
        p.setColor(0xFF69B45E);
        c.drawRect(vidrio.left, vidrio.bottom - vidrio.height() * 0.18f, vidrio.right, vidrio.bottom, p);

        // Cruz de la ventana
        p.setColor(0xFF8A6A42);
        c.drawRect(vidrio.centerX() - w * 0.008f, vidrio.top, vidrio.centerX() + w * 0.008f, vidrio.bottom, p);
        c.drawRect(vidrio.left, vidrio.centerY() - h * 0.008f, vidrio.right, vidrio.centerY() + h * 0.008f, p);

        // Reflejo del vidrio
        Pincel.brillo(c, p, vidrio.left + vidrio.width() * 0.25f, vidrio.top + vidrio.height() * 0.35f,
                vidrio.width() * 0.10f, vidrio.height() * 0.32f, 0.25f, -20f);
    }

    private static void zoclo(Canvas c, Paint p, float w, float h) {
        RectF caja = new RectF(0, h * PARED_FIN, w, h * ZOCLO_FIN);
        Pincel.bloque(c, p, caja, 0f, 0xFF3C3466, 0xFF2A2449);
    }

    private static void piso(Canvas c, Paint p, float w, float h) {
        float top = h * ZOCLO_FIN;
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(new RectF(0, top, w, h), 0xFFA8763F, 0xFF7A5128));
        c.drawRect(0, top, w, h, p);
        p.setShader(null);

        // Duelas en perspectiva: se abren hacia abajo
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.4f, h * 0.004f));
        p.setColor(0x33000000);
        for (int i = -6; i <= 6; i++) {
            float xTop = w * 0.5f + i * w * 0.07f;
            float xBot = w * 0.5f + i * w * 0.17f;
            c.drawLine(xTop, top, xBot, h, p);
        }
        p.setColor(0x22000000);
        for (int i = 1; i <= 3; i++) {
            float y = top + (h - top) * (i / 4f);
            c.drawLine(0, y, w, y, p);
        }

        p.setStyle(Paint.Style.FILL);
        p.setColor(0x22FFFFFF);
        c.drawRect(0, top, w, Math.max(1.5f, h * 0.004f), p);
    }

    private static void mesa(Canvas c, Paint p, float w, float h) {
        float izq = w * 0.665f;
        float der = w * 0.955f;
        float top = h * MESA_BASE;

        Pincel.sombraPiso(c, p, (izq + der) / 2f, h * 0.90f, (der - izq) * 0.55f, h * 0.022f, 0.32f);

        // Patas
        Pincel.bloque(c, p, new RectF(izq + w * 0.02f, top, izq + w * 0.045f, h * 0.885f),
                w * 0.006f, 0xFF8A5F33, 0xFF5A3C1E);
        Pincel.bloque(c, p, new RectF(der - w * 0.045f, top, der - w * 0.02f, h * 0.885f),
                w * 0.006f, 0xFF8A5F33, 0xFF5A3C1E);

        // Cubierta
        Pincel.bloque(c, p, new RectF(izq, top - h * 0.028f, der, top),
                h * 0.010f, 0xFFC08A4C, 0xFF8A5F33);
        Pincel.brillo(c, p, izq + (der - izq) * 0.3f, top - h * 0.020f,
                (der - izq) * 0.18f, h * 0.005f, 0.30f, 0f);
    }
}
