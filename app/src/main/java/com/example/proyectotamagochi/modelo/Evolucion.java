package com.example.proyectotamagochi.modelo;

/**
 * Regla de evolucion por decisiones.
 *
 * <p><b>Requisitos para evolucionar</b> (los dos a la vez):
 * <ul>
 *   <li>Nivel {@value #NIVEL_MINIMO} o mas.</li>
 *   <li>Al menos {@value #MISIONES_MINIMAS} misiones reclamadas.</li>
 * </ul>
 *
 * <p><b>Como se decide la ruta</b> (nadie la elige a mano):
 * <pre>
 *   puntajeFuerza  = entrenamientos * 2 + minijuegosGanados * 3 + Fuerza actual
 *   puntajeCuidado = misionesReclamadas * 8 + promedioHistoricoBienestar
 *                    + decoracionesEquipadas * 10
 *
 *   si promedioHistoricoBienestar  &lt; 45  ->  REBELDE
 *   si no, si puntajeFuerza &gt; puntajeCuidado  ->  FUERZA
 *   si no  ->  CUIDADO
 * </pre>
 *
 * <p>El promedio historico se va muestreando cada vez que se guarda la partida,
 * asi que refleja como se cuido a la mascota durante todo el juego y no solo el
 * estado del ultimo minuto.
 */
public final class Evolucion {

    public static final int NIVEL_MINIMO = 5;
    public static final int MISIONES_MINIMAS = 3;
    /** Debajo de este promedio historico la mascota crece sola: ruta REBELDE. */
    public static final float UMBRAL_DESCUIDO = 45f;

    private Evolucion() { }

    public static boolean cumpleRequisitos(Partida p) {
        return p.getNivel() >= NIVEL_MINIMO
                && p.getMisiones().totalReclamadas() >= MISIONES_MINIMAS;
    }

    public static boolean puedeEvolucionar(Partida p) {
        return !p.yaEvoluciono() && cumpleRequisitos(p);
    }

    public static int puntajeFuerza(Partida p) {
        return p.getContEntrenar() * 2
                + p.getMinijuegosGanados() * 3
                + Math.round(p.getNecesidades().getFuerza());
    }

    public static int puntajeCuidado(Partida p) {
        return p.getMisiones().totalReclamadas() * 8
                + Math.round(p.promedioHistoricoBienestar())
                + p.getInventario().slotsOcupados() * 10;
    }

    /** Aplica la regla y devuelve la ruta que corresponde. */
    public static RutaEvolucion calcularRuta(Partida p) {
        if (p.promedioHistoricoBienestar() < UMBRAL_DESCUIDO) {
            return RutaEvolucion.REBELDE;
        }
        return puntajeFuerza(p) > puntajeCuidado(p)
                ? RutaEvolucion.FUERZA
                : RutaEvolucion.CUIDADO;
    }

    /** Cuanto falta para poder evolucionar, en texto. */
    public static String requisitosPendientes(Partida p) {
        if (p.yaEvoluciono()) return "Ya evoluciono.";
        StringBuilder sb = new StringBuilder();
        if (p.getNivel() < NIVEL_MINIMO) {
            sb.append("Falta llegar al nivel ").append(NIVEL_MINIMO)
              .append(" (vas en ").append(p.getNivel()).append(").");
        }
        int reclamadas = p.getMisiones().totalReclamadas();
        if (reclamadas < MISIONES_MINIMAS) {
            if (sb.length() > 0) sb.append('\n');
            sb.append("Faltan ").append(MISIONES_MINIMAS - reclamadas)
              .append(" misiones reclamadas (vas en ").append(reclamadas).append(").");
        }
        if (sb.length() == 0) sb.append("Ya puedes evolucionar.");
        return sb.toString();
    }

    /** Explicacion con los numeros reales de la partida, para la pantalla de progreso. */
    public static String explicacionRegla(Partida p) {
        int pf = puntajeFuerza(p);
        int pc = puntajeCuidado(p);
        float prom = p.promedioHistoricoBienestar();
        StringBuilder sb = new StringBuilder();
        sb.append("Promedio historico de bienestar: ").append(Math.round(prom)).append(" / 100\n");
        sb.append("Puntaje de entrenamiento: ").append(pf)
          .append("  (entrenos ").append(p.getContEntrenar())
          .append(" x2 + victorias ").append(p.getMinijuegosGanados())
          .append(" x3 + fuerza ").append(Math.round(p.getNecesidades().getFuerza())).append(")\n");
        sb.append("Puntaje de cuidado: ").append(pc)
          .append("  (misiones ").append(p.getMisiones().totalReclamadas())
          .append(" x8 + promedio ").append(Math.round(prom))
          .append(" + decoraciones ").append(p.getInventario().slotsOcupados()).append(" x10)\n\n");
        if (prom < UMBRAL_DESCUIDO) {
            sb.append("Con el promedio debajo de ").append((int) UMBRAL_DESCUIDO)
              .append(" la ruta seria: ").append(p.getPersonaje().nombreRuta(RutaEvolucion.REBELDE));
        } else {
            RutaEvolucion r = pf > pc ? RutaEvolucion.FUERZA : RutaEvolucion.CUIDADO;
            sb.append("Con estos numeros la ruta seria: ").append(p.getPersonaje().nombreRuta(r));
        }
        return sb.toString();
    }

    /**
     * Ejecuta la evolucion. Devuelve la ruta alcanzada, o null si no cumplia.
     * El llamador debe guardar la partida.
     */
    public static RutaEvolucion evolucionar(Partida p) {
        if (!puedeEvolucionar(p)) return null;
        RutaEvolucion ruta = calcularRuta(p);
        p.setRuta(ruta);
        p.setEtapa(2);
        return ruta;
    }
}
