package com.example.proyectotamagochi.arte;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import com.example.proyectotamagochi.modelo.Catalogo;

/**
 * Dibuja las decoraciones de la habitacion con el mismo estilo suave del
 * personaje, para que la escena se vea de una sola pieza.
 *
 * <p>Cada pieza se dibuja centrada en {@code cx} y apoyada en {@code baseY},
 * con una altura de {@code tam}. Asi da igual el tamano de la pantalla.
 */
public final class ArtistaDecoracion {

    private static final int CONTORNO = 0x44140F1C;

    private ArtistaDecoracion() { }

    public static void dibujar(Canvas c, Paint p, String id, float cx, float baseY, float tam) {
        if (id == null) return;
        switch (id) {
            case Catalogo.POSTER_LUCHA:      poster(c, p, cx, baseY, tam); break;
            case Catalogo.RELOJ_SALON:       reloj(c, p, cx, baseY, tam); break;
            case Catalogo.CINTURON_CAMPEONA: cinturon(c, p, cx, baseY, tam); break;
            case Catalogo.ALFOMBRA_RAYOS:    alfombra(c, p, cx, baseY, tam); break;
            case Catalogo.RED_TETHERBALL:    tetherball(c, p, cx, baseY, tam); break;
            case Catalogo.CACTUS_MACETA:     cactus(c, p, cx, baseY, tam); break;
            case Catalogo.LAMPARA_LAVA:      lampara(c, p, cx, baseY, tam); break;
            case Catalogo.TELE_CAJA:         tele(c, p, cx, baseY, tam); break;
            default: break;
        }
    }

    // ==================================================================

    private static void poster(Canvas c, Paint p, float cx, float baseY, float t) {
        float w = t * 0.78f;
        RectF marco = new RectF(cx - w / 2f, baseY - t, cx + w / 2f, baseY);
        Pincel.bloque(c, p, marco, t * 0.03f, 0xFFFFD86B, 0xFFD9A52C);

        RectF papel = new RectF(marco.left + t * 0.05f, marco.top + t * 0.05f,
                marco.right - t * 0.05f, marco.bottom - t * 0.05f);
        Pincel.bloque(c, p, papel, t * 0.02f, 0xFF3A3358, 0xFF262040);

        // Luchador en el cartel
        float lx = cx;
        float ly = papel.top + papel.height() * 0.42f;
        float r = t * 0.10f;
        Pincel.ovaloConVolumen(c, p, new RectF(lx - r, ly - r * 1.3f, lx + r, ly + r * 0.5f),
                0xFFD9453A, CONTORNO);
        Pincel.bloque(c, p, new RectF(lx - r * 1.1f, ly + r * 0.4f, lx + r * 1.1f, ly + r * 2.1f),
                r * 0.4f, 0xFFF4F4F8, 0xFFC9C9D4);

        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFFFFD86B);
        c.drawRect(papel.left + t * 0.06f, papel.bottom - t * 0.12f,
                papel.right - t * 0.06f, papel.bottom - t * 0.08f, p);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.4f, t * 0.012f));
        p.setColor(CONTORNO);
        c.drawRect(marco, p);
    }

    private static void reloj(Canvas c, Paint p, float cx, float baseY, float t) {
        float r = t * 0.42f;
        float cy = baseY - r;

        Pincel.ovaloConVolumen(c, p, new RectF(cx - r, cy - r, cx + r, cy + r),
                0xFF59526B, CONTORNO);
        Pincel.ovaloConVolumen(c, p,
                new RectF(cx - r * 0.84f, cy - r * 0.84f, cx + r * 0.84f, cy + r * 0.84f),
                0xFFF6F4FA, CONTORNO);

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(1.5f, r * 0.10f));
        p.setColor(0xFF2E2A38);
        c.drawLine(cx, cy, cx, cy - r * 0.46f, p);
        c.drawLine(cx, cy, cx + r * 0.52f, cy + r * 0.16f, p);

        p.setStrokeWidth(Math.max(1.2f, r * 0.07f));
        p.setColor(0xFF8A8598);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            float x0 = cx + (float) Math.cos(a) * r * 0.70f;
            float y0 = cy + (float) Math.sin(a) * r * 0.70f;
            float x1 = cx + (float) Math.cos(a) * r * 0.78f;
            float y1 = cy + (float) Math.sin(a) * r * 0.78f;
            c.drawLine(x0, y0, x1, y1, p);
        }

        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFD9453A);
        c.drawCircle(cx, cy, r * 0.08f, p);
    }

    private static void cinturon(Canvas c, Paint p, float cx, float baseY, float t) {
        float w = t * 1.05f;
        float cy = baseY - t * 0.5f;

        Pincel.bloque(c, p, new RectF(cx - w / 2f, cy - t * 0.17f, cx + w / 2f, cy + t * 0.17f),
                t * 0.06f, 0xFF9A6334, 0xFF5E3A1C);

        RectF placa = new RectF(cx - t * 0.30f, cy - t * 0.34f, cx + t * 0.30f, cy + t * 0.34f);
        Pincel.ovaloConVolumen(c, p, placa, 0xFFFFD23F, CONTORNO);
        Pincel.ovaloConVolumen(c, p,
                new RectF(cx - t * 0.18f, cy - t * 0.20f, cx + t * 0.18f, cy + t * 0.20f),
                0xFFFFF0A8, CONTORNO);

        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFF9A6334);
        c.drawCircle(cx, cy, t * 0.07f, p);
        Pincel.brillo(c, p, cx - t * 0.12f, cy - t * 0.16f, t * 0.09f, t * 0.04f, 0.5f, -24f);
    }

    private static void alfombra(Canvas c, Paint p, float cx, float baseY, float t) {
        float w = t * 2.1f;
        float h = t * 0.52f;
        RectF caja = new RectF(cx - w / 2f, baseY - h, cx + w / 2f, baseY);

        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(caja, 0xFF9B6BF0, 0xFF6B3FD1));
        c.drawOval(caja, p);
        p.setShader(null);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, h * 0.10f));
        p.setColor(0xFF4E2CA0);
        c.drawOval(caja, p);

        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFFFD23F);
        for (int i = -2; i <= 2; i++) {
            float x = cx + i * w * 0.17f;
            float y = baseY - h * 0.5f + (i % 2 == 0 ? -h * 0.10f : h * 0.10f);
            Path rayo = new Path();
            rayo.moveTo(x - w * 0.04f, y - h * 0.18f);
            rayo.lineTo(x + w * 0.01f, y - h * 0.02f);
            rayo.lineTo(x - w * 0.01f, y - h * 0.02f);
            rayo.lineTo(x + w * 0.04f, y + h * 0.20f);
            rayo.lineTo(x - w * 0.005f, y + h * 0.03f);
            rayo.lineTo(x + w * 0.015f, y + h * 0.03f);
            rayo.close();
            c.drawPath(rayo, p);
        }
    }

    private static void tetherball(Canvas c, Paint p, float cx, float baseY, float t) {
        Pincel.sombraPiso(c, p, cx, baseY, t * 0.26f, t * 0.06f, 0.3f);
        Pincel.capsula(c, p, new RectF(cx - t * 0.035f, baseY - t, cx + t * 0.035f, baseY),
                0xFFC2CCD6, CONTORNO);
        Pincel.bloque(c, p, new RectF(cx - t * 0.14f, baseY - t * 0.06f, cx + t * 0.14f, baseY),
                t * 0.03f, 0xFF8A94A0, 0xFF5E6872);

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.3f, t * 0.015f));
        p.setColor(0xFFF2F2F6);
        Path cuerda = new Path();
        cuerda.moveTo(cx, baseY - t * 0.96f);
        cuerda.quadTo(cx + t * 0.22f, baseY - t * 0.78f, cx + t * 0.25f, baseY - t * 0.62f);
        c.drawPath(cuerda, p);

        float r = t * 0.15f;
        Pincel.ovaloConVolumen(c, p,
                new RectF(cx + t * 0.25f - r, baseY - t * 0.62f - r,
                          cx + t * 0.25f + r, baseY - t * 0.62f + r),
                0xFFF2902F, CONTORNO);
    }

    private static void cactus(Canvas c, Paint p, float cx, float baseY, float t) {
        Pincel.sombraPiso(c, p, cx, baseY, t * 0.30f, t * 0.07f, 0.3f);

        // Maceta
        Path maceta = new Path();
        maceta.moveTo(cx - t * 0.26f, baseY - t * 0.34f);
        maceta.lineTo(cx + t * 0.26f, baseY - t * 0.34f);
        maceta.lineTo(cx + t * 0.19f, baseY);
        maceta.lineTo(cx - t * 0.19f, baseY);
        maceta.close();
        Pincel.rellenoDegradado(c, p, maceta,
                Pincel.vertical(new RectF(cx - t * 0.26f, baseY - t * 0.34f, cx + t * 0.26f, baseY),
                        0xFFE07A3C, 0xFFA8511C));
        Pincel.bloque(c, p,
                new RectF(cx - t * 0.30f, baseY - t * 0.40f, cx + t * 0.30f, baseY - t * 0.30f),
                t * 0.03f, 0xFFF08F4C, 0xFFC05F22);

        // Cuerpo y brazos
        Pincel.capsula(c, p, new RectF(cx - t * 0.11f, baseY - t * 0.96f, cx + t * 0.11f, baseY - t * 0.32f),
                0xFF4FB05E, CONTORNO);
        Pincel.capsula(c, p, new RectF(cx - t * 0.30f, baseY - t * 0.72f, cx - t * 0.12f, baseY - t * 0.60f),
                0xFF4FB05E, CONTORNO);
        Pincel.capsula(c, p, new RectF(cx - t * 0.30f, baseY - t * 0.84f, cx - t * 0.19f, baseY - t * 0.62f),
                0xFF4FB05E, CONTORNO);
        Pincel.capsula(c, p, new RectF(cx + t * 0.12f, baseY - t * 0.62f, cx + t * 0.30f, baseY - t * 0.50f),
                0xFF4FB05E, CONTORNO);
        Pincel.capsula(c, p, new RectF(cx + t * 0.19f, baseY - t * 0.78f, cx + t * 0.30f, baseY - t * 0.52f),
                0xFF4FB05E, CONTORNO);

        // Flor
        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFFFF6FA5);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5;
            c.drawCircle(cx + (float) Math.cos(a) * t * 0.06f,
                    baseY - t * 1.00f + (float) Math.sin(a) * t * 0.06f, t * 0.05f, p);
        }
        p.setColor(0xFFFFD23F);
        c.drawCircle(cx, baseY - t * 1.00f, t * 0.04f, p);
    }

    private static void lampara(Canvas c, Paint p, float cx, float baseY, float t) {
        // Base
        Path base = new Path();
        base.moveTo(cx - t * 0.26f, baseY);
        base.lineTo(cx + t * 0.26f, baseY);
        base.lineTo(cx + t * 0.15f, baseY - t * 0.22f);
        base.lineTo(cx - t * 0.15f, baseY - t * 0.22f);
        base.close();
        Pincel.rellenoDegradado(c, p, base,
                Pincel.vertical(new RectF(cx - t * 0.26f, baseY - t * 0.22f, cx + t * 0.26f, baseY),
                        0xFFBFC7D2, 0xFF6E7681));

        // Vidrio
        Path vidrio = new Path();
        vidrio.moveTo(cx - t * 0.13f, baseY - t * 0.22f);
        vidrio.cubicTo(cx - t * 0.26f, baseY - t * 0.62f,
                cx - t * 0.12f, baseY - t * 0.92f, cx, baseY - t * 0.96f);
        vidrio.cubicTo(cx + t * 0.12f, baseY - t * 0.92f,
                cx + t * 0.26f, baseY - t * 0.62f, cx + t * 0.13f, baseY - t * 0.22f);
        vidrio.close();
        Pincel.rellenoDegradado(c, p, vidrio,
                Pincel.vertical(new RectF(cx - t * 0.26f, baseY - t * 0.96f, cx + t * 0.26f, baseY - t * 0.22f),
                        0xFFFF7FB8, 0xFFC02E78));

        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xCCFFD23F);
        c.drawCircle(cx - t * 0.04f, baseY - t * 0.40f, t * 0.055f, p);
        c.drawCircle(cx + t * 0.05f, baseY - t * 0.58f, t * 0.045f, p);
        c.drawCircle(cx - t * 0.02f, baseY - t * 0.74f, t * 0.035f, p);

        Pincel.brillo(c, p, cx - t * 0.07f, baseY - t * 0.60f, t * 0.03f, t * 0.16f, 0.35f, 6f);

        // Tapa
        Pincel.bloque(c, p,
                new RectF(cx - t * 0.09f, baseY - t * 1.02f, cx + t * 0.09f, baseY - t * 0.94f),
                t * 0.02f, 0xFFBFC7D2, 0xFF6E7681);

        // Resplandor
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.resplandor(cx, baseY - t * 0.6f, t * 0.7f, 0xFFFF7FB8, 0.22f));
        c.drawCircle(cx, baseY - t * 0.6f, t * 0.7f, p);
        p.setShader(null);
    }

    private static void tele(Canvas c, Paint p, float cx, float baseY, float t) {
        float w = t * 1.25f;
        float h = t * 0.88f;
        float top = baseY - h;

        // Antenas
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.6f, t * 0.022f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFB8C0CA);
        c.drawLine(cx - w * 0.05f, top, cx - w * 0.26f, top - t * 0.30f, p);
        c.drawLine(cx + w * 0.05f, top, cx + w * 0.26f, top - t * 0.30f, p);

        // Patas
        Pincel.bloque(c, p, new RectF(cx - w * 0.36f, baseY - t * 0.08f, cx - w * 0.22f, baseY),
                t * 0.02f, 0xFF7A5A3A, 0xFF4E3621);
        Pincel.bloque(c, p, new RectF(cx + w * 0.22f, baseY - t * 0.08f, cx + w * 0.36f, baseY),
                t * 0.02f, 0xFF7A5A3A, 0xFF4E3621);

        // Mueble
        RectF caja = new RectF(cx - w / 2f, top, cx + w / 2f, baseY - t * 0.06f);
        Pincel.bloque(c, p, caja, t * 0.07f, 0xFF9A7047, 0xFF60421F);

        // Pantalla
        RectF pantalla = new RectF(caja.left + w * 0.07f, caja.top + h * 0.10f,
                caja.right - w * 0.30f, caja.bottom - h * 0.12f);
        Pincel.bloque(c, p, pantalla, t * 0.05f, 0xFF1B2733, 0xFF0D131A);
        RectF interior = new RectF(pantalla.left + w * 0.025f, pantalla.top + h * 0.06f,
                pantalla.right - w * 0.025f, pantalla.bottom - h * 0.06f);
        Pincel.bloque(c, p, interior, t * 0.04f, 0xFF5BE6DA, 0xFF18A79C);
        Pincel.brillo(c, p, interior.left + interior.width() * 0.28f,
                interior.top + interior.height() * 0.26f,
                interior.width() * 0.22f, interior.height() * 0.14f, 0.45f, -18f);

        // Perillas
        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFFD8DEE6);
        c.drawCircle(caja.right - w * 0.14f, caja.top + h * 0.26f, t * 0.055f, p);
        c.drawCircle(caja.right - w * 0.14f, caja.top + h * 0.52f, t * 0.055f, p);
        p.setColor(0x66000000);
        c.drawRect(caja.right - w * 0.20f, caja.bottom - h * 0.26f,
                caja.right - w * 0.07f, caja.bottom - h * 0.18f, p);
    }
}
