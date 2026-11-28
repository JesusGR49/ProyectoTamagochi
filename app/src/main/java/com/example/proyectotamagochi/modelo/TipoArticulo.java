package com.example.proyectotamagochi.modelo;

/** Clasificacion de los articulos de la tienda. */
public enum TipoArticulo {
    /** Se consume al usarse: baja la cantidad en el inventario. */
    ALIMENTO("Alimentos"),
    /** Se consume al usarse: jabon, botiquin, jarabe. */
    CUIDADO("Cuidado"),
    /** No se consume: se equipa y se retira de la habitacion. */
    DECORACION("Decoracion"),
    /** No se consume: cambia como se ve la mascota. */
    ACCESORIO("Accesorios");

    private final String etiqueta;

    TipoArticulo(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    public boolean esConsumible() { return this == ALIMENTO || this == CUIDADO; }
}
