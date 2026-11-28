package com.example.proyectotamagochi.arte;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * El patio del recreo: cielo, sol, nubes, arboles, barda de la escuela,
 * columpios, resbaladilla, el poste de tetherball y el pasto.
 *
 * <p>Se dibuja con proporciones del tamano de la vista, asi se ve bien en
 * cualquier pantalla. El resultado se guarda en cache: solo se vuelve a
 * dibujar si cambia el tamano.
 */
public final class FondoPatio {

    /** Altura relativa donde queda la linea del piso. */
    public static final float HORIZONTE = 0.63f;

    private FondoPatio() { }

    public static void dibujar(Canvas c, Paint p, float w, float h) {
        float suelo = h * HORIZONTE;

        cielo(c, p, w, h, suelo);
        sol(c, p, w, h);
        nubes(c, p, w, h);
        cerros(c, p, w, suelo);
        barda(c, p, w, suelo);
        arbol(c, p, w * 0.10f, suelo, h * 0.46f);
        arbol(c, p, w * 0.93f, suelo, h * 0.38f);
        resbaladilla(c, p, w * 0.24f, suelo, h);
        columpios(c, p, w * 0.76f, suelo, h);
        pasto(c, p, w, h, suelo);
        tetherball(c, p, w * 0.335f, suelo, h);
        tufosPasto(c, p, w, h, suelo);
    }

    // ==================================================================

    private static void cielo(Canvas c, Paint p, float w, float h, float suelo) {
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(new RectF(0, 0, w, suelo), 0xFF5FB8E8, 0xFFC8EDFB));
        c.drawRect(0, 0, w, suelo + 2, p);
        p.setShader(null);
    }

    private static void sol(Canvas c, Paint p, float w, float h) {
        float cx = w * 0.84f;
        float cy = h * 0.14f;
        float r = h * 0.075f;

        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.resplandor(cx, cy, r * 3.4f, 0xFFFFF3B0, 0.55f));
        c.drawCircle(cx, cy, r * 3.4f, p);
        p.setShader(Pincel.esfera(new RectF(cx - r, cy - r, cx + r, cy + r), 0xFFFFE066));
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);
    }

    private static void nubes(Canvas c, Paint p, float w, float h) {
        nube(c, p, w * 0.18f, h * 0.13f, h * 0.055f);
        nube(c, p, w * 0.52f, h * 0.08f, h * 0.040f);
        nube(c, p, w * 0.68f, h * 0.24f, h * 0.032f);
    }

    private static void nube(Canvas c, Paint p, float cx, float cy, float r) {
        p.reset();
        p.setAntiAlias(true);
        // Sombra inferior para darle cuerpo
        p.setColor(0x33A8C8E0);
        c.drawCircle(cx - r * 0.9f, cy + r * 0.30f, r * 0.80f, p);
        c.drawCircle(cx + r * 0.9f, cy + r * 0.30f, r * 0.72f, p);
        c.drawCircle(cx, cy + r * 0.38f, r * 1.00f, p);

        p.setColor(0xFFFFFFFF);
        c.drawCircle(cx - r * 0.95f, cy + r * 0.18f, r * 0.76f, p);
        c.drawCircle(cx + r * 0.95f, cy + r * 0.22f, r * 0.68f, p);
        c.drawCircle(cx - r * 0.30f, cy - r * 0.26f, r * 0.88f, p);
        c.drawCircle(cx + r * 0.42f, cy - r * 0.10f, r * 0.80f, p);
        c.drawCircle(cx, cy + r * 0.26f, r * 0.96f, p);
    }

    private static void cerros(Canvas c, Paint p, float w, float suelo) {
        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFF7FBE74);
        Path cerro = new Path();
        cerro.moveTo(-w * 0.1f, suelo);
        cerro.quadTo(w * 0.22f, suelo - suelo * 0.30f, w * 0.55f, suelo);
        cerro.close();
        c.drawPath(cerro, p);

        p.setColor(0xFF6BAC63);
        Path cerro2 = new Path();
        cerro2.moveTo(w * 0.45f, suelo);
        cerro2.quadTo(w * 0.78f, suelo - suelo * 0.24f, w * 1.12f, suelo);
        cerro2.close();
        c.drawPath(cerro2, p);
    }

    /** Barda de malla de la escuela, al fondo. */
    private static void barda(Canvas c, Paint p, float w, float suelo) {
        float alto = suelo * 0.19f;
        float top = suelo - alto;

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.2f, alto * 0.035f));
        p.setColor(0x77E8EEF4);
        float paso = alto * 0.34f;
        for (float x = 0; x < w + alto; x += paso) {
            c.drawLine(x, top, x - alto, suelo, p);
            c.drawLine(x - alto, top, x, suelo, p);
        }

        p.setStrokeWidth(Math.max(2f, alto * 0.08f));
        p.setColor(0xAAB8C4CE);
        c.drawLine(0, top, w, top, p);
        c.drawLine(0, suelo, w, suelo, p);

        for (float x = 0; x <= w; x += w * 0.2f) {
            c.drawLine(x, top - alto * 0.08f, x, suelo, p);
        }
    }

    private static void arbol(Canvas c, Paint p, float cx, float suelo, float alto) {
        float troncoAncho = alto * 0.12f;
        float copaR = alto * 0.30f;
        float copaY = suelo - alto * 0.70f;

        Pincel.sombraPiso(c, p, cx, suelo + alto * 0.02f, copaR * 0.9f, copaR * 0.18f, 0.28f);

        Pincel.capsula(c, p,
                new RectF(cx - troncoAncho / 2f, suelo - alto * 0.62f, cx + troncoAncho / 2f, suelo),
                0xFF8A5A33, 0x33140F1C);

        copa(c, p, cx - copaR * 0.62f, copaY + copaR * 0.30f, copaR * 0.82f);
        copa(c, p, cx + copaR * 0.62f, copaY + copaR * 0.26f, copaR * 0.78f);
        copa(c, p, cx, copaY - copaR * 0.22f, copaR * 1.00f);
    }

    private static void copa(Canvas c, Paint p, float cx, float cy, float r) {
        RectF caja = new RectF(cx - r, cy - r, cx + r, cy + r);
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.esfera(caja, 0xFF4FA657));
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);
    }

    private static void resbaladilla(Canvas c, Paint p, float cx, float suelo, float h) {
        float alto = h * 0.26f;
        float top = suelo - alto;

        Pincel.sombraPiso(c, p, cx, suelo + h * 0.006f, alto * 0.75f, alto * 0.11f, 0.3f);

        // Plataforma
        Pincel.bloque(c, p, new RectF(cx - alto * 0.30f, top, cx + alto * 0.14f, top + alto * 0.12f),
                alto * 0.04f, 0xFFF2A341, 0xFFC97C1E);

        // Escalera
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2.5f, alto * 0.045f));
        p.setColor(0xFF8E9AA6);
        c.drawLine(cx - alto * 0.28f, top, cx - alto * 0.40f, suelo, p);
        c.drawLine(cx - alto * 0.10f, top, cx - alto * 0.22f, suelo, p);
        for (int i = 1; i <= 4; i++) {
            float t = i / 5f;
            float y = top + (suelo - top) * t;
            c.drawLine(cx - alto * (0.28f + 0.12f * t), y, cx - alto * (0.10f + 0.12f * t), y, p);
        }

        // Tobogan
        Path tobogan = new Path();
        tobogan.moveTo(cx + alto * 0.10f, top + alto * 0.10f);
        tobogan.quadTo(cx + alto * 0.62f, top + alto * 0.46f, cx + alto * 0.52f, suelo);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(5f, alto * 0.14f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFF49B4E0);
        c.drawPath(tobogan, p);
        p.setStrokeWidth(Math.max(2f, alto * 0.05f));
        p.setColor(0x88FFFFFF);
        c.drawPath(tobogan, p);
    }

    private static void columpios(Canvas c, Paint p, float cx, float suelo, float h) {
        float alto = h * 0.30f;
        float top = suelo - alto;
        float base = alto * 0.42f;

        Pincel.sombraPiso(c, p, cx, suelo + h * 0.006f, base * 1.2f, alto * 0.10f, 0.3f);

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(3f, alto * 0.055f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFC0392B);

        c.drawLine(cx - base, suelo, cx - base * 0.26f, top, p);
        c.drawLine(cx - base * 0.26f + base * 0.5f, suelo, cx - base * 0.26f, top, p);
        c.drawLine(cx + base, suelo, cx + base * 0.26f, top, p);
        c.drawLine(cx + base * 0.26f - base * 0.5f, suelo, cx + base * 0.26f, top, p);
        c.drawLine(cx - base * 0.34f, top, cx + base * 0.34f, top, p);

        // Asientos colgando
        p.setStrokeWidth(Math.max(1.6f, alto * 0.022f));
        p.setColor(0xFF6E7681);
        float asientoY = suelo - alto * 0.30f;
        for (float dx : new float[]{ -base * 0.16f, base * 0.16f }) {
            c.drawLine(cx + dx - alto * 0.05f, top, cx + dx - alto * 0.05f, asientoY, p);
            c.drawLine(cx + dx + alto * 0.05f, top, cx + dx + alto * 0.05f, asientoY, p);
        }
        for (float dx : new float[]{ -base * 0.16f, base * 0.16f }) {
            Pincel.bloque(c, p,
                    new RectF(cx + dx - alto * 0.09f, asientoY, cx + dx + alto * 0.09f, asientoY + alto * 0.05f),
                    alto * 0.02f, 0xFF4A4458, 0xFF2B2735);
        }
    }

    /** El juego estrella del patio de Recreo. */
    private static void tetherball(Canvas c, Paint p, float cx, float suelo, float h) {
        float alto = h * 0.30f;
        float top = suelo - alto;

        Pincel.capsula(c, p, new RectF(cx - h * 0.013f, top, cx + h * 0.013f, suelo),
                0xFF8E9AA6, 0x66140F1C);

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.5f, h * 0.004f));
        p.setColor(0xFFF0F0F0);
        Path cuerda = new Path();
        cuerda.moveTo(cx, top + h * 0.008f);
        cuerda.quadTo(cx + h * 0.05f, top + h * 0.06f, cx + h * 0.055f, top + h * 0.10f);
        c.drawPath(cuerda, p);

        float r = h * 0.032f;
        float bx = cx + h * 0.055f;
        float by = top + h * 0.10f + r;
        Pincel.ovaloConVolumen(c, p, new RectF(bx - r, by - r, bx + r, by + r), 0xFFF2902F, 0x44140F1C);
    }

    private static void pasto(Canvas c, Paint p, float w, float h, float suelo) {
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(new RectF(0, suelo, w, h), 0xFF69B45E, 0xFF3E7F44));
        c.drawRect(0, suelo, w, h, p);
        p.setShader(null);

        // Tierra pisada del area de juego
        p.setColor(0x22C79B5E);
        c.drawOval(new RectF(w * 0.22f, h - (h - suelo) * 0.72f, w * 0.78f, h + (h - suelo) * 0.4f), p);

        p.setColor(0x22FFFFFF);
        c.drawRect(0, suelo, w, Math.max(1.5f, h * 0.004f), p);
    }

    private static void tufosPasto(Canvas c, Paint p, float w, float h, float suelo) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(1.5f, h * 0.005f));

        float[] xs = { 0.05f, 0.14f, 0.33f, 0.45f, 0.61f, 0.72f, 0.88f, 0.96f };
        float[] ys = { 0.80f, 0.93f, 0.72f, 0.88f, 0.76f, 0.95f, 0.83f, 0.71f };
        for (int i = 0; i < xs.length; i++) {
            float x = w * xs[i];
            float y = suelo + (h - suelo) * ys[i];
            float alto = h * 0.026f;
            p.setColor(i % 2 == 0 ? 0x66347A3A : 0x6684C66E);
            // Briznas bien curvas, abiertas en abanico.
            brizna(c, p, x, y, -h * 0.026f, alto * 0.62f);
            brizna(c, p, x, y, -h * 0.011f, alto * 0.92f);
            brizna(c, p, x, y, h * 0.004f, alto);
            brizna(c, p, x, y, h * 0.018f, alto * 0.80f);
        }
    }

    /** Hoja de pasto curva: se dibuja hacia arriba, no como una flecha. */
    private static void brizna(Canvas c, Paint p, float x, float base, float desvio, float alto) {
        Path hoja = new Path();
        hoja.moveTo(x, base);
        hoja.quadTo(x + desvio * 0.10f, base - alto * 0.80f, x + desvio, base - alto);
        c.drawPath(hoja, p);
    }
}
