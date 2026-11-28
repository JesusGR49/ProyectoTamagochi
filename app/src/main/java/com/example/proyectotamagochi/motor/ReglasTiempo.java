package com.example.proyectotamagochi.motor;

import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Necesidades;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.RutaEvolucion;

import java.util.EnumMap;
import java.util.Map;

/**
 * Reglas de deterioro por tiempo real.
 *
 * <p><b>Tasas base por hora</b> (con dificultad 1.0, despierta):
 * <pre>
 *   Alimentacion   -8.0 / h
 *   Higiene        -6.0 / h
 *   Felicidad      -5.0 / h
 *   Energia        -3.0 / h   (dormida: +18.0 / h)
 *   Salud          -5.0 / h   solo si Alimentacion&lt;20, Higiene&lt;20 o Felicidad&lt;15
 *                  +3.0 / h   si los cinco indicadores pasan de 60
 *   Furia          +4.0 / h   si Felicidad&lt;30
 *                  -3.0 / h   si Felicidad&gt;70
 *                  -1.0 / h   en los demas casos
 * </pre>
 *
 * <p><b>Modificadores</b>
 * <ul>
 *   <li>Mientras duerme, Alimentacion, Higiene y Felicidad se deterioran a la mitad.</li>
 *   <li>Cada punto de Confort de las decoraciones equipadas frena 0.5/h la caida de Felicidad.</li>
 *   <li>La dificultad elegida multiplica todo el deterioro (0.75 facil, 1.0 normal, 1.35 ruda).</li>
 *   <li>El rasgo del personaje ajusta Felicidad y Salud.</li>
 *   <li>La evolucion de cuidado reduce el deterioro un 25%.</li>
 * </ul>
 *
 * <p><b>Tope sin jugar</b>: aunque pasen semanas, solo se aplican
 * {@value #MAX_HORAS_OFFLINE} horas de deterioro, para que cerrar la app un fin de
 * semana no arruine la partida. Esta documentado y es comprobable.
 *
 * <p>La misma funcion se usa al abrir la app y en el latido mientras esta abierta,
 * asi que las dos rutas dan exactamente el mismo resultado.
 */
public final class ReglasTiempo {

    public static final float MAX_HORAS_OFFLINE = 72f;

    // Tasas base por hora
    private static final float T_ALIMENTACION = -8.0f;
    private static final float T_HIGIENE      = -6.0f;
    private static final float T_FELICIDAD    = -5.0f;
    private static final float T_ENERGIA_DESPIERTA = -3.0f;
    private static final float T_ENERGIA_DORMIDA   = 18.0f;
    private static final float T_SALUD_MALA   = -5.0f;
    private static final float T_SALUD_BUENA  =  3.0f;
    private static final float T_FURIA_SUBE   =  4.0f;
    private static final float T_FURIA_BAJA   = -3.0f;
    private static final float T_FURIA_CALMA  = -1.0f;

    private ReglasTiempo() { }

    /** Lo que paso durante el tiempo transcurrido. */
    public static class Resumen {
        public float horas;
        public boolean topeAplicado;
        public boolean desperto;
        public final Map<Indicador, Float> cambios = new EnumMap<>(Indicador.class);

        public boolean huboCambio() {
            return horas > 0.0001f;
        }

        public String resumenTexto() {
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

    /**
     * Aplica el deterioro correspondiente al tiempo que paso desde la ultima
     * actualizacion y adelanta la marca de tiempo.
     */
    public static Resumen aplicar(Partida p, long ahora) {
        Resumen r = new Resumen();
        if (p == null) return r;

        long ultimo = p.getUltimaActualizacion();
        if (ultimo <= 0) ultimo = ahora;

        long delta = ahora - ultimo;
        if (delta <= 0) {
            // El reloj del telefono se movio hacia atras: no regalamos nada.
            p.setUltimaActualizacion(ahora);
            return r;
        }

        long tope = (long) (MAX_HORAS_OFFLINE * 3600000L);
        if (delta > tope) {
            delta = tope;
            r.topeAplicado = true;
        }

        float horas = delta / 3600000f;
        r.horas = horas;

        Necesidades n = p.getNecesidades();
        boolean dormida = p.isDurmiendo();

        float global = p.getDificultad();
        if (p.getEtapa() >= 2 && p.getRuta() == RutaEvolucion.CUIDADO) global *= 0.75f;

        float factorSueno = dormida ? 0.5f : 1.0f;

        // ---- Alimentacion ----
        float dAlim = T_ALIMENTACION * horas * global * factorSueno;
        aplicarCambio(r, n, Indicador.ALIMENTACION, dAlim);

        // ---- Higiene ----
        float dHig = T_HIGIENE * horas * global * factorSueno;
        aplicarCambio(r, n, Indicador.HIGIENE, dHig);

        // ---- Felicidad ----
        float tasaFelicidad = T_FELICIDAD * p.getPersonaje().getFactorDesgasteFelicidad();
        tasaFelicidad += p.getInventario().confortTotal() * 0.5f;   // el confort frena la caida
        if (tasaFelicidad > 0f) tasaFelicidad = 0f;                 // nunca sube sola
        float dFel = tasaFelicidad * horas * global * factorSueno;
        aplicarCambio(r, n, Indicador.FELICIDAD, dFel);

        // ---- Energia ----
        float dEne = (dormida ? T_ENERGIA_DORMIDA : T_ENERGIA_DESPIERTA * global) * horas;
        aplicarCambio(r, n, Indicador.ENERGIA, dEne);

        // ---- Salud (depende del estado ya actualizado) ----
        float tasaSalud = 0f;
        if (n.getAlimentacion() < 20f || n.getHigiene() < 20f || n.getFelicidad() < 15f) {
            tasaSalud = T_SALUD_MALA * p.getPersonaje().getFactorDesgasteSalud();
        } else if (todosArriba(n, 60f)) {
            tasaSalud = T_SALUD_BUENA;
        }
        if (tasaSalud != 0f) {
            float dSal = tasaSalud * horas * (tasaSalud < 0 ? global : 1f);
            aplicarCambio(r, n, Indicador.SALUD, dSal);
        }

        // ---- Furia (mecanica propia) ----
        float tasaFuria;
        if (n.getFelicidad() < 30f)      tasaFuria = T_FURIA_SUBE;
        else if (n.getFelicidad() > 70f) tasaFuria = T_FURIA_BAJA;
        else                             tasaFuria = T_FURIA_CALMA;
        aplicarCambio(r, n, Indicador.FURIA, tasaFuria * horas);

        // ---- Fin del descanso ----
        if (dormida && n.getEnergia() >= 100f) {
            p.setDurmiendo(false);
            r.desperto = true;
        }

        p.setUltimaActualizacion(ahora);
        return r;
    }

    private static void aplicarCambio(Resumen r, Necesidades n, Indicador ind, float delta) {
        if (delta == 0f) return;
        float antes = n.valor(ind);
        n.sumar(ind, delta);
        float real = n.valor(ind) - antes;
        if (real != 0f) {
            Float previo = r.cambios.get(ind);
            r.cambios.put(ind, (previo == null ? 0f : previo) + real);
        }
    }

    private static boolean todosArriba(Necesidades n, float limite) {
        for (Indicador ind : Indicador.BIENESTAR) {
            if (n.valor(ind) <= limite) return false;
        }
        return true;
    }

    /**
     * Cuanto falta, en milisegundos, para que termine de dormir
     * (cuando la Energia llegue a 100). -1 si no esta dormida.
     */
    public static long milisParaDespertar(Partida p) {
        if (p == null || !p.isDurmiendo()) return -1L;
        float falta = 100f - p.getNecesidades().getEnergia();
        if (falta <= 0f) return 0L;
        float horas = falta / T_ENERGIA_DORMIDA;
        return (long) (horas * 3600000L);
    }
}
