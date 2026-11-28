package com.example.proyectotamagochi.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que devuelve el motor cuando se intenta una accion: si se pudo o no,
 * el mensaje para el jugador y los cambios exactos que hubo.
 */
public class ResultadoAccion {

    private final boolean exito;
    private final String mensaje;
    private final Map<Indicador, Float> cambios = new LinkedHashMap<>();
    private final List<Mision> misionesCompletadas = new ArrayList<>();

    private int xpGanado;
    private int monedasGanadas;
    private int nivelAnterior;
    private int nivelNuevo;

    private ResultadoAccion(boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public static ResultadoAccion ok(String mensaje) {
        return new ResultadoAccion(true, mensaje);
    }

    public static ResultadoAccion error(String mensaje) {
        return new ResultadoAccion(false, mensaje);
    }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }

    public void registrarCambio(Indicador ind, float delta) {
        if (delta == 0f) return;
        Float previo = cambios.get(ind);
        cambios.put(ind, (previo == null ? 0f : previo) + delta);
    }

    public Map<Indicador, Float> getCambios() { return cambios; }

    public int getXpGanado() { return xpGanado; }
    public void setXpGanado(int xpGanado) { this.xpGanado = xpGanado; }

    public int getMonedasGanadas() { return monedasGanadas; }
    public void setMonedasGanadas(int monedasGanadas) { this.monedasGanadas = monedasGanadas; }

    public int getNivelAnterior() { return nivelAnterior; }
    public int getNivelNuevo() { return nivelNuevo; }

    public void setNiveles(int anterior, int nuevo) {
        this.nivelAnterior = anterior;
        this.nivelNuevo = nuevo;
    }

    public boolean subioNivel() { return nivelNuevo > nivelAnterior; }

    public List<Mision> getMisionesCompletadas() { return misionesCompletadas; }

    public void agregarMisiones(List<Mision> ms) {
        if (ms != null) misionesCompletadas.addAll(ms);
    }

    /** Texto corto con los cambios, del tipo "Alimentacion +35  Higiene -5". */
    public String resumenCambios() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Indicador, Float> e : cambios.entrySet()) {
            int v = Math.round(e.getValue());
            if (v == 0) continue;
            if (sb.length() > 0) sb.append("   ");
            sb.append(e.getKey().getEtiqueta()).append(v > 0 ? " +" : " ").append(v);
        }
        return sb.toString();
    }
}
