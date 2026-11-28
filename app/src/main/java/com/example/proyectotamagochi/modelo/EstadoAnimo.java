package com.example.proyectotamagochi.modelo;

/**
 * Estados visualmente diferenciables de la mascota.
 *
 * <p>El estado nunca se elige con un boton: siempre se deduce de las estadisticas
 * en {@code MotorJuego#estadoActual}. Los seis estados tienen sprite propio.
 */
public enum EstadoAnimo {

    NORMAL("Normal", "Anda tranquila, pero no le vendria mal algo de atencion."),
    FELIZ("Feliz", "Esta de buenas: bien comida, limpia y contenta."),
    TRISTE("Triste", "Algo le falta. Revisa cual barra trae por el suelo."),
    ENFERMO("Enferma", "Se puso mal por descuido. Necesita medicina y descanso."),
    DORMIDO("Dormida", "Esta dormida recuperando energia. No la molestes."),
    FURIOSO("Furiosa", "Ya se harto. En este estado rechaza el bano y la medicina.");

    private final String etiqueta;
    private final String explicacion;

    EstadoAnimo(String etiqueta, String explicacion) {
        this.etiqueta = etiqueta;
        this.explicacion = explicacion;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getExplicacion() { return explicacion; }
}
