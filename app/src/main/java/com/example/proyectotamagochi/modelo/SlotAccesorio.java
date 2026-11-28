package com.example.proyectotamagochi.modelo;

/**
 * Los tres lugares donde la mascota puede llevar un accesorio puesto.
 *
 * <p>Cada slot acepta una sola pieza a la vez. Si no hay nada equipado, se ve
 * con su ropa de siempre.
 */
public enum SlotAccesorio {
    SOMBRERO("Cabeza", "Gorros, gorras, cascos y mascaras"),
    ROPA("Ropa", "Chaquetas, sudaderas y trajes"),
    EXTRA("Extra", "Lentes, audifonos y bufandas");

    private final String etiqueta;
    private final String descripcion;

    SlotAccesorio(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getDescripcion() { return descripcion; }

    public static SlotAccesorio desdeClave(String clave) {
        if (clave != null) {
            for (SlotAccesorio s : values()) {
                if (s.name().equalsIgnoreCase(clave)) return s;
            }
        }
        return null;
    }
}
