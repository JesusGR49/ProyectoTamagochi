package com.example.proyectotamagochi.modelo;

/**
 * Un articulo comprable. Los alimentos y los articulos de cuidado se consumen
 * al usarse; las decoraciones se equipan en un slot y nunca se gastan.
 */
public class Articulo {

    private final String id;
    private final String nombre;
    private final String descripcion;
    private final TipoArticulo tipo;
    private final int precio;
    /** Nivel minimo para que aparezca disponible en la tienda. */
    private final int nivelRequerido;

    // Efectos sobre las estadisticas (solo consumibles).
    private final float dAlimentacion;
    private final float dFelicidad;
    private final float dEnergia;
    private final float dHigiene;
    private final float dSalud;
    private final float dFuria;

    // Solo decoraciones.
    private final SlotDecoracion slot;
    // Solo accesorios.
    private final SlotAccesorio slotAccesorio;
    /** Confort: cada punto frena 0.5/h el deterioro de Felicidad. */
    private final int confort;

    private Articulo(String id, String nombre, String descripcion, TipoArticulo tipo,
                     int precio, int nivelRequerido,
                     float dAlimentacion, float dFelicidad, float dEnergia,
                     float dHigiene, float dSalud, float dFuria,
                     SlotDecoracion slot, SlotAccesorio slotAccesorio, int confort) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.precio = precio;
        this.nivelRequerido = nivelRequerido;
        this.dAlimentacion = dAlimentacion;
        this.dFelicidad = dFelicidad;
        this.dEnergia = dEnergia;
        this.dHigiene = dHigiene;
        this.dSalud = dSalud;
        this.dFuria = dFuria;
        this.slot = slot;
        this.slotAccesorio = slotAccesorio;
        this.confort = confort;
    }

    /** Crea un consumible (alimento o articulo de cuidado). */
    public static Articulo consumible(String id, String nombre, String descripcion,
                                      TipoArticulo tipo, int precio, int nivelRequerido,
                                      float dAlimentacion, float dFelicidad, float dEnergia,
                                      float dHigiene, float dSalud, float dFuria) {
        return new Articulo(id, nombre, descripcion, tipo, precio, nivelRequerido,
                dAlimentacion, dFelicidad, dEnergia, dHigiene, dSalud, dFuria, null, null, 0);
    }

    /** Crea una decoracion equipable. */
    public static Articulo decoracion(String id, String nombre, String descripcion,
                                      int precio, int nivelRequerido,
                                      SlotDecoracion slot, int confort) {
        return new Articulo(id, nombre, descripcion, TipoArticulo.DECORACION, precio, nivelRequerido,
                0, 0, 0, 0, 0, 0, slot, null, confort);
    }

    /** Crea un accesorio: cambia como se ve la mascota y nunca se gasta. */
    public static Articulo accesorio(String id, String nombre, String descripcion,
                                     int precio, int nivelRequerido,
                                     SlotAccesorio slotAccesorio, int confort) {
        return new Articulo(id, nombre, descripcion, TipoArticulo.ACCESORIO, precio, nivelRequerido,
                0, 0, 0, 0, 0, 0, null, slotAccesorio, confort);
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public TipoArticulo getTipo() { return tipo; }
    public int getPrecio() { return precio; }
    public int getNivelRequerido() { return nivelRequerido; }

    public float getDAlimentacion() { return dAlimentacion; }
    public float getDFelicidad() { return dFelicidad; }
    public float getDEnergia() { return dEnergia; }
    public float getDHigiene() { return dHigiene; }
    public float getDSalud() { return dSalud; }
    public float getDFuria() { return dFuria; }

    public SlotDecoracion getSlot() { return slot; }
    public SlotAccesorio getSlotAccesorio() { return slotAccesorio; }
    public int getConfort() { return confort; }

    public boolean esConsumible() { return tipo.esConsumible(); }

    /** Resumen legible de los efectos, para mostrarlo en la tienda. */
    public String resumenEfectos() {
        if (tipo == TipoArticulo.DECORACION) {
            return slot.getEtiqueta() + " · Confort +" + confort;
        }
        if (tipo == TipoArticulo.ACCESORIO) {
            return slotAccesorio.getEtiqueta() + " · Confort +" + confort;
        }
        StringBuilder sb = new StringBuilder();
        agregarEfecto(sb, "Alim", dAlimentacion);
        agregarEfecto(sb, "Feli", dFelicidad);
        agregarEfecto(sb, "Ener", dEnergia);
        agregarEfecto(sb, "Higi", dHigiene);
        agregarEfecto(sb, "Salu", dSalud);
        agregarEfecto(sb, "Furia", dFuria);
        return sb.length() == 0 ? "Sin efecto" : sb.toString();
    }

    private static void agregarEfecto(StringBuilder sb, String nombre, float valor) {
        if (valor == 0f) return;
        if (sb.length() > 0) sb.append("  ");
        sb.append(nombre).append(valor > 0 ? " +" : " ").append((int) valor);
    }
}
