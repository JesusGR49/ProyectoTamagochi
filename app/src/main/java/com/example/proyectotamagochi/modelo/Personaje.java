package com.example.proyectotamagochi.modelo;

/**
 * Personajes jugables del universo de "Recreo" (Recess, 1997).
 *
 * <p>Cada personaje aporta:
 * <ul>
 *   <li>Estadisticas iniciales distintas.</li>
 *   <li>Un rasgo pasivo propio que modifica numeros reales del juego.</li>
 *   <li>Nombres propios para las dos mecanicas exclusivas (medidor de disciplina
 *       y medidor de caracter), que se comportan igual pero se narran distinto.</li>
 *   <li>Tres rutas de evolucion con nombre propio.</li>
 * </ul>
 *
 * <p>El protagonista del proyecto es {@link #SPINELLI}.
 */
public enum Personaje {

    SPINELLI(
            "SPINELLI",
            "Ashley Spinelli",
            "La mas ruda del recreo. Odia su nombre, ama la lucha libre y no se deja de nadie. "
                    + "Entrenala seguido y aguanta su mal genio.",
            "Rudeza",
            "El entrenamiento le rinde 50% mas Fuerza, pero el bano le sube el doble de Furia.",
            "Fuerza",
            "Furia",
            "Entrenamiento de lucha libre",
            "Modo rudo",
            "La Cruel, campeona del ring",
            "Capitana del recreo",
            "Rebelde solitaria",
            /* alimentacion */ 70, /* felicidad */ 65, /* energia */ 80, /* higiene */ 60, /* salud */ 85,
            1.50f, 2.00f, 1.00f, 1.00f, 1.00f),

    TJ(
            "TJ",
            "T.J. Detweiler",
            "El cerebro de las travesuras y lider del grupo. Siempre trae un plan, "
                    + "aunque se aburre si lo dejas quieto mucho tiempo.",
            "Lider del recreo",
            "Gana 20% mas monedas en minijuegos, pero su Felicidad cae 30% mas rapido.",
            "Astucia",
            "Travesura",
            "Plan maestro",
            "Modo travieso",
            "Rey del recreo",
            "Mente maestra",
            "Lobo solitario",
            /* alimentacion */ 75, /* felicidad */ 75, /* energia */ 75, /* higiene */ 65, /* salud */ 80,
            1.00f, 1.00f, 1.20f, 1.30f, 1.00f),

    GRETCHEN(
            "GRETCHEN",
            "Gretchen Grundler",
            "La cientifica del grupo. Lleva su calculadora Galileo a todos lados y "
                    + "aprende de cada cosa que hace, aunque su salud es delicada.",
            "Cerebro de la pandilla",
            "Todas las acciones le dan 25% mas experiencia, pero su Salud es 25% mas fragil.",
            "Ingenio",
            "Frustracion",
            "Laboratorio portatil",
            "Modo colapso",
            "Premio Nobel del recreo",
            "Inventora oficial",
            "Genio incomprendida",
            /* alimentacion */ 70, /* felicidad */ 70, /* energia */ 70, /* higiene */ 75, /* salud */ 70,
            1.00f, 1.00f, 1.00f, 1.00f, 1.25f);

    private final String clave;
    private final String nombre;
    private final String descripcion;
    private final String rasgoNombre;
    private final String rasgoDescripcion;
    private final String nombreFuerza;
    private final String nombreFuria;
    private final String nombreMecanicaUno;
    private final String nombreMecanicaDos;
    private final String rutaFuerza;
    private final String rutaCuidado;
    private final String rutaRebelde;

    private final int iniAlimentacion;
    private final int iniFelicidad;
    private final int iniEnergia;
    private final int iniHigiene;
    private final int iniSalud;

    /** Multiplicador de Fuerza ganada al entrenar. */
    private final float factorEntrenamiento;
    /** Multiplicador de Furia ganada al banar. */
    private final float factorFuriaBano;
    /** Multiplicador de monedas obtenidas en minijuegos. */
    private final float factorMonedas;
    /** Multiplicador del deterioro de Felicidad. */
    private final float factorDesgasteFelicidad;
    /** Multiplicador del deterioro de Salud. */
    private final float factorDesgasteSalud;

    Personaje(String clave, String nombre, String descripcion,
              String rasgoNombre, String rasgoDescripcion,
              String nombreFuerza, String nombreFuria,
              String nombreMecanicaUno, String nombreMecanicaDos,
              String rutaFuerza, String rutaCuidado, String rutaRebelde,
              int iniAlimentacion, int iniFelicidad, int iniEnergia, int iniHigiene, int iniSalud,
              float factorEntrenamiento, float factorFuriaBano, float factorMonedas,
              float factorDesgasteFelicidad, float factorDesgasteSalud) {
        this.clave = clave;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.rasgoNombre = rasgoNombre;
        this.rasgoDescripcion = rasgoDescripcion;
        this.nombreFuerza = nombreFuerza;
        this.nombreFuria = nombreFuria;
        this.nombreMecanicaUno = nombreMecanicaUno;
        this.nombreMecanicaDos = nombreMecanicaDos;
        this.rutaFuerza = rutaFuerza;
        this.rutaCuidado = rutaCuidado;
        this.rutaRebelde = rutaRebelde;
        this.iniAlimentacion = iniAlimentacion;
        this.iniFelicidad = iniFelicidad;
        this.iniEnergia = iniEnergia;
        this.iniHigiene = iniHigiene;
        this.iniSalud = iniSalud;
        this.factorEntrenamiento = factorEntrenamiento;
        this.factorFuriaBano = factorFuriaBano;
        this.factorMonedas = factorMonedas;
        this.factorDesgasteFelicidad = factorDesgasteFelicidad;
        this.factorDesgasteSalud = factorDesgasteSalud;
    }

    public String getClave() { return clave; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getRasgoNombre() { return rasgoNombre; }
    public String getRasgoDescripcion() { return rasgoDescripcion; }
    public String getNombreFuerza() { return nombreFuerza; }
    public String getNombreFuria() { return nombreFuria; }
    public String getNombreMecanicaUno() { return nombreMecanicaUno; }
    public String getNombreMecanicaDos() { return nombreMecanicaDos; }

    public int getIniAlimentacion() { return iniAlimentacion; }
    public int getIniFelicidad() { return iniFelicidad; }
    public int getIniEnergia() { return iniEnergia; }
    public int getIniHigiene() { return iniHigiene; }
    public int getIniSalud() { return iniSalud; }

    public float getFactorEntrenamiento() { return factorEntrenamiento; }
    public float getFactorFuriaBano() { return factorFuriaBano; }
    public float getFactorMonedas() { return factorMonedas; }
    public float getFactorDesgasteFelicidad() { return factorDesgasteFelicidad; }
    public float getFactorDesgasteSalud() { return factorDesgasteSalud; }

    /** Nombre con el que se presenta cada ruta de evolucion para este personaje. */
    public String nombreRuta(RutaEvolucion ruta) {
        switch (ruta) {
            case FUERZA:   return rutaFuerza;
            case CUIDADO:  return rutaCuidado;
            case REBELDE:  return rutaRebelde;
            default:       return "Forma inicial";
        }
    }

    public static Personaje desdeClave(String clave) {
        if (clave != null) {
            for (Personaje p : values()) {
                if (p.clave.equalsIgnoreCase(clave)) return p;
            }
        }
        return SPINELLI;
    }
}
