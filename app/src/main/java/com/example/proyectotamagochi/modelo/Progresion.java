package com.example.proyectotamagochi.modelo;

/**
 * Niveles y experiencia. Siete niveles con umbrales acumulados y un desbloqueo
 * concreto por nivel.
 */
public final class Progresion {

    /** XP acumulada necesaria para estar en el nivel (indice = nivel - 1). */
    private static final int[] UMBRALES = { 0, 100, 250, 500, 850, 1300, 1900 };

    public static final int NIVEL_MAXIMO = UMBRALES.length;

    private static final String[] DESBLOQUEOS = {
            "Cuidados basicos y minijuego de memoria",
            "Minijuego Ring de Lucha y red de tetherball en la tienda",
            "Tele de caja con consola en la tienda",
            "Bono permanente: +20% monedas en minijuegos",
            "Cinturon de campeona en la tienda y evolucion disponible",
            "Bono permanente: +25% experiencia en los cuidados",
            "Nivel maximo alcanzado"
    };

    private Progresion() { }

    public static int nivelPara(int xpTotal) {
        int nivel = 1;
        for (int i = 0; i < UMBRALES.length; i++) {
            if (xpTotal >= UMBRALES[i]) nivel = i + 1;
        }
        return nivel;
    }

    /** XP acumulada con la que arranca ese nivel. */
    public static int xpInicioNivel(int nivel) {
        int i = Math.max(1, Math.min(NIVEL_MAXIMO, nivel)) - 1;
        return UMBRALES[i];
    }

    /** XP acumulada necesaria para el siguiente nivel, o -1 si ya es el maximo. */
    public static int xpInicioSiguiente(int nivel) {
        if (nivel >= NIVEL_MAXIMO) return -1;
        return UMBRALES[nivel];
    }

    /** XP avanzada dentro del nivel actual. */
    public static int xpEnNivel(int xpTotal) {
        int nivel = nivelPara(xpTotal);
        return xpTotal - xpInicioNivel(nivel);
    }

    /** XP que pide el nivel actual completo. 0 si ya es el maximo. */
    public static int xpDelNivel(int xpTotal) {
        int nivel = nivelPara(xpTotal);
        int sig = xpInicioSiguiente(nivel);
        if (sig < 0) return 0;
        return sig - xpInicioNivel(nivel);
    }

    /** Avance 0..1 dentro del nivel actual. */
    public static float fraccionNivel(int xpTotal) {
        int total = xpDelNivel(xpTotal);
        if (total <= 0) return 1f;
        return Math.min(1f, (float) xpEnNivel(xpTotal) / total);
    }

    public static String desbloqueoDe(int nivel) {
        int i = Math.max(1, Math.min(NIVEL_MAXIMO, nivel)) - 1;
        return DESBLOQUEOS[i];
    }

    /** Bono de monedas en minijuegos que da el nivel (desbloqueo de nivel 4). */
    public static float bonoMonedasPorNivel(int nivel) {
        return nivel >= 4 ? 1.20f : 1.00f;
    }

    /** Bono de experiencia en los cuidados que da el nivel (desbloqueo de nivel 6). */
    public static float bonoXpPorNivel(int nivel) {
        return nivel >= 6 ? 1.25f : 1.00f;
    }
}
