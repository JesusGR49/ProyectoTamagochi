package com.example.proyectotamagochi.modelo;

/**
 * Una mision con descripcion, avance, estado de completado y recompensa unica.
 *
 * <p>La recompensa se reclama una sola vez por cumplimiento: la bandera
 * {@code reclamada} lo impide y se guarda en la base de datos.
 */
public class Mision {

    public enum Tipo {
        /** Se reinicia cuando cambia el dia del calendario. */
        DIARIA("Diaria"),
        /** No se reinicia nunca. */
        LOGRO("Logro");

        private final String etiqueta;
        Tipo(String etiqueta) { this.etiqueta = etiqueta; }
        public String getEtiqueta() { return etiqueta; }
    }

    public enum Modo {
        /** El progreso se va sumando (ej. "alimenta 3 veces"). */
        ACUMULA,
        /** El progreso guarda el mejor valor visto (ej. "alcanza el nivel 4"). */
        MAXIMO
    }

    private final String id;
    private final Tipo tipo;
    private final Modo modo;
    private final String titulo;
    private final String descripcion;
    private final EventoJuego evento;
    private final int meta;
    private final int recompensaMonedas;
    private final int recompensaXp;

    private int progreso;
    private boolean reclamada;
    /** Dia (yyyy-MM-dd) en que se genero el avance; solo aplica a las diarias. */
    private String dia;

    public Mision(String id, Tipo tipo, Modo modo, String titulo, String descripcion,
                  EventoJuego evento, int meta, int recompensaMonedas, int recompensaXp) {
        this.id = id;
        this.tipo = tipo;
        this.modo = modo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.evento = evento;
        this.meta = Math.max(1, meta);
        this.recompensaMonedas = recompensaMonedas;
        this.recompensaXp = recompensaXp;
    }

    public String getId() { return id; }
    public Tipo getTipo() { return tipo; }
    public Modo getModo() { return modo; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public EventoJuego getEvento() { return evento; }
    public int getMeta() { return meta; }
    public int getRecompensaMonedas() { return recompensaMonedas; }
    public int getRecompensaXp() { return recompensaXp; }

    public int getProgreso() { return progreso; }
    public void setProgreso(int progreso) { this.progreso = Math.max(0, progreso); }

    public boolean isReclamada() { return reclamada; }
    public void setReclamada(boolean reclamada) { this.reclamada = reclamada; }

    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }

    /** Avanza el progreso segun el modo. Devuelve true si cambio algo. */
    public boolean avanzar(int valor) {
        int antes = progreso;
        if (modo == Modo.ACUMULA) {
            if (progreso < meta) progreso = Math.min(meta, progreso + Math.max(0, valor));
        } else {
            progreso = Math.max(progreso, Math.min(meta, valor));
        }
        return progreso != antes;
    }

    public boolean estaCompletada() {
        return progreso >= meta;
    }

    /** Solo se puede reclamar si esta completada y no se reclamo antes. */
    public boolean sePuedeReclamar() {
        return estaCompletada() && !reclamada;
    }

    public int progresoVisible() {
        return Math.min(progreso, meta);
    }

    public String textoAvance() {
        return progresoVisible() + " / " + meta;
    }

    public void reiniciar(String nuevoDia) {
        progreso = 0;
        reclamada = false;
        dia = nuevoDia;
    }
}
