package com.example.proyectotamagochi.arte;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Herramientas de dibujo suave.
 *
 * <p>Aqui vive todo lo que le da volumen a los personajes y a los escenarios:
 * degradados de esfera, luz de borde, sombras en el piso y formas redondeadas.
 * Es lo que hace que el dibujo se vea con cuerpo en vez de plano.
 */
public final class Pincel {

    private Pincel() { }

    // ==================================================================
    //  Color
    // ==================================================================

    /** Aclara un color mezclandolo con blanco. f va de 0 a 1. */
    public static int aclarar(int color, float f) {
        return mezclar(color, Color.WHITE, f);
    }

    /** Oscurece un color mezclandolo con negro. f va de 0 a 1. */
    public static int oscurecer(int color, float f) {
        return mezclar(color, Color.BLACK, f);
    }

    public static int mezclar(int a, int b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        return Color.argb(
                (int) (Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * f),
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }

    public static int conAlfa(int color, float alfa) {
        return Color.argb((int) (255 * Math.max(0f, Math.min(1f, alfa))),
                Color.red(color), Color.green(color), Color.blue(color));
    }

    // ==================================================================
    //  Rellenos con volumen
    // ==================================================================

    /**
     * Degradado de esfera: la luz pega arriba a la izquierda y la sombra cae
     * abajo a la derecha. Es el truco que convierte un ovalo plano en un bulto.
     */
    public static Shader esfera(RectF caja, int color) {
        float r = Math.max(caja.width(), caja.height()) * 0.72f;
        return new RadialGradient(
                caja.left + caja.width() * 0.33f,
                caja.top + caja.height() * 0.28f,
                r,
                new int[]{ aclarar(color, 0.34f), color, oscurecer(color, 0.30f) },
                new float[]{ 0f, 0.55f, 1f },
                Shader.TileMode.CLAMP);
    }

    /** Degradado vertical simple, mas claro arriba. */
    public static Shader vertical(RectF caja, int arriba, int abajo) {
        return new LinearGradient(caja.centerX(), caja.top, caja.centerX(), caja.bottom,
                arriba, abajo, Shader.TileMode.CLAMP);
    }

    /** Resplandor que se desvanece: para soles, luces y mejillas. */
    public static Shader resplandor(float cx, float cy, float radio, int color, float alfaCentro) {
        return new RadialGradient(cx, cy, Math.max(1f, radio),
                new int[]{ conAlfa(color, alfaCentro), conAlfa(color, 0f) },
                new float[]{ 0f, 1f },
                Shader.TileMode.CLAMP);
    }

    // ==================================================================
    //  Piezas que se repiten
    // ==================================================================

    /** Sombra blanda en el piso, debajo de lo que sea que este parado. */
    public static void sombraPiso(Canvas c, Paint p, float cx, float cy,
                                  float rx, float ry, float alfa) {
        p.reset();
        p.setAntiAlias(true);
        p.setShader(resplandor(cx, cy, Math.max(rx, ry), Color.BLACK, alfa));
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, p);
        p.setShader(null);
    }

    /** Ovalo con volumen y, si se pide, contorno suave. */
    public static void ovaloConVolumen(Canvas c, Paint p, RectF caja, int color, int contorno) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(esfera(caja, color));
        c.drawOval(caja, p);
        p.setShader(null);
        if (contorno != Color.TRANSPARENT) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.4f, caja.height() * 0.035f));
            p.setColor(contorno);
            c.drawOval(caja, p);
        }
    }

    /** Capsula (rectangulo totalmente redondeado): brazos, piernas, postes. */
    public static void capsula(Canvas c, Paint p, RectF caja, int color, int contorno) {
        float r = Math.min(caja.width(), caja.height()) / 2f;
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(esfera(caja, color));
        c.drawRoundRect(caja, r, r, p);
        p.setShader(null);
        if (contorno != Color.TRANSPARENT) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.2f, r * 0.20f));
            p.setColor(contorno);
            c.drawRoundRect(caja, r, r, p);
        }
    }

    /** Brillo alargado encima de una forma, como reflejo de luz. */
    public static void brillo(Canvas c, Paint p, float cx, float cy,
                              float rx, float ry, float alfa, float giro) {
        p.reset();
        p.setAntiAlias(true);
        p.setColor(conAlfa(Color.WHITE, alfa));
        c.save();
        c.rotate(giro, cx, cy);
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, p);
        c.restore();
    }

    /** Arco suave, para bocas y cejas. */
    public static void arco(Canvas c, Paint p, float cx, float cy, float ancho,
                            float curva, int color, float grosor) {
        Path ruta = new Path();
        ruta.moveTo(cx - ancho / 2f, cy);
        ruta.quadTo(cx, cy + curva, cx + ancho / 2f, cy);
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(grosor);
        p.setColor(color);
        c.drawPath(ruta, p);
    }

    /** Rectangulo redondeado plano, con degradado vertical. */
    public static void bloque(Canvas c, Paint p, RectF caja, float radio,
                              int arriba, int abajo) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(vertical(caja, arriba, abajo));
        c.drawRoundRect(caja, radio, radio, p);
        p.setShader(null);
    }

    public static void relleno(Canvas c, Paint p, Path ruta, int color) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(ruta, p);
    }

    public static void rellenoDegradado(Canvas c, Paint p, Path ruta, Shader sombreado) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(sombreado);
        c.drawPath(ruta, p);
        p.setShader(null);
    }

    // ==================================================================
    //  Interpolacion para las animaciones
    // ==================================================================

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Suavizado clasico: arranca y termina despacio. */
    public static float suave(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    /** Rebote: se pasa y regresa. Sirve para saltos y gestos. */
    public static float rebote(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return (float) Math.sin(t * Math.PI);
    }

    public static float onda(float t) {
        return (float) Math.sin(t * Math.PI * 2.0);
    }
}
