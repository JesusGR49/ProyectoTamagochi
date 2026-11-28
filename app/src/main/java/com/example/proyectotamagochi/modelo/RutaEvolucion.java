package com.example.proyectotamagochi.modelo;

/**
 * Rutas alternativas de evolucion.
 *
 * <p>La ruta NO se elige a mano: {@code Evolucion} la calcula con una regla medible
 * sobre el historial de cuidado del jugador. Cada ruta da una ventaja real distinta.
 */
public enum RutaEvolucion {

    /** Forma inicial, antes de evolucionar. */
    NINGUNA("", ""),

    /** Gano el entrenamiento y los minijuegos. */
    FUERZA("Ventaja: +40% monedas en minijuegos y entrenar cuesta 30% menos energia.",
            "Se la paso entrenando y peleando en el ring."),

    /** Gano el buen cuidado y las misiones. */
    CUIDADO("Ventaja: las necesidades bajan 25% mas lento y gana +30% de experiencia.",
            "La cuidaste muy bien y cumplio sus misiones."),

    /** Gano el descuido: sobrevivio sola. */
    REBELDE("Ventaja: inmune al bloqueo por caracter, pero gana 20% menos monedas.",
            "Crecio a su manera, casi sin ayuda de nadie.");

    private final String ventaja;
    private final String motivo;

    RutaEvolucion(String ventaja, String motivo) {
        this.ventaja = ventaja;
        this.motivo = motivo;
    }

    public String getVentaja() { return ventaja; }
    public String getMotivo() { return motivo; }

    public static RutaEvolucion desdeClave(String clave) {
        if (clave != null) {
            for (RutaEvolucion r : values()) {
                if (r.name().equalsIgnoreCase(clave)) return r;
            }
        }
        return NINGUNA;
    }
}
