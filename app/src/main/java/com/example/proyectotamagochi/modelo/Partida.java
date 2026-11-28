package com.example.proyectotamagochi.modelo;

/**
 * Estado completo de una partida. Es lo que se guarda y se recupera entero:
 * personaje, estadisticas, ultimo tiempo de actualizacion, monedas, inventario,
 * decoracion equipada, experiencia, nivel, misiones, evolucion y records.
 */
public class Partida {

    public static final int MONEDAS_INICIALES = 60;

    private long id = -1;
    private long cuentaId = -1;

    // ---------- Identidad ----------
    private String nombreMascota = "Spinelli";
    private Personaje personaje = Personaje.SPINELLI;
    /** 1 = forma inicial, 2 = evolucionada. */
    private int etapa = 1;
    private RutaEvolucion ruta = RutaEvolucion.NINGUNA;
    /** Dificultad elegida al crear la partida: multiplica el deterioro. */
    private float dificultad = 1.0f;

    // ---------- Estado ----------
    private final Necesidades necesidades = new Necesidades();
    private boolean durmiendo;

    // ---------- Economia y progreso ----------
    private int monedas = MONEDAS_INICIALES;
    private int xp;
    private int nivel = 1;

    // ---------- Tiempo ----------
    private long ultimaActualizacion = System.currentTimeMillis();
    private long creada = System.currentTimeMillis();
    /** Dia yyyy-MM-dd de la ultima sesion, para renovar las misiones diarias. */
    private String ultimoDia = "";
    /** Marcas de tiempo para los tiempos de espera. */
    private long ultimoJugar;
    private long ultimoEntrenar;
    /** Momento en que se durmio, para calcular el fin del descanso. */
    private long inicioSueno;

    // ---------- Contadores (historial de cuidado) ----------
    private int contAlimentar;
    private int contJugar;
    private int contEntrenar;
    private int contBanar;
    private int contCurar;
    private int contDormir;
    private int minijuegosJugados;
    private int minijuegosGanados;

    // ---------- Promedio historico de bienestar ----------
    private double sumaBienestar;
    private int muestrasBienestar;

    // ---------- Records ----------
    private int recordMemoria;
    private int recordReflejos;
    private int recordAtrapar;
    private int recordSalto;

    // ---------- Colecciones ----------
    private final Inventario inventario = new Inventario();
    private final GestorMisiones misiones = new GestorMisiones();

    // ===================== Getters / setters =====================

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCuentaId() { return cuentaId; }
    public void setCuentaId(long cuentaId) { this.cuentaId = cuentaId; }

    public String getNombreMascota() { return nombreMascota; }
    public void setNombreMascota(String n) {
        if (n != null && !n.trim().isEmpty()) this.nombreMascota = n.trim();
    }

    public Personaje getPersonaje() { return personaje; }
    public void setPersonaje(Personaje p) { if (p != null) this.personaje = p; }

    public int getEtapa() { return etapa; }
    public void setEtapa(int etapa) { this.etapa = Math.max(1, Math.min(2, etapa)); }

    public RutaEvolucion getRuta() { return ruta; }
    public void setRuta(RutaEvolucion ruta) { this.ruta = ruta == null ? RutaEvolucion.NINGUNA : ruta; }

    public float getDificultad() { return dificultad; }
    public void setDificultad(float d) { this.dificultad = Math.max(0.5f, Math.min(2.0f, d)); }

    public Necesidades getNecesidades() { return necesidades; }

    public boolean isDurmiendo() { return durmiendo; }
    public void setDurmiendo(boolean durmiendo) { this.durmiendo = durmiendo; }

    public int getMonedas() { return monedas; }
    public void setMonedas(int monedas) { this.monedas = Math.max(0, monedas); }
    public void sumarMonedas(int d) { setMonedas(monedas + d); }

    public boolean puedePagar(int precio) { return monedas >= precio; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = Math.max(0, xp); }
    public void sumarXp(int d) { setXp(xp + d); }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = Math.max(1, Math.min(Progresion.NIVEL_MAXIMO, nivel)); }

    public long getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(long t) { this.ultimaActualizacion = t; }

    public long getCreada() { return creada; }
    public void setCreada(long creada) { this.creada = creada; }

    public String getUltimoDia() { return ultimoDia; }
    public void setUltimoDia(String ultimoDia) { this.ultimoDia = ultimoDia == null ? "" : ultimoDia; }

    public long getUltimoJugar() { return ultimoJugar; }
    public void setUltimoJugar(long t) { this.ultimoJugar = t; }

    public long getUltimoEntrenar() { return ultimoEntrenar; }
    public void setUltimoEntrenar(long t) { this.ultimoEntrenar = t; }

    public long getInicioSueno() { return inicioSueno; }
    public void setInicioSueno(long t) { this.inicioSueno = t; }

    public int getContAlimentar() { return contAlimentar; }
    public void setContAlimentar(int v) { this.contAlimentar = v; }

    public int getContJugar() { return contJugar; }
    public void setContJugar(int v) { this.contJugar = v; }

    public int getContEntrenar() { return contEntrenar; }
    public void setContEntrenar(int v) { this.contEntrenar = v; }

    public int getContBanar() { return contBanar; }
    public void setContBanar(int v) { this.contBanar = v; }

    public int getContCurar() { return contCurar; }
    public void setContCurar(int v) { this.contCurar = v; }

    public int getContDormir() { return contDormir; }
    public void setContDormir(int v) { this.contDormir = v; }

    public int getMinijuegosJugados() { return minijuegosJugados; }
    public void setMinijuegosJugados(int v) { this.minijuegosJugados = v; }

    public int getMinijuegosGanados() { return minijuegosGanados; }
    public void setMinijuegosGanados(int v) { this.minijuegosGanados = v; }

    public double getSumaBienestar() { return sumaBienestar; }
    public void setSumaBienestar(double v) { this.sumaBienestar = v; }

    public int getMuestrasBienestar() { return muestrasBienestar; }
    public void setMuestrasBienestar(int v) { this.muestrasBienestar = v; }

    public int getRecordMemoria() { return recordMemoria; }
    public void setRecordMemoria(int v) { this.recordMemoria = Math.max(0, v); }

    public int getRecordReflejos() { return recordReflejos; }
    public void setRecordReflejos(int v) { this.recordReflejos = Math.max(0, v); }

    public int getRecordAtrapar() { return recordAtrapar; }
    public void setRecordAtrapar(int v) { this.recordAtrapar = Math.max(0, v); }

    public int getRecordSalto() { return recordSalto; }
    public void setRecordSalto(int v) { this.recordSalto = Math.max(0, v); }

    public Inventario getInventario() { return inventario; }
    public GestorMisiones getMisiones() { return misiones; }

    // ===================== Derivados =====================

    /** Promedio historico de bienestar (0..100). Entra en la regla de evolucion. */
    public float promedioHistoricoBienestar() {
        if (muestrasBienestar <= 0) return necesidades.promedioBienestar();
        return (float) (sumaBienestar / muestrasBienestar);
    }

    /** Toma una muestra del bienestar actual para el historial. */
    public void muestrearBienestar() {
        sumaBienestar += necesidades.promedioBienestar();
        muestrasBienestar++;
    }

    public boolean yaEvoluciono() {
        return etapa >= 2 && ruta != RutaEvolucion.NINGUNA;
    }

    /** Nombre de la forma actual: inicial o el de la ruta alcanzada. */
    public String nombreForma() {
        if (!yaEvoluciono()) return personaje.getNombre() + " (forma inicial)";
        return personaje.nombreRuta(ruta);
    }

    public int accionesTotales() {
        return contAlimentar + contJugar + contEntrenar + contBanar + contCurar + contDormir;
    }

    /** Monedas totales que da un minijuego, con todos los bonos aplicados. */
    public float multiplicadorMonedas() {
        float m = personaje.getFactorMonedas() * Progresion.bonoMonedasPorNivel(nivel);
        // Bono de fuerza: mecanica propia (hasta +50%).
        m *= 1f + (necesidades.getFuerza() / 200f);
        if (ruta == RutaEvolucion.FUERZA && etapa >= 2) m *= 1.40f;
        if (ruta == RutaEvolucion.REBELDE && etapa >= 2) m *= 0.80f;
        return m;
    }

    /** Multiplicador de experiencia con los bonos de nivel, personaje y evolucion. */
    public float multiplicadorXp() {
        float m = Progresion.bonoXpPorNivel(nivel);
        if (personaje == Personaje.GRETCHEN) m *= 1.25f;
        if (ruta == RutaEvolucion.CUIDADO && etapa >= 2) m *= 1.30f;
        return m;
    }

    /** La ruta REBELDE deja de sufrir el bloqueo por caracter. */
    public boolean inmuneAlCaracter() {
        return etapa >= 2 && ruta == RutaEvolucion.REBELDE;
    }

    /** Energia que cuesta entrenar, con el descuento de la ruta de fuerza. */
    public int costoEntrenar() {
        int base = TipoAccion.ENTRENAR.getCostoEnergia();
        if (etapa >= 2 && ruta == RutaEvolucion.FUERZA) return Math.round(base * 0.70f);
        return base;
    }
}
