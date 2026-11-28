package com.example.proyectotamagochi.arte;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Dibuja al personaje con formas redondeadas y degradados de volumen.
 *
 * <p>Todo se dibuja en un espacio virtual donde <b>y = 0 es el piso</b> y el
 * cuerpo crece hacia arriba (valores negativos). Asi el aplastar y estirar de
 * la animacion gira sobre los pies, que es como se ve natural.
 *
 * <p>Medidas aproximadas: 290 de alto, 220 de ancho con todo y coletas.
 */
public final class ArtistaPersonaje {

    /** Mitad del ancho util del dibujo, para encuadrarlo. */
    public static final float MEDIO_ANCHO = 112f;
    /** Altura total del dibujo. */
    public static final float ALTO = 305f;

    // Medidas del cuerpo
    private static final float CADERA_Y   = -88f;
    private static final float PIERNA_X   = 27f;
    private static final float CUERPO_TOP = -158f;
    private static final float CUERPO_BOT = -78f;
    private static final float CUERPO_RX  = 54f;
    private static final float HOMBRO_Y   = -146f;
    private static final float HOMBRO_X   = 66f;
    private static final float BRAZO_LARGO = 80f;
    private static final float CUELLO_Y   = -158f;
    private static final float CABEZA_Y   = -216f;
    private static final float CABEZA_RX  = 76f;
    private static final float CABEZA_RY  = 70f;
    private static final float OJO_X      = 31f;
    private static final float OJO_Y      = -212f;

    private static final int CONTORNO = 0x55140F1C;

    private ArtistaPersonaje() { }

    /**
     * @param cx    centro horizontal en pixeles
     * @param suelo linea del piso en pixeles
     * @param escala cuantos pixeles mide una unidad virtual
     */
    public static void dibujar(Canvas c, Paint p, Pose pose, Aspecto a,
                               float cx, float suelo, float escala) {
        if (pose == null || a == null) return;

        c.save();
        c.translate(cx, suelo);
        c.scale(escala, escala);

        // La sombra se encoge y se aclara cuando esta en el aire.
        float altura = Math.max(0f, -pose.y);
        float f = Math.max(0.35f, 1f - altura / 90f);
        c.save();
        c.translate(pose.x * 150f, 0f);
        Pincel.sombraPiso(c, p, 0f, -4f, 62f * f, 14f * f, 0.38f * f);
        c.restore();

        c.translate(pose.x * 150f, 0f);
        c.scale(pose.direccion < 0 ? -1f : 1f, 1f);
        c.scale(pose.escalaX, pose.escalaY);
        c.rotate(pose.giro);
        c.translate(0f, pose.y);

        int piel = tintarEnfermo(a.piel, pose.enfermiza);

        pierna(c, p, a, -PIERNA_X, pose.pasoIzq, true);
        pierna(c, p, a,  PIERNA_X, pose.pasoDer, false);

        brazo(c, p, a, piel, -HOMBRO_X, pose.brazoIzq, true);

        cuerpo(c, p, a);

        brazo(c, p, a, piel, HOMBRO_X, pose.brazoDer, false);

        if (a.bufanda) bufanda(c, p);

        c.save();
        c.rotate(pose.giroCabeza, 0f, CUELLO_Y);
        cabeza(c, p, a, pose, piel);
        c.restore();

        adornos(c, p, a, pose);

        c.restore();
    }

    // ==================================================================
    //  Piernas y botas
    // ==================================================================

    private static void pierna(Canvas c, Paint p, Aspecto a, float x, float giro, boolean atras) {
        c.save();
        c.translate(x, CADERA_Y);
        c.rotate(giro);

        int colorPantalon = atras ? Pincel.oscurecer(a.pantalon, 0.12f) : a.pantalon;
        Pincel.capsula(c, p, new RectF(-13f, 0f, 13f, 58f), colorPantalon, CONTORNO);

        RectF bota = new RectF(-22f, 48f, 22f, 88f);
        Pincel.capsula(c, p, bota, atras ? Pincel.oscurecer(a.zapato, 0.12f) : a.zapato, CONTORNO);
        Pincel.brillo(c, p, -8f, 60f, 8f, 4f, 0.25f, -18f);

        c.restore();
    }

    // ==================================================================
    //  Cuerpo
    // ==================================================================

    private static void cuerpo(Canvas c, Paint p, Aspecto a) {
        RectF caja = new RectF(-CUERPO_RX, CUERPO_TOP, CUERPO_RX, CUERPO_BOT);

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(Pincel.esfera(caja, a.ropa));
        c.drawRoundRect(caja, 36f, 36f, p);
        p.setShader(null);

        // Sombra bajo el cuello y cierre al centro
        p.setColor(Pincel.conAlfa(a.ropaDetalle, 0.55f));
        c.drawRoundRect(new RectF(-CUERPO_RX + 6f, CUERPO_TOP, CUERPO_RX - 6f, CUERPO_TOP + 16f),
                14f, 14f, p);
        p.setColor(Pincel.conAlfa(a.ropaDetalle, 0.8f));
        c.drawRoundRect(new RectF(-5f, CUERPO_TOP + 10f, 5f, CUERPO_BOT - 6f), 5f, 5f, p);

        // Luz de borde arriba a la izquierda
        Pincel.brillo(c, p, -32f, CUERPO_TOP + 24f, 20f, 9f, 0.22f, -24f);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setColor(CONTORNO);
        c.drawRoundRect(caja, 36f, 36f, p);

        if (a.bandaDiagonal) {
            c.save();
            c.rotate(-34f);
            Pincel.bloque(c, p, new RectF(-16f, CUERPO_TOP - 10f, 16f, CUERPO_BOT + 30f),
                    8f, Pincel.aclarar(a.acento, 0.25f), Pincel.oscurecer(a.acento, 0.18f));
            c.restore();
        }

        if (a.cinturonCampeona) {
            Pincel.bloque(c, p, new RectF(-CUERPO_RX - 2f, CUERPO_BOT - 26f, CUERPO_RX + 2f, CUERPO_BOT - 2f),
                    8f, Pincel.aclarar(0xFF6B3F22, 0.2f), 0xFF4A2A14);
            RectF placa = new RectF(-26f, CUERPO_BOT - 34f, 26f, CUERPO_BOT + 6f);
            Pincel.ovaloConVolumen(c, p, placa, a.acento, CONTORNO);
            p.reset();
            p.setAntiAlias(true);
            p.setColor(Pincel.oscurecer(a.acento, 0.35f));
            c.drawOval(new RectF(-12f, CUERPO_BOT - 22f, 12f, CUERPO_BOT - 6f), p);
        }

        if (a.silbato) {
            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(3f);
            p.setColor(0xFFE8E8F0);
            c.drawLine(10f, CUERPO_TOP + 6f, 24f, CUERPO_BOT - 22f, p);
            Pincel.capsula(c, p, new RectF(16f, CUERPO_BOT - 26f, 40f, CUERPO_BOT - 10f),
                    0xFFC9CEDA, CONTORNO);
        }
    }

    // ==================================================================
    //  Brazos
    // ==================================================================

    private static void brazo(Canvas c, Paint p, Aspecto a, int piel,
                              float hombroX, float angulo, boolean atras) {
        c.save();
        c.translate(hombroX, HOMBRO_Y);
        // El brazo izquierdo gira al reves que el derecho; si no, uno de los dos
        // se cruzaba por delante del cuerpo en vez de levantarse hacia afuera.
        c.rotate(hombroX < 0 ? -angulo : angulo);

        // La manga se oscurece un poco para que se despegue del torso.
        int manga = atras ? Pincel.oscurecer(a.ropa, 0.22f) : Pincel.oscurecer(a.ropa, 0.10f);
        Pincel.capsula(c, p, new RectF(-14f, -4f, 14f, BRAZO_LARGO - 18f), manga, 0x77140F1C);

        RectF mano = new RectF(-18f, BRAZO_LARGO - 30f, 18f, BRAZO_LARGO + 6f);
        Pincel.ovaloConVolumen(c, p, mano,
                atras ? Pincel.oscurecer(piel, 0.12f) : piel, CONTORNO);

        c.restore();
    }

    // ==================================================================
    //  Cabeza
    // ==================================================================

    private static void cabeza(Canvas c, Paint p, Aspecto a, Pose pose, int piel) {
        boolean mascara = a.tipoSombrero == Aspecto.Sombrero.MASCARA_LUCHA;

        // Coletas y pelo por detras
        pelo(c, p, a);

        // Cabeza
        RectF caja = new RectF(-CABEZA_RX, CABEZA_Y - CABEZA_RY,
                CABEZA_RX, CABEZA_Y + CABEZA_RY);
        Pincel.ovaloConVolumen(c, p, caja, mascara ? a.sombrero : piel, CONTORNO);

        if (!mascara) {
            // Mejillas
            float r = pose.rubor;
            if (r > 0.02f) {
                p.reset();
                p.setAntiAlias(true);
                p.setShader(Pincel.resplandor(-54f, -190f, 24f, 0xFFF2748A, 0.55f * r));
                c.drawCircle(-54f, -190f, 24f, p);
                p.setShader(Pincel.resplandor(54f, -190f, 24f, 0xFFF2748A, 0.55f * r));
                c.drawCircle(54f, -190f, 24f, p);
                p.setShader(null);
            }
        }

        if (a.audifonos) audifonos(c, p, a);

        ojos(c, p, a, pose, mascara);
        cejas(c, p, a, pose, mascara);
        boca(c, p, pose, mascara);

        if (pose.curita) curita(c, p);

        // Sin un sombrero que tape la coronilla, el pelo se dibuja encima para
        // que no se vea calva. La diadema va sobre el pelo.
        if (a.tipoSombrero == Aspecto.Sombrero.SIN_SOMBRERO
                || a.tipoSombrero == Aspecto.Sombrero.DIADEMA) {
            coronilla(c, p, a);
        }

        sombrero(c, p, a);
    }

    private static void pelo(Canvas c, Paint p, Aspecto a) {
        if (a.tipoSombrero == Aspecto.Sombrero.MASCARA_LUCHA) return;

        // Marco de pelo detras de la cara
        RectF marco = new RectF(-CABEZA_RX - 12f, CABEZA_Y - CABEZA_RY - 4f,
                CABEZA_RX + 12f, CABEZA_Y + CABEZA_RY - 2f);
        Pincel.ovaloConVolumen(c, p, marco, a.pelo, Color.TRANSPARENT);

        switch (a.tipoPelo) {
            case COLETAS_CORTAS:
                coleta(c, p, a, -97f, -158f, 25f, 54f);
                coleta(c, p, a,  97f, -158f, 25f, 54f);
                break;
            case COLETAS_LARGAS:
                coleta(c, p, a, -95f, -140f, 23f, 80f);
                coleta(c, p, a,  95f, -140f, 23f, 80f);
                break;
            case FLEQUILLO:
            default:
                break;
        }
    }

    private static void coleta(Canvas c, Paint p, Aspecto a, float cx, float cy, float rx, float ry) {
        Pincel.ovaloConVolumen(c, p, new RectF(cx - rx, cy - ry, cx + rx, cy + ry),
                a.pelo, CONTORNO);
        // Liga
        p.reset();
        p.setAntiAlias(true);
        p.setColor(Pincel.conAlfa(a.acento, 0.9f));
        float lx = cx > 0 ? cx - rx - 2f : cx + rx + 2f;
        c.drawCircle(lx, cy - ry * 0.45f, 8f, p);
    }

    private static void ojos(Canvas c, Paint p, Aspecto a, Pose pose, boolean mascara) {
        float apertura = Math.max(0f, Math.min(1f, pose.aperturaOjos));

        if (a.lentesOscuros) {
            Pincel.bloque(c, p, new RectF(-66f, OJO_Y - 24f, 66f, OJO_Y + 20f), 18f,
                    0xFF2A2333, 0xFF101018);
            Pincel.brillo(c, p, -38f, OJO_Y - 10f, 16f, 5f, 0.35f, -20f);
            return;
        }

        for (int lado = -1; lado <= 1; lado += 2) {
            float ox = lado * OJO_X;

            if (mascara) {
                // Contorno dorado del hueco de la mascara
                Pincel.ovaloConVolumen(c, p,
                        new RectF(ox - 28f, OJO_Y - 30f, ox + 28f, OJO_Y + 26f),
                        a.acento, CONTORNO);
            }

            if (apertura < 0.12f) {
                Pincel.arco(c, p, ox, OJO_Y, 36f, 14f, 0xFF2A2135, 5f);
                continue;
            }

            float ry = 25f * apertura;
            RectF blanco = new RectF(ox - 22f, OJO_Y - ry, ox + 22f, OJO_Y + ry);

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFFFFF);
            c.drawOval(blanco, p);

            // Iris
            float ix = ox + pose.miradaX * 7f;
            float iy = OJO_Y + pose.miradaY * 6f * apertura;
            float ir = 12.5f * Math.max(0.35f, apertura);
            p.setShader(Pincel.esfera(new RectF(ix - ir, iy - ir, ix + ir, iy + ir), 0xFF3B2A1E));
            c.drawCircle(ix, iy, ir, p);
            p.setShader(null);

            p.setColor(0xFF120D16);
            c.drawCircle(ix, iy, ir * 0.55f, p);

            // Dos brillos: lo que mas vida da a la mirada
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ix - ir * 0.38f, iy - ir * 0.42f, ir * 0.30f, p);
            p.setColor(0x99FFFFFF);
            c.drawCircle(ix + ir * 0.34f, iy + ir * 0.36f, ir * 0.16f, p);

            // Parpado superior
            if (apertura < 0.92f) {
                p.setColor(Pincel.oscurecer(a.piel, 0.18f));
                c.save();
                c.clipRect(blanco);
                c.drawOval(new RectF(ox - 24f, OJO_Y - 28f,
                        ox + 24f, OJO_Y - ry + (1f - apertura) * 16f), p);
                c.restore();
            }

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.2f);
            p.setColor(0x33140F1C);
            c.drawOval(blanco, p);

            if (a.lentes) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(4.5f);
                p.setColor(0xFF4A4458);
                c.drawCircle(ox, OJO_Y, 30f, p);
                p.setStrokeWidth(3f);
                p.setColor(0x44FFFFFF);
                c.drawCircle(ox, OJO_Y, 30f, p);
            }
        }

        if (a.lentes) {
            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4.5f);
            p.setColor(0xFF4A4458);
            c.drawLine(-OJO_X + 30f, OJO_Y, OJO_X - 30f, OJO_Y, p);
        }
    }

    private static void cejas(Canvas c, Paint p, Aspecto a, Pose pose, boolean mascara) {
        if (mascara || a.lentesOscuros) return;
        float base = OJO_Y - 36f;
        float inclina = pose.cejas * 12f;
        int color = Pincel.oscurecer(a.pelo, 0.1f);

        c.save();
        c.translate(-OJO_X, base + inclina * 0.5f);
        c.rotate(inclina);
        Pincel.arco(c, p, 0f, 0f, 34f, pose.cejas > 0 ? 8f : -6f, color, 6.5f);
        c.restore();

        c.save();
        c.translate(OJO_X, base + inclina * 0.5f);
        c.rotate(-inclina);
        Pincel.arco(c, p, 0f, 0f, 34f, pose.cejas > 0 ? 8f : -6f, color, 6.5f);
        c.restore();
    }

    private static void boca(Canvas c, Paint p, Pose pose, boolean mascara) {
        float by = -176f;

        if (pose.bocaAbierta > 0.06f) {
            float ry = 7f + 20f * pose.bocaAbierta;
            float rx = 17f + 9f * pose.bocaAbierta;
            RectF caja = new RectF(-rx, by - ry * 0.45f, rx, by + ry);

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF4A1E26);
            c.drawOval(caja, p);

            // Lengua
            p.setColor(0xFFE2697E);
            c.drawOval(new RectF(-rx * 0.55f, by + ry * 0.18f, rx * 0.55f, by + ry * 0.95f), p);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.4f);
            p.setColor(0x44140F1C);
            c.drawOval(caja, p);
            return;
        }

        float curva = pose.boca * 16f;
        Pincel.arco(c, p, 0f, by, 40f, curva, 0xFF5A2630, 5.5f);
    }

    private static void curita(Canvas c, Paint p) {
        c.save();
        c.translate(34f, -262f);
        c.rotate(-18f);
        Pincel.bloque(c, p, new RectF(-26f, -9f, 26f, 9f), 5f, 0xFFF6DDB4, 0xFFDCBE8C);
        p.reset();
        p.setAntiAlias(true);
        p.setColor(0x55A98558);
        c.drawRect(new RectF(-9f, -9f, 9f, 9f), p);
        c.restore();
    }

    private static void audifonos(Canvas c, Paint p, Aspecto a) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(10f);
        p.setColor(0xFFB9BFC9);
        c.drawArc(new RectF(-82f, -306f, 82f, -200f), 200f, 140f, false, p);

        Pincel.capsula(c, p, new RectF(-96f, -248f, -62f, -196f), 0xFF2E2A36, CONTORNO);
        Pincel.capsula(c, p, new RectF(62f, -248f, 96f, -196f), 0xFF2E2A36, CONTORNO);
    }

    // ==================================================================
    //  Sombreros
    // ==================================================================

    private static void sombrero(Canvas c, Paint p, Aspecto a) {
        switch (a.tipoSombrero) {
            case GORRO_ESTAMBRE: gorroEstambre(c, p, a, true); break;
            case GORRO_REBELDE:  gorroEstambre(c, p, a, false); break;
            case GORRA_VOLTEADA: gorra(c, p, a, -1f, false); break;
            case GORRA_CAPITAN:  gorra(c, p, a, 1f, true); break;
            case MASCARA_LUCHA:  mascara(c, p, a); break;
            case CASCO:          casco(c, p, a); break;
            case DIADEMA:        diadema(c, p, a); break;
            case SIN_SOMBRERO:
            default: break;
        }
    }

    private static void gorroEstambre(Canvas c, Paint p, Aspecto a, boolean pompon) {
        Path domo = new Path();
        domo.moveTo(-80f, -242f);
        domo.cubicTo(-86f, -320f, 86f, -320f, 80f, -242f);
        domo.close();

        RectF caja = new RectF(-86f, -306f, 86f, -238f);
        Pincel.rellenoDegradado(c, p, domo, Pincel.esfera(caja, a.sombrero));

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setColor(CONTORNO);
        c.drawPath(domo, p);

        // Doblez del gorro
        Pincel.bloque(c, p, new RectF(-88f, -262f, 88f, -232f), 15f,
                Pincel.aclarar(a.sombrero, 0.10f), Pincel.oscurecer(a.sombrero, 0.28f));

        // Textura de estambre
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3f);
        p.setColor(Pincel.conAlfa(Pincel.oscurecer(a.sombrero, 0.35f), 0.45f));
        for (int i = -2; i <= 2; i++) {
            c.drawLine(i * 30f, -258f, i * 30f, -236f, p);
        }

        Pincel.brillo(c, p, -34f, -286f, 22f, 10f, 0.28f, -22f);

        if (pompon) {
            RectF pom = new RectF(-18f, -332f, 18f, -296f);
            Pincel.ovaloConVolumen(c, p, pom, Pincel.aclarar(a.sombrero, 0.18f), CONTORNO);
        }
    }

    private static void gorra(Canvas c, Paint p, Aspecto a, float ladoVisera, boolean estrella) {
        Path domo = new Path();
        domo.moveTo(-80f, -246f);
        domo.cubicTo(-86f, -318f, 86f, -318f, 80f, -246f);
        domo.close();

        RectF caja = new RectF(-86f, -306f, 86f, -240f);
        Pincel.rellenoDegradado(c, p, domo, Pincel.esfera(caja, a.sombrero));

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setColor(CONTORNO);
        c.drawPath(domo, p);

        // Visera
        float x0 = ladoVisera > 0 ? 60f : -124f;
        float x1 = ladoVisera > 0 ? 124f : -60f;
        Pincel.bloque(c, p, new RectF(x0, -262f, x1, -236f), 13f,
                Pincel.oscurecer(a.sombrero, 0.18f), Pincel.oscurecer(a.sombrero, 0.42f));

        // Banda
        Pincel.bloque(c, p, new RectF(-84f, -256f, 84f, -238f), 9f,
                Pincel.oscurecer(a.sombrero, 0.22f), Pincel.oscurecer(a.sombrero, 0.4f));

        Pincel.brillo(c, p, -32f, -290f, 20f, 9f, 0.26f, -22f);

        if (estrella) estrella(c, p, 0f, -278f, 20f, a.acento);
    }

    private static void mascara(Canvas c, Paint p, Aspecto a) {
        // Cresta
        Path cresta = new Path();
        cresta.moveTo(-10f, -300f);
        cresta.lineTo(0f, -332f);
        cresta.lineTo(10f, -300f);
        cresta.close();
        Pincel.relleno(c, p, cresta, a.acento);

        // Ribete de la mascara
        Pincel.bloque(c, p, new RectF(-80f, -262f, 80f, -244f), 9f,
                Pincel.aclarar(a.acento, 0.2f), Pincel.oscurecer(a.acento, 0.2f));
        Pincel.bloque(c, p, new RectF(-78f, -168f, 78f, -152f), 9f,
                Pincel.aclarar(a.acento, 0.2f), Pincel.oscurecer(a.acento, 0.2f));

        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5f);
        p.setColor(Pincel.conAlfa(a.acento, 0.85f));
        c.drawLine(0f, -300f, 0f, -246f, p);
    }

    /** Casquete de pelo sobre la cabeza, para cuando no hay sombrero. */
    private static void coronilla(Canvas c, Paint p, Aspecto a) {
        Path capa = new Path();
        capa.moveTo(-78f, -248f);
        capa.cubicTo(-84f, -304f, 84f, -304f, 78f, -248f);
        capa.close();
        RectF caja = new RectF(-84f, -304f, 84f, -244f);
        Pincel.rellenoDegradado(c, p, capa, Pincel.esfera(caja, a.pelo));
        Pincel.brillo(c, p, -30f, -282f, 20f, 8f, 0.18f, -22f);
    }

    /** Casco de soldado: domo con ala alrededor y correa de barbilla. */
    private static void casco(Canvas c, Paint p, Aspecto a) {
        Path domo = new Path();
        domo.moveTo(-82f, -246f);
        domo.cubicTo(-90f, -322f, 90f, -322f, 82f, -246f);
        domo.close();

        RectF caja = new RectF(-90f, -310f, 90f, -242f);
        Pincel.rellenoDegradado(c, p, domo, Pincel.esfera(caja, a.sombrero));

        // Ala que sobresale
        Pincel.bloque(c, p, new RectF(-102f, -256f, 102f, -232f), 12f,
                Pincel.aclarar(a.sombrero, 0.10f), Pincel.oscurecer(a.sombrero, 0.32f));

        // Correa de barbilla
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(7f);
        p.setColor(Pincel.oscurecer(a.sombrero, 0.45f));
        c.drawLine(-74f, -236f, -62f, -186f, p);
        c.drawLine(74f, -236f, 62f, -186f, p);

        Pincel.brillo(c, p, -32f, -290f, 22f, 9f, 0.24f, -22f);
    }

    /** Diadema delgada con una flor de lado. */
    private static void diadema(Canvas c, Paint p, Aspecto a) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(12f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(a.sombrero);
        c.drawArc(new RectF(-80f, -306f, 80f, -214f), 196f, 148f, false, p);

        p.setStrokeWidth(4f);
        p.setColor(Pincel.aclarar(a.sombrero, 0.35f));
        c.drawArc(new RectF(-80f, -308f, 80f, -216f), 200f, 60f, false, p);

        // Flor del lado derecho
        float fx = 60f, fy = -268f, r = 13f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(Pincel.aclarar(a.sombrero, 0.22f));
        for (int i = 0; i < 5; i++) {
            double ang = i * Math.PI * 2 / 5;
            c.drawCircle(fx + (float) Math.cos(ang) * r,
                    fy + (float) Math.sin(ang) * r, r * 0.72f, p);
        }
        p.setColor(0xFFFFD23F);
        c.drawCircle(fx, fy, r * 0.58f, p);
    }

    /** Bufanda rayada: vuelta al cuello y una punta colgando. */
    private static void bufanda(Canvas c, Paint p) {
        int franjaA = 0xFFE8B733;
        int franjaB = 0xFFCC3F36;

        // Punta que cuelga por delante
        Pincel.bloque(c, p, new RectF(26f, -168f, 54f, -92f), 11f,
                Pincel.aclarar(franjaB, 0.12f), Pincel.oscurecer(franjaB, 0.22f));
        p.reset();
        p.setAntiAlias(true);
        p.setColor(franjaA);
        for (int i = 0; i < 3; i++) {
            c.drawRect(26f, -156f + i * 22f, 54f, -146f + i * 22f, p);
        }

        // Vuelta al cuello
        Pincel.bloque(c, p, new RectF(-58f, -176f, 58f, -142f), 16f,
                Pincel.aclarar(franjaB, 0.16f), Pincel.oscurecer(franjaB, 0.26f));
        p.reset();
        p.setAntiAlias(true);
        p.setColor(franjaA);
        for (int i = -2; i <= 2; i++) {
            c.drawRect(i * 24f - 6f, -174f, i * 24f + 6f, -144f, p);
        }

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setColor(CONTORNO);
        c.drawRoundRect(new RectF(-58f, -176f, 58f, -142f), 16f, 16f, p);
    }

    private static void estrella(Canvas c, Paint p, float cx, float cy, float r, int color) {
        Path estrella = new Path();
        for (int i = 0; i < 10; i++) {
            double ang = Math.PI / 2 * -1 + i * Math.PI / 5;
            float radio = (i % 2 == 0) ? r : r * 0.45f;
            float x = cx + (float) Math.cos(ang) * radio;
            float y = cy + (float) Math.sin(ang) * radio;
            if (i == 0) estrella.moveTo(x, y); else estrella.lineTo(x, y);
        }
        estrella.close();
        Pincel.relleno(c, p, estrella, color);
    }

    // ==================================================================
    //  Adornos del estado de animo
    // ==================================================================

    private static void adornos(Canvas c, Paint p, Aspecto a, Pose pose) {
        if (pose.zzz) {
            zeta(c, p, 86f, -282f, 22f, 0.95f);
            zeta(c, p, 118f, -322f, 17f, 0.7f);
            zeta(c, p, 142f, -354f, 13f, 0.45f);
        }
        if (pose.vapor) {
            nube(c, p, -104f, -288f, 20f, 0xFFF26A5E, 0.75f);
            nube(c, p, 104f, -288f, 20f, 0xFFF26A5E, 0.75f);
            nube(c, p, -124f, -322f, 14f, 0xFFF9A49B, 0.5f);
            nube(c, p, 124f, -322f, 14f, 0xFFF9A49B, 0.5f);
        }
        if (pose.gotita) {
            gota(c, p, 92f, -258f, 13f);
        }
        if (pose.notasMusicales) {
            nota(c, p, -118f, -272f, 18f, 0xFFFFD23F);
            nota(c, p, 122f, -300f, 15f, 0xFF2BE0D0);
        }
    }

    private static void zeta(Canvas c, Paint p, float x, float y, float t, float alfa) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(3f, t * 0.22f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(Pincel.conAlfa(0xFFFFFFFF, alfa));
        Path z = new Path();
        z.moveTo(x - t / 2f, y - t / 2f);
        z.lineTo(x + t / 2f, y - t / 2f);
        z.lineTo(x - t / 2f, y + t / 2f);
        z.lineTo(x + t / 2f, y + t / 2f);
        c.drawPath(z, p);
    }

    private static void nube(Canvas c, Paint p, float x, float y, float r, int color, float alfa) {
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.resplandor(x, y, r, color, alfa));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    private static void gota(Canvas c, Paint p, float x, float y, float r) {
        Path g = new Path();
        g.moveTo(x, y - r * 1.5f);
        g.cubicTo(x + r, y - r * 0.2f, x + r, y + r, x, y + r);
        g.cubicTo(x - r, y + r, x - r, y - r * 0.2f, x, y - r * 1.5f);
        g.close();
        p.reset();
        p.setAntiAlias(true);
        p.setShader(Pincel.vertical(new RectF(x - r, y - r * 1.5f, x + r, y + r),
                0xCC9FD8FF, 0xCC4AA3E0));
        c.drawPath(g, p);
        p.setShader(null);
        p.setColor(0xAAFFFFFF);
        c.drawCircle(x - r * 0.3f, y - r * 0.2f, r * 0.22f, p);
    }

    private static void nota(Canvas c, Paint p, float x, float y, float t, int color) {
        p.reset();
        p.setAntiAlias(true);
        p.setColor(color);
        c.drawOval(new RectF(x - t * 0.5f, y - t * 0.35f, x + t * 0.15f, y + t * 0.35f), p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2.5f, t * 0.16f));
        c.drawLine(x + t * 0.15f, y + t * 0.1f, x + t * 0.15f, y - t * 1.1f, p);
        c.drawLine(x + t * 0.15f, y - t * 1.1f, x + t * 0.75f, y - t * 0.85f, p);
    }

    private static int tintarEnfermo(int piel, float f) {
        if (f <= 0f) return piel;
        return Pincel.mezclar(piel, 0xFF9FD48A, f * 0.55f);
    }
}
