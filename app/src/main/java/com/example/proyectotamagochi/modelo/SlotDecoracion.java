package com.example.proyectotamagochi.modelo;

/**
 * Las tres posiciones fijas de la habitacion. Cada slot acepta solo
 * decoraciones de su tipo y guarda una sola pieza a la vez.
 */
public enum SlotDecoracion {
    PARED("Pared"),
    SUELO("Suelo"),
    MESA("Mesa");

    private final String etiqueta;

    SlotDecoracion(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    public static SlotDecoracion desdeClave(String clave) {
        if (clave != null) {
            for (SlotDecoracion s : values()) {
                if (s.name().equalsIgnoreCase(clave)) return s;
            }
        }
        return null;
    }
}
