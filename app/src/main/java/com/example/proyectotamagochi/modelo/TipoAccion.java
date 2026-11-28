package com.example.proyectotamagochi.modelo;

/**
 * Las acciones de cuidado. Cada una modifica al menos dos estadisticas,
 * revisa restricciones, devuelve mensaje y se guarda.
 */
public enum TipoAccion {

    ALIMENTAR("Alimentar", 0,
            "Gasta un alimento del inventario. Sube Alimentacion y Felicidad."),

    JUGAR("Jugar", 15,
            "Un rato de juego libre. Sube Felicidad, gasta Energia, Alimentacion e Higiene."),

    DORMIR("Dormir", 0,
            "Se duerme y recupera Energia con el paso del tiempo. No puede hacer nada mas."),

    DESPERTAR("Despertar", 0,
            "La levanta antes de tiempo. Si durmio poco, se molesta."),

    BANAR("Banar", 8,
            "Higiene al tope y algo de Salud, pero baja la Felicidad y le sube el caracter."),

    CURAR("Curar", 0,
            "Gasta un articulo de cuidado. Sube Salud, baja un poco la Felicidad."),

    ENTRENAR("Entrenar", 25,
            "Mecanica propia: sube Fuerza y Felicidad, gasta Energia y Alimentacion.");

    private final String etiqueta;
    private final int costoEnergia;
    private final String descripcion;

    TipoAccion(String etiqueta, int costoEnergia, String descripcion) {
        this.etiqueta = etiqueta;
        this.costoEnergia = costoEnergia;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() { return etiqueta; }
    public int getCostoEnergia() { return costoEnergia; }
    public String getDescripcion() { return descripcion; }
}
