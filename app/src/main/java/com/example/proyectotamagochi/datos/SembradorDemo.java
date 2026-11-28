package com.example.proyectotamagochi.datos;

import android.content.Context;

import com.example.proyectotamagochi.modelo.Articulo;
import com.example.proyectotamagochi.modelo.Catalogo;
import com.example.proyectotamagochi.modelo.Cuenta;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Inventario;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.Necesidades;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.Progresion;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.SlotDecoracion;
import com.example.proyectotamagochi.modelo.TipoArticulo;

import java.util.List;

/**
 * Crea cuentas de demostracion para enseñar el juego sin tener que jugarlo
 * desde cero.
 *
 * <p>Son ocho cuentas, todas con la misma contrasena {@value #CONTRASENA}:
 * <ul>
 *   <li><b>nivel1</b> a <b>nivel7</b>: una por cada nivel, con exactamente lo
 *       que ese nivel tiene desbloqueado.</li>
 *   <li><b>completa</b>: nivel maximo, evolucionada, con los 24 articulos
 *       comprados, todo equipado y todas las misiones reclamadas.</li>
 * </ul>
 *
 * <p>No borra ni toca la partida del jugador: cada cuenta de demostracion es
 * independiente y se puede volver a generar cuando se quiera.
 */
public final class SembradorDemo {

    /** Contrasena unica de todas las cuentas de demostracion. */
    public static final String CONTRASENA = "demo";

    /** Cuenta que trae absolutamente todo desbloqueado. */
    public static final String USUARIO_COMPLETA = "completa";

    private SembradorDemo() { }

    /** Resultado del sembrado, para avisarle al usuario que paso. */
    public static class Resultado {
        public int creadas;
        public int actualizadas;
        public int fallidas;

        public String texto() {
            StringBuilder sb = new StringBuilder();
            sb.append(creadas).append(" cuentas creadas");
            if (actualizadas > 0) sb.append(", ").append(actualizadas).append(" actualizadas");
            if (fallidas > 0) sb.append(", ").append(fallidas).append(" fallaron");
            return sb.toString();
        }
    }

    /** Crea (o rehace) las ocho cuentas de demostracion. */
    public static Resultado sembrar(Context contexto) {
        Repositorio repo = Repositorio.instancia(contexto);
        Resultado r = new Resultado();

        for (int nivel = 1; nivel <= Progresion.NIVEL_MAXIMO; nivel++) {
            sembrarUna(repo, r, "nivel" + nivel, "Spinelli N" + nivel, nivel, false);
        }
        sembrarUna(repo, r, USUARIO_COMPLETA, "La Cruel", Progresion.NIVEL_MAXIMO, true);

        return r;
    }

    private static void sembrarUna(Repositorio repo, Resultado r,
                                   String usuario, String nombreMascota,
                                   int nivel, boolean todo) {
        Cuenta cuenta = repo.crearCuenta(usuario, CONTRASENA);
        if (cuenta == null) {
            // Ya existia: se rehace su partida para dejarla al dia.
            cuenta = repo.autenticar(usuario, CONTRASENA);
            if (cuenta == null) {
                r.fallidas++;   // existe con otra contrasena: no se toca
                return;
            }
            r.actualizadas++;
        } else {
            r.creadas++;
        }

        Partida p = repo.crearPartida(cuenta.getId(), Personaje.SPINELLI, nombreMascota, 1.0f);
        configurar(p, nivel, todo);
        repo.guardarPartida(p);
    }

    // ==================================================================

    private static void configurar(Partida p, int nivel, boolean todo) {
        long ahora = System.currentTimeMillis();

        // ---------- Nivel y economia ----------
        p.setXp(todo ? Progresion.xpInicioNivel(Progresion.NIVEL_MAXIMO) + 400
                     : Progresion.xpInicioNivel(nivel));
        p.setNivel(Progresion.nivelPara(p.getXp()));
        p.setMonedas(todo ? 9999 : 150 + nivel * 130);

        // ---------- Estadisticas sanas, para que se vea bien en la demo ----------
        Necesidades n = p.getNecesidades();
        n.setAlimentacion(todo ? 95 : 86);
        n.setFelicidad(todo ? 98 : 82);
        n.setEnergia(todo ? 100 : 90);
        n.setHigiene(todo ? 95 : 84);
        n.setSalud(todo ? 100 : 94);
        n.setFuerza(todo ? 100 : Math.min(95, nivel * 14));
        n.setFuria(0);
        p.setDurmiendo(false);

        // ---------- Historial coherente con el nivel ----------
        p.setContAlimentar(todo ? 120 : nivel * 5);
        p.setContJugar(todo ? 90 : nivel * 4);
        p.setContEntrenar(todo ? 80 : nivel * 3);
        p.setContBanar(todo ? 60 : nivel * 2);
        p.setContCurar(todo ? 30 : nivel);
        p.setContDormir(todo ? 40 : nivel * 2);
        p.setMinijuegosJugados(todo ? 95 : nivel * 4);
        p.setMinijuegosGanados(todo ? 78 : nivel * 3);

        p.setRecordMemoria(todo ? 1850 : 300 + nivel * 150);
        p.setRecordReflejos(todo ? 980 : nivel * 90);
        p.setRecordAtrapar(todo ? 420 : nivel * 35);
        p.setRecordSalto(todo ? 500 : nivel * 45);

        // Promedio historico alto: sostiene la ruta de cuidado o de fuerza
        int muestras = todo ? 900 : nivel * 60;
        p.setMuestrasBienestar(muestras);
        p.setSumaBienestar((todo ? 92.0 : 78.0) * muestras);

        // ---------- Inventario ----------
        Inventario inv = p.getInventario();
        inv.limpiar();

        for (Articulo a : Catalogo.porTipo(TipoArticulo.ALIMENTO)) {
            inv.agregar(a.getId(), todo ? 20 : 6);
        }
        for (Articulo a : Catalogo.porTipo(TipoArticulo.CUIDADO)) {
            inv.agregar(a.getId(), todo ? 20 : 4);
        }
        // Decoraciones y accesorios: solo los que ese nivel tiene desbloqueados
        for (Articulo a : Catalogo.todos()) {
            if (a.esConsumible()) continue;
            if (todo || a.getNivelRequerido() <= nivel) inv.agregar(a.getId(), 1);
        }

        equiparLoMejor(inv, todo);

        // ---------- Misiones ----------
        String hoy = Fechas.diaDeHoy();
        p.setUltimoDia(hoy);
        p.getMisiones().reiniciarTodo(hoy);

        List<Mision> misiones = p.getMisiones().todas();
        // En la cuenta completa se reclaman todas; en las demas, tantas como el nivel.
        int aReclamar = todo ? misiones.size() : Math.min(misiones.size(), nivel);
        for (int i = 0; i < misiones.size(); i++) {
            Mision m = misiones.get(i);
            if (i < aReclamar) {
                m.setProgreso(m.getMeta());
                m.setReclamada(true);
            } else if (!todo && i == aReclamar) {
                // Una a medias, para que se vea la barra de avance
                m.setProgreso(Math.max(1, m.getMeta() / 2));
            }
        }

        // ---------- Evolucion ----------
        if (todo) {
            p.setEtapa(2);
            p.setRuta(RutaEvolucion.FUERZA);
        }

        // ---------- Tiempo ----------
        p.setCreada(ahora);
        p.setUltimaActualizacion(ahora);
        p.setUltimoJugar(0);
        p.setUltimoEntrenar(0);
    }

    /** Equipa la mejor decoracion y el mejor accesorio de cada lugar. */
    private static void equiparLoMejor(Inventario inv, boolean todo) {
        for (SlotDecoracion slot : SlotDecoracion.values()) {
            Articulo mejor = null;
            for (Articulo a : Catalogo.porSlot(slot)) {
                if (!inv.tiene(a.getId())) continue;
                if (mejor == null || a.getConfort() > mejor.getConfort()) mejor = a;
            }
            if (mejor != null) inv.equipar(mejor.getId());
        }

        if (!todo) return;   // en las de nivel se dejan sin accesorio, para notar la diferencia

        for (SlotAccesorio slot : SlotAccesorio.values()) {
            Articulo mejor = null;
            for (Articulo a : Catalogo.porSlotAccesorio(slot)) {
                if (!inv.tiene(a.getId())) continue;
                if (mejor == null || a.getConfort() > mejor.getConfort()) mejor = a;
            }
            if (mejor != null) inv.equiparAccesorio(mejor.getId());
        }
    }

    /** Lista de usuarios creados, para enseñarsela al jugador. */
    public static String listaUsuarios() {
        StringBuilder sb = new StringBuilder();
        for (int nivel = 1; nivel <= Progresion.NIVEL_MAXIMO; nivel++) {
            sb.append("  nivel").append(nivel)
              .append("  ·  nivel ").append(nivel).append(" con lo de ese nivel\n");
        }
        sb.append("  ").append(USUARIO_COMPLETA)
          .append("  ·  nivel máximo, evolucionada y con TODO\n\n");
        sb.append("Contraseña de todas: ").append(CONTRASENA);
        return sb.toString();
    }
}
