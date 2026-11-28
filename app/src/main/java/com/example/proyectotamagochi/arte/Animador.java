package com.example.proyectotamagochi.arte;

import com.example.proyectotamagochi.modelo.EstadoAnimo;

import java.util.Random;

/**
 * El que le da vida al personaje.
 *
 * <p>Mientras nadie la toca, va eligiendo comportamientos al azar: se queda
 * quieta respirando, voltea a ver, se estira, saluda, baila, brinca, patea una
 * pelota imaginaria o se pone a caminar por la escena. Encima de eso corren
 * siempre la respiracion, el parpadeo y el movimiento de la mirada.
 *
 * <p>Cuando el estado de animo no es normal manda el estado: dormida respira
 * lento con sus zetas, enferma se encorva, furiosa patea el piso echando vapor
 * y triste agacha la cabeza.
 */
public class Animador {

    public enum Comportamiento {
        QUIETO(3.2f, 6.0f),
        MIRAR_ALREDEDOR(2.4f, 3.4f),
        ESTIRARSE(2.6f, 2.6f),
        SALUDAR(2.2f, 2.2f),
        BAILAR(5.0f, 5.0f),
        BRINCAR(1.8f, 1.8f),
        PATEAR(2.0f, 2.0f),
        CAMINAR(3.0f, 5.0f);

        final float minDur;
        final float maxDur;

        Comportamiento(float minDur, float maxDur) {
            this.minDur = minDur;
            this.maxDur = maxDur;
        }
    }

    private final Random rnd = new Random();
    private final Pose pose = new Pose();

    private EstadoAnimo estadoActual = EstadoAnimo.NORMAL;
    private Comportamiento comportamiento = Comportamiento.QUIETO;

    private long inicioMs;
    private float duracion = 4f;

    /** Posicion horizontal real dentro de la escena, de -1 a 1. */
    private float posX;
    private float destinoX;
    private float direccion = 1f;

    private long proximoParpadeo;
    private float parpadeoRestante;

    private long proximaMirada;
    private float miradaX, miradaY;
    private float miradaObjX, miradaObjY;

    private boolean iniciado;

    /** Fuerza un gesto puntual, por ejemplo cuando el jugador la alimenta. */
    private Comportamiento gestoPedido;

    public void pedirGesto(Comportamiento c) {
        gestoPedido = c;
    }

    public Comportamiento getComportamiento() {
        return comportamiento;
    }

    /** Calcula la pose de este cuadro. */
    public Pose actualizar(long ahoraMs, EstadoAnimo estado) {
        if (!iniciado) {
            iniciado = true;
            inicioMs = ahoraMs;
            proximoParpadeo = ahoraMs + 1500;
            proximaMirada = ahoraMs + 1200;
            estadoActual = estado;
        }

        if (estado != estadoActual) {
            estadoActual = estado;
            cambiarA(elegirComportamiento(), ahoraMs);
        }

        pose.reiniciar();

        float t = (ahoraMs - inicioMs) / 1000f;
        float ciclo = ahoraMs / 1000f;

        switch (estado) {
            case DORMIDO: dormida(ciclo); break;
            case ENFERMO: enferma(ciclo); break;
            case FURIOSO: furiosa(ciclo); break;
            case TRISTE:  triste(ciclo); break;
            default:      despierta(ahoraMs, t, ciclo, estado); break;
        }

        return pose;
    }

    // ==================================================================
    //  Estados que mandan sobre el comportamiento
    // ==================================================================

    private void dormida(float ciclo) {
        float respira = (float) Math.sin(ciclo * 1.1f);
        pose.escalaY = 1f + respira * 0.045f;
        pose.escalaX = 1f - respira * 0.030f;
        pose.y = 6f + respira * 3f;
        pose.giro = 6f;
        pose.giroCabeza = 10f;
        pose.aperturaOjos = 0f;
        pose.boca = 0.15f;
        pose.bocaAbierta = 0.18f + respira * 0.10f;
        pose.brazoIzq = 14f;
        pose.brazoDer = 10f;
        pose.rubor = 0.45f;
        pose.zzz = true;
    }

    private void enferma(float ciclo) {
        float tambaleo = (float) Math.sin(ciclo * 1.6f);
        pose.escalaY = 0.95f + tambaleo * 0.02f;
        pose.y = 8f;
        pose.giro = tambaleo * 4f;
        pose.giroCabeza = 8f + tambaleo * 4f;
        pose.aperturaOjos = 0.42f;
        pose.boca = -0.55f;
        pose.cejas = 0.8f;
        pose.miradaY = 0.35f;
        pose.brazoIzq = 10f;
        pose.brazoDer = 10f;
        pose.rubor = 0.15f;
        pose.gotita = true;
        pose.curita = true;
        pose.enfermiza = 1f;
    }

    private void furiosa(float ciclo) {
        float golpe = Math.abs((float) Math.sin(ciclo * 5.0f));
        pose.escalaY = 1f + golpe * 0.06f;
        pose.escalaX = 1f - golpe * 0.05f;
        pose.y = -golpe * 7f;
        pose.giro = (float) Math.sin(ciclo * 9.0f) * 3.5f;
        pose.giroCabeza = -(float) Math.sin(ciclo * 9.0f) * 4f;
        pose.aperturaOjos = 0.85f;
        pose.boca = -0.9f;
        pose.bocaAbierta = 0.55f;
        pose.cejas = -1f;
        pose.brazoIzq = -38f - golpe * 16f;
        pose.brazoDer = -38f - golpe * 16f;
        pose.rubor = 0.95f;
        pose.vapor = true;
    }

    private void triste(float ciclo) {
        float vaiven = (float) Math.sin(ciclo * 1.2f);
        pose.escalaY = 0.96f + vaiven * 0.015f;
        pose.y = 7f;
        pose.giroCabeza = 12f + vaiven * 3f;
        pose.giro = vaiven * 2f;
        pose.aperturaOjos = 0.55f;
        pose.miradaY = 0.55f;
        pose.boca = -0.8f;
        pose.cejas = 0.9f;
        pose.brazoIzq = 8f;
        pose.brazoDer = 8f;
        pose.rubor = 0.2f;
    }

    // ==================================================================
    //  Normal y feliz: aqui si hay comportamientos al azar
    // ==================================================================

    private void despierta(long ahoraMs, float t, float ciclo, EstadoAnimo estado) {
        if (gestoPedido != null) {
            cambiarA(gestoPedido, ahoraMs);
            gestoPedido = null;
            t = 0f;
        } else if (t >= duracion) {
            cambiarA(elegirComportamiento(), ahoraMs);
            t = 0f;
        }

        // Respiracion de fondo, siempre presente.
        float respira = (float) Math.sin(ciclo * 1.9f);
        pose.escalaY = 1f + respira * 0.028f;
        pose.escalaX = 1f - respira * 0.020f;
        pose.y = -respira * 2.0f;

        boolean feliz = estado == EstadoAnimo.FELIZ;
        pose.boca = feliz ? 0.85f : 0.45f;
        pose.rubor = feliz ? 0.7f : 0.35f;
        pose.direccion = direccion;
        pose.x = posX;

        float p = duracion <= 0f ? 1f : Math.max(0f, Math.min(1f, t / duracion));

        switch (comportamiento) {
            case MIRAR_ALREDEDOR:
                pose.giroCabeza = (float) Math.sin(t * 2.2f) * 13f;
                break;

            case ESTIRARSE: {
                float e = Pincel.rebote(p);
                pose.brazoIzq = -150f * e;
                pose.brazoDer = -150f * e;
                pose.escalaY += 0.10f * e;
                pose.y -= 8f * e;
                pose.bocaAbierta = 0.75f * e;        // bostezo
                pose.aperturaOjos = 1f - 0.85f * e;
                break;
            }

            case SALUDAR: {
                float e = Pincel.rebote(p);
                pose.brazoDer = -125f * e + (float) Math.sin(t * 13f) * 16f * e;
                pose.giroCabeza = -5f * e;
                pose.boca = 0.95f;
                pose.bocaAbierta = 0.30f * e;
                break;
            }

            case BAILAR: {
                float golpe = (float) Math.sin(t * 6.6f);
                float golpe2 = (float) Math.sin(t * 3.3f);
                pose.giro = golpe2 * 9f;
                pose.giroCabeza = -golpe2 * 7f;
                pose.y -= Math.abs(golpe) * 9f;
                pose.escalaY += Math.abs(golpe) * 0.05f;
                pose.brazoIzq = -95f + golpe * 42f;
                pose.brazoDer = -95f - golpe * 42f;
                pose.pasoIzq = golpe * 5f;
                pose.pasoDer = -golpe * 5f;
                pose.boca = 1f;
                pose.bocaAbierta = 0.45f + golpe * 0.18f;
                pose.rubor = 0.85f;
                pose.notasMusicales = true;
                break;
            }

            case BRINCAR: {
                float salto = Pincel.rebote(p);
                pose.y -= 46f * salto;
                pose.escalaY += 0.12f * (float) Math.sin(p * Math.PI * 2f);
                pose.escalaX -= 0.10f * (float) Math.sin(p * Math.PI * 2f);
                pose.brazoIzq = -70f * salto;
                pose.brazoDer = -70f * salto;
                pose.pasoIzq = 7f * salto;
                pose.pasoDer = -7f * salto;
                pose.boca = 1f;
                pose.bocaAbierta = 0.5f * salto;
                break;
            }

            case PATEAR: {
                float patada = Pincel.rebote(Math.min(1f, p * 1.6f));
                pose.pasoDer = -26f * patada;
                pose.giro = -6f * patada;
                pose.brazoIzq = -30f * patada;
                pose.brazoDer = 22f * patada;
                pose.bocaAbierta = 0.4f * patada;
                break;
            }

            case CAMINAR: {
                float paso = destinoX - posX;
                float avance = 0.0075f;
                if (Math.abs(paso) > 0.02f) {
                    direccion = paso > 0 ? 1f : -1f;
                    posX += Math.signum(paso) * Math.min(avance, Math.abs(paso));
                    float balanceo = (float) Math.sin(t * 8.5f);
                    pose.pasoIzq = balanceo * 13f;
                    pose.pasoDer = -balanceo * 13f;
                    pose.brazoIzq = -balanceo * 26f;
                    pose.brazoDer = balanceo * 26f;
                    pose.y -= Math.abs(balanceo) * 3.0f;
                    pose.giro = balanceo * 2.5f;
                }
                pose.x = posX;
                pose.direccion = direccion;
                break;
            }

            case QUIETO:
            default:
                pose.giroCabeza = (float) Math.sin(ciclo * 0.8f) * 3.5f;
                pose.brazoIzq = (float) Math.sin(ciclo * 1.7f) * 4f;
                pose.brazoDer = -(float) Math.sin(ciclo * 1.7f) * 4f;
                break;
        }

        aplicarParpadeo(ahoraMs);
        aplicarMirada(ahoraMs);
    }

    // ==================================================================
    //  Capas que corren siempre
    // ==================================================================

    private void aplicarParpadeo(long ahoraMs) {
        if (parpadeoRestante > 0f) {
            parpadeoRestante -= 16f;
            float f = Math.max(0f, parpadeoRestante / 140f);
            pose.aperturaOjos = Math.min(pose.aperturaOjos, Math.abs(1f - 2f * f));
            if (parpadeoRestante <= 0f) {
                proximoParpadeo = ahoraMs + 2200 + rnd.nextInt(3200);
            }
        } else if (ahoraMs >= proximoParpadeo) {
            parpadeoRestante = 140f;
        }
    }

    private void aplicarMirada(long ahoraMs) {
        if (ahoraMs >= proximaMirada) {
            miradaObjX = (rnd.nextFloat() - 0.5f) * 1.5f;
            miradaObjY = (rnd.nextFloat() - 0.5f) * 0.8f;
            proximaMirada = ahoraMs + 1400 + rnd.nextInt(2600);
        }
        miradaX = Pincel.lerp(miradaX, miradaObjX, 0.08f);
        miradaY = Pincel.lerp(miradaY, miradaObjY, 0.08f);
        pose.miradaX += miradaX;
        pose.miradaY += miradaY;
    }

    // ==================================================================

    private void cambiarA(Comportamiento c, long ahoraMs) {
        comportamiento = c;
        inicioMs = ahoraMs;
        duracion = c.minDur + rnd.nextFloat() * (c.maxDur - c.minDur);
        if (c == Comportamiento.CAMINAR) {
            destinoX = (rnd.nextFloat() - 0.5f) * 1.5f;
        }
    }

    /** Sorteo con pesos: lo normal es estar quieta, lo demas pasa de vez en cuando. */
    private Comportamiento elegirComportamiento() {
        boolean feliz = estadoActual == EstadoAnimo.FELIZ;
        int n = rnd.nextInt(100);
        if (feliz) {
            if (n < 22) return Comportamiento.BAILAR;
            if (n < 38) return Comportamiento.BRINCAR;
            if (n < 52) return Comportamiento.SALUDAR;
            if (n < 68) return Comportamiento.CAMINAR;
            if (n < 78) return Comportamiento.PATEAR;
            if (n < 88) return Comportamiento.MIRAR_ALREDEDOR;
            return Comportamiento.QUIETO;
        }
        if (n < 30) return Comportamiento.QUIETO;
        if (n < 50) return Comportamiento.CAMINAR;
        if (n < 62) return Comportamiento.MIRAR_ALREDEDOR;
        if (n < 72) return Comportamiento.ESTIRARSE;
        if (n < 82) return Comportamiento.PATEAR;
        if (n < 91) return Comportamiento.SALUDAR;
        return Comportamiento.BAILAR;
    }
}
