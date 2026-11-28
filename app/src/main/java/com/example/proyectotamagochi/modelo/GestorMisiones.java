package com.example.proyectotamagochi.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Administra las ocho misiones del juego: 3 diarias que se renuevan al cambiar
 * el dia y 5 logros que nunca se reinician.
 */
public class GestorMisiones {

    // Ids estables: se usan como llave en la base de datos.
    public static final String D_ALIMENTAR  = "d_alimentar";
    public static final String D_MINIJUEGOS = "d_minijuegos";
    public static final String D_ENTRENAR   = "d_entrenar";
    public static final String L_NIVEL      = "l_nivel";
    public static final String L_GANAR      = "l_ganar";
    public static final String L_BIENESTAR  = "l_bienestar";
    public static final String L_ENTRENAR   = "l_entrenar";
    public static final String L_DECORAR    = "l_decorar";

    private final Map<String, Mision> misiones = new LinkedHashMap<>();

    public GestorMisiones() {
        crearPorDefecto();
    }

    private void crearPorDefecto() {
        agregar(new Mision(D_ALIMENTAR, Mision.Tipo.DIARIA, Mision.Modo.ACUMULA,
                "Hora de comer",
                "Alimenta a tu mascota 3 veces hoy.",
                EventoJuego.ALIMENTAR, 3, 30, 20));

        agregar(new Mision(D_MINIJUEGOS, Mision.Tipo.DIARIA, Mision.Modo.ACUMULA,
                "Al recreo",
                "Juega 2 minijuegos hoy.",
                EventoJuego.MINIJUEGO_JUGADO, 2, 40, 30));

        agregar(new Mision(D_ENTRENAR, Mision.Tipo.DIARIA, Mision.Modo.ACUMULA,
                "Rutina del dia",
                "Entrena 2 veces hoy.",
                EventoJuego.ENTRENAR, 2, 35, 25));

        agregar(new Mision(L_NIVEL, Mision.Tipo.LOGRO, Mision.Modo.MAXIMO,
                "Veterana del patio",
                "Alcanza el nivel 4.",
                EventoJuego.NIVEL_ALCANZADO, 4, 100, 50));

        agregar(new Mision(L_GANAR, Mision.Tipo.LOGRO, Mision.Modo.ACUMULA,
                "Invicta",
                "Gana 5 minijuegos en total.",
                EventoJuego.MINIJUEGO_GANADO, 5, 120, 60));

        agregar(new Mision(L_BIENESTAR, Mision.Tipo.LOGRO, Mision.Modo.MAXIMO,
                "Cuidado perfecto",
                "Ten los cinco indicadores arriba de 70 al mismo tiempo.",
                EventoJuego.BIENESTAR_ALTO, 1, 150, 80));

        agregar(new Mision(L_ENTRENAR, Mision.Tipo.LOGRO, Mision.Modo.ACUMULA,
                "Fuerza de campeona",
                "Entrena 15 veces en total.",
                EventoJuego.ENTRENAR, 15, 150, 100));

        agregar(new Mision(L_DECORAR, Mision.Tipo.LOGRO, Mision.Modo.ACUMULA,
                "Decoradora oficial",
                "Compra 5 decoraciones distintas.",
                EventoJuego.COMPRA_DECORACION, 5, 100, 50));
    }

    private void agregar(Mision m) {
        misiones.put(m.getId(), m);
    }

    public Mision porId(String id) {
        return misiones.get(id);
    }

    public List<Mision> todas() {
        return new ArrayList<>(misiones.values());
    }

    public List<Mision> porTipo(Mision.Tipo tipo) {
        List<Mision> out = new ArrayList<>();
        for (Mision m : misiones.values()) {
            if (m.getTipo() == tipo) out.add(m);
        }
        return out;
    }

    /**
     * Reparte un evento entre las misiones que lo escuchan.
     *
     * @return lista de misiones que acaban de quedar completadas con este evento
     *         (para avisar al jugador una sola vez).
     */
    public List<Mision> registrarEvento(EventoJuego evento, int valor) {
        List<Mision> reciencompletadas = new ArrayList<>();
        for (Mision m : misiones.values()) {
            if (m.getEvento() != evento) continue;
            boolean estabaCompleta = m.estaCompletada();
            if (m.avanzar(valor) && !estabaCompleta && m.estaCompletada()) {
                reciencompletadas.add(m);
            }
        }
        return reciencompletadas;
    }

    /**
     * Renueva las misiones diarias si cambio el dia.
     *
     * @return true si hubo renovacion (hay que volver a guardar).
     */
    public boolean renovarDiarias(String diaHoy) {
        boolean cambio = false;
        for (Mision m : misiones.values()) {
            if (m.getTipo() != Mision.Tipo.DIARIA) continue;
            if (!diaHoy.equals(m.getDia())) {
                m.reiniciar(diaHoy);
                cambio = true;
            }
        }
        return cambio;
    }

    /** Cuantas misiones se han reclamado (se usa en la regla de evolucion). */
    public int totalReclamadas() {
        int t = 0;
        for (Mision m : misiones.values()) {
            if (m.isReclamada()) t++;
        }
        return t;
    }

    public int totalConRecompensaLista() {
        int t = 0;
        for (Mision m : misiones.values()) {
            if (m.sePuedeReclamar()) t++;
        }
        return t;
    }

    public void reiniciarTodo(String diaHoy) {
        misiones.clear();
        crearPorDefecto();
        for (Mision m : misiones.values()) {
            if (m.getTipo() == Mision.Tipo.DIARIA) m.setDia(diaHoy);
        }
    }
}
