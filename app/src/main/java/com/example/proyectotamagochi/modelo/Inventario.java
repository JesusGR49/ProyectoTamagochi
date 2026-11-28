package com.example.proyectotamagochi.modelo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Inventario de la partida: cuantas piezas tiene de cada articulo y que
 * decoracion esta equipada en cada uno de los tres slots.
 *
 * <p>Regla dura: no se puede equipar algo que no se posee.
 */
public class Inventario {

    private final Map<String, Integer> cantidades = new LinkedHashMap<>();
    private final Map<SlotDecoracion, String> equipado = new EnumMap<>(SlotDecoracion.class);
    private final Map<SlotAccesorio, String> accesorios = new EnumMap<>(SlotAccesorio.class);

    public int cantidad(String idArticulo) {
        Integer n = cantidades.get(idArticulo);
        return n == null ? 0 : n;
    }

    public boolean tiene(String idArticulo) {
        return cantidad(idArticulo) > 0;
    }

    public void agregar(String idArticulo, int n) {
        if (n <= 0) return;
        cantidades.put(idArticulo, cantidad(idArticulo) + n);
    }

    /** Gasta una pieza. Devuelve false si no habia. */
    public boolean consumir(String idArticulo) {
        int n = cantidad(idArticulo);
        if (n <= 0) return false;
        if (n == 1) {
            cantidades.remove(idArticulo);
            // Si era una decoracion equipada, hay que retirarla.
            for (SlotDecoracion s : SlotDecoracion.values()) {
                if (idArticulo.equals(equipado.get(s))) equipado.remove(s);
            }
            for (SlotAccesorio s : SlotAccesorio.values()) {
                if (idArticulo.equals(accesorios.get(s))) accesorios.remove(s);
            }
        } else {
            cantidades.put(idArticulo, n - 1);
        }
        return true;
    }

    public Map<String, Integer> todas() {
        return cantidades;
    }

    /** Articulos que el jugador posee, de un tipo dado. */
    public List<Articulo> poseidosDeTipo(TipoArticulo tipo) {
        List<Articulo> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cantidades.entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) continue;
            Articulo a = Catalogo.porId(e.getKey());
            if (a != null && a.getTipo() == tipo) out.add(a);
        }
        return out;
    }

    public int totalConsumibles() {
        int t = 0;
        for (Map.Entry<String, Integer> e : cantidades.entrySet()) {
            Articulo a = Catalogo.porId(e.getKey());
            if (a != null && a.esConsumible()) t += e.getValue();
        }
        return t;
    }

    public int accesoriosPoseidos() {
        int t = 0;
        for (String id : cantidades.keySet()) {
            Articulo a = Catalogo.porId(id);
            if (a != null && a.getTipo() == TipoArticulo.ACCESORIO) t++;
        }
        return t;
    }

    // ------------------- Accesorios -------------------

    /** Pone un accesorio. Falla si no se posee o si no es accesorio. */
    public boolean equiparAccesorio(String idArticulo) {
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.ACCESORIO) return false;
        if (!tiene(idArticulo)) return false;
        accesorios.put(a.getSlotAccesorio(), idArticulo);
        return true;
    }

    public void retirarAccesorio(SlotAccesorio slot) {
        accesorios.remove(slot);
    }

    public String accesorioEn(SlotAccesorio slot) {
        return accesorios.get(slot);
    }

    public boolean accesorioEstaPuesto(String idArticulo) {
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getSlotAccesorio() == null) return false;
        return idArticulo.equals(accesorios.get(a.getSlotAccesorio()));
    }

    public Map<SlotAccesorio, String> accesoriosEquipados() {
        return accesorios;
    }

    public int accesoriosPuestos() {
        return accesorios.size();
    }

    public int decoracionesPoseidas() {
        int t = 0;
        for (String id : cantidades.keySet()) {
            Articulo a = Catalogo.porId(id);
            if (a != null && a.getTipo() == TipoArticulo.DECORACION) t++;
        }
        return t;
    }

    // ------------------- Equipamiento -------------------

    /**
     * Equipa una decoracion en su slot. Falla si no se posee el articulo,
     * si no existe o si no es una decoracion.
     */
    public boolean equipar(String idArticulo) {
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.DECORACION) return false;
        if (!tiene(idArticulo)) return false;
        equipado.put(a.getSlot(), idArticulo);
        return true;
    }

    public void retirar(SlotDecoracion slot) {
        equipado.remove(slot);
    }

    public String equipadoEn(SlotDecoracion slot) {
        return equipado.get(slot);
    }

    public boolean estaEquipado(String idArticulo) {
        return idArticulo != null && idArticulo.equals(equipadoEn(slotDe(idArticulo)));
    }

    private static SlotDecoracion slotDe(String idArticulo) {
        Articulo a = Catalogo.porId(idArticulo);
        return a == null ? null : a.getSlot();
    }

    public Map<SlotDecoracion, String> equipados() {
        return equipado;
    }

    public int slotsOcupados() {
        return equipado.size();
    }

    /** Suma del confort de las decoraciones equipadas: frena el deterioro de Felicidad. */
    public int confortTotal() {
        int t = 0;
        for (String id : equipado.values()) {
            Articulo a = Catalogo.porId(id);
            if (a != null) t += a.getConfort();
        }
        for (String id : accesorios.values()) {
            Articulo a = Catalogo.porId(id);
            if (a != null) t += a.getConfort();
        }
        return t;
    }

    public void limpiar() {
        cantidades.clear();
        equipado.clear();
        accesorios.clear();
    }
}
