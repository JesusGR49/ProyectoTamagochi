package com.example.proyectotamagochi.arte;

/**
 * Los parametros que mueve la animacion. El artista solo sabe dibujar una pose;
 * el animador es quien decide los numeros cuadro a cuadro.
 *
 * <p>Separarlo asi permite que el mismo dibujo sirva para respirar, bailar,
 * caminar o dormir sin tener que redibujar nada.
 */
public class Pose {

    /** Posicion dentro de la escena, de -1 (izquierda) a 1 (derecha). */
    public float x;
    /** Desplazamiento vertical; negativo sube. En unidades del personaje. */
    public float y;

    /** Aplastamiento y estiramiento. 1 = normal. */
    public float escalaX = 1f;
    public float escalaY = 1f;

    /** Giro de todo el cuerpo, en grados. */
    public float giro;
    /** Inclinacion de la cabeza, en grados. */
    public float giroCabeza;

    /** Angulos de los brazos. 0 = colgando; negativo levanta. */
    public float brazoIzq;
    public float brazoDer;

    /** Separacion de las piernas al caminar, en unidades del personaje. */
    public float pasoIzq;
    public float pasoDer;

    /** 1 = ojos bien abiertos, 0 = cerrados. */
    public float aperturaOjos = 1f;
    /** Hacia donde ven las pupilas, de -1 a 1. */
    public float miradaX;
    public float miradaY;

    /** -1 boca triste, 0 neutra, 1 sonrisa. */
    public float boca;
    /** 0 cerrada, 1 bien abierta. */
    public float bocaAbierta;

    /** -1 cejas enojadas, 0 normales, 1 preocupadas. */
    public float cejas;

    /** Intensidad del rubor en las mejillas, de 0 a 1. */
    public float rubor = 0.35f;

    /** Hacia donde ve el personaje: 1 derecha, -1 izquierda. */
    public float direccion = 1f;

    /** Adornos opcionales que dibuja el artista. */
    public boolean zzz;
    public boolean vapor;
    public boolean gotita;
    public boolean notasMusicales;
    public boolean curita;
    /** Tinte verdoso de enfermedad, de 0 a 1. */
    public float enfermiza;

    public void reiniciar() {
        x = 0f;
        y = 0f;
        escalaX = 1f;
        escalaY = 1f;
        giro = 0f;
        giroCabeza = 0f;
        brazoIzq = 0f;
        brazoDer = 0f;
        pasoIzq = 0f;
        pasoDer = 0f;
        aperturaOjos = 1f;
        miradaX = 0f;
        miradaY = 0f;
        boca = 0f;
        bocaAbierta = 0f;
        cejas = 0f;
        rubor = 0.35f;
        direccion = 1f;
        zzz = false;
        vapor = false;
        gotita = false;
        notasMusicales = false;
        curita = false;
        enfermiza = 0f;
    }
}
