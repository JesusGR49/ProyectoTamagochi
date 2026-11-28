package com.example.proyectotamagochi.datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.proyectotamagochi.modelo.Cuenta;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Inventario;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.Necesidades;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.SlotDecoracion;

import java.util.Map;

/**
 * Guarda y recupera todo el estado persistente. Es el unico punto del programa
 * que habla con SQLite.
 */
public class Repositorio {

    private static Repositorio instancia;

    private final DbHelper helper;

    private Repositorio(Context contexto) {
        helper = new DbHelper(contexto);
    }

    public static synchronized Repositorio instancia(Context contexto) {
        if (instancia == null) {
            instancia = new Repositorio(contexto);
        }
        return instancia;
    }

    // ==================================================================
    //  Cuentas
    // ==================================================================

    public boolean existeUsuario(String usuario) {
        if (usuario == null) return false;
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DbHelper.T_CUENTA, new String[]{DbHelper.C_CUENTA_ID},
                DbHelper.C_CUENTA_USUARIO + " = ?", new String[]{usuario.trim()},
                null, null, null)) {
            return c.moveToFirst();
        }
    }

    /** Crea la cuenta. Devuelve null si el usuario ya existe. */
    public Cuenta crearCuenta(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) return null;
        String u = usuario.trim();
        if (u.isEmpty() || existeUsuario(u)) return null;

        String sal = Seguridad.nuevaSal();
        String hash = Seguridad.hash(contrasena, sal);
        long ahora = System.currentTimeMillis();

        ContentValues cv = new ContentValues();
        cv.put(DbHelper.C_CUENTA_USUARIO, u);
        cv.put(DbHelper.C_CUENTA_SAL, sal);
        cv.put(DbHelper.C_CUENTA_HASH, hash);
        cv.put(DbHelper.C_CUENTA_CREADA, ahora);

        long id = helper.getWritableDatabase().insert(DbHelper.T_CUENTA, null, cv);
        if (id <= 0) return null;
        return new Cuenta(id, u, sal, hash, ahora);
    }

    /** Devuelve la cuenta si el usuario y la contrasena coinciden, o null. */
    public Cuenta autenticar(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) return null;
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DbHelper.T_CUENTA, null,
                DbHelper.C_CUENTA_USUARIO + " = ?", new String[]{usuario.trim()},
                null, null, null)) {
            if (!c.moveToFirst()) return null;
            String sal = c.getString(c.getColumnIndexOrThrow(DbHelper.C_CUENTA_SAL));
            String hash = c.getString(c.getColumnIndexOrThrow(DbHelper.C_CUENTA_HASH));
            if (!Seguridad.verificar(contrasena, sal, hash)) return null;
            return new Cuenta(
                    c.getLong(c.getColumnIndexOrThrow(DbHelper.C_CUENTA_ID)),
                    c.getString(c.getColumnIndexOrThrow(DbHelper.C_CUENTA_USUARIO)),
                    sal, hash,
                    c.getLong(c.getColumnIndexOrThrow(DbHelper.C_CUENTA_CREADA)));
        }
    }

    public int contarCuentas() {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.T_CUENTA, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ==================================================================
    //  Partidas
    // ==================================================================

    public boolean tienePartida(long cuentaId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DbHelper.T_PARTIDA, new String[]{"id"},
                "cuenta_id = ?", new String[]{String.valueOf(cuentaId)},
                null, null, null)) {
            return c.moveToFirst();
        }
    }

    /** Crea una partida nueva con las estadisticas iniciales del personaje. */
    public Partida crearPartida(long cuentaId, Personaje personaje, String nombre, float dificultad) {
        borrarPartida(cuentaId);

        Partida p = new Partida();
        p.setCuentaId(cuentaId);
        p.setPersonaje(personaje);
        p.setNombreMascota(nombre);
        p.setDificultad(dificultad);

        Necesidades n = p.getNecesidades();
        n.setAlimentacion(personaje.getIniAlimentacion());
        n.setFelicidad(personaje.getIniFelicidad());
        n.setEnergia(personaje.getIniEnergia());
        n.setHigiene(personaje.getIniHigiene());
        n.setSalud(personaje.getIniSalud());
        n.setFuerza(0);
        n.setFuria(0);

        long ahora = System.currentTimeMillis();
        p.setCreada(ahora);
        p.setUltimaActualizacion(ahora);
        p.setUltimoDia(Fechas.diaDeHoy());
        p.setMonedas(Partida.MONEDAS_INICIALES);

        // Despensa de arranque para que el jugador pueda cuidarla desde el minuto uno.
        p.getInventario().agregar(com.example.proyectotamagochi.modelo.Catalogo.SANDWICH_ATUN, 2);
        p.getInventario().agregar(com.example.proyectotamagochi.modelo.Catalogo.LECHE_CAFETERIA, 2);
        p.getInventario().agregar(com.example.proyectotamagochi.modelo.Catalogo.JABON_ESCUELA, 1);

        p.getMisiones().reiniciarTodo(Fechas.diaDeHoy());

        guardarPartida(p);
        return p;
    }

    public void borrarPartida(long cuentaId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            try (Cursor c = db.query(DbHelper.T_PARTIDA, new String[]{"id"},
                    "cuenta_id = ?", new String[]{String.valueOf(cuentaId)},
                    null, null, null)) {
                while (c.moveToNext()) {
                    String pid = String.valueOf(c.getLong(0));
                    db.delete(DbHelper.T_INVENTARIO, "partida_id = ?", new String[]{pid});
                    db.delete(DbHelper.T_EQUIPADO, "partida_id = ?", new String[]{pid});
                    db.delete(DbHelper.T_ACCESORIO, "partida_id = ?", new String[]{pid});
                    db.delete(DbHelper.T_MISION, "partida_id = ?", new String[]{pid});
                }
            }
            db.delete(DbHelper.T_PARTIDA, "cuenta_id = ?", new String[]{String.valueOf(cuentaId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Carga la partida completa de una cuenta, o null si no hay. */
    public Partida cargarPartida(long cuentaId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Partida p = null;
        try (Cursor c = db.query(DbHelper.T_PARTIDA, null,
                "cuenta_id = ?", new String[]{String.valueOf(cuentaId)},
                null, null, null)) {
            if (c.moveToFirst()) {
                p = leerPartida(c);
            }
        }
        if (p == null) return null;

        String pid = String.valueOf(p.getId());

        // Inventario
        try (Cursor c = db.query(DbHelper.T_INVENTARIO,
                new String[]{"articulo_id", "cantidad"},
                "partida_id = ?", new String[]{pid}, null, null, null)) {
            while (c.moveToNext()) {
                p.getInventario().agregar(c.getString(0), c.getInt(1));
            }
        }

        // Decoracion equipada
        try (Cursor c = db.query(DbHelper.T_EQUIPADO,
                new String[]{"slot", "articulo_id"},
                "partida_id = ?", new String[]{pid}, null, null, null)) {
            while (c.moveToNext()) {
                SlotDecoracion slot = SlotDecoracion.desdeClave(c.getString(0));
                String art = c.getString(1);
                // equipar() valida que de verdad se posea el articulo.
                if (slot != null) p.getInventario().equipar(art);
            }
        }

        // Accesorios puestos
        try (Cursor c = db.query(DbHelper.T_ACCESORIO,
                new String[]{"slot", "articulo_id"},
                "partida_id = ?", new String[]{pid}, null, null, null)) {
            while (c.moveToNext()) {
                SlotAccesorio slot = SlotAccesorio.desdeClave(c.getString(0));
                // equiparAccesorio() valida que de verdad se posea el articulo.
                if (slot != null) p.getInventario().equiparAccesorio(c.getString(1));
            }
        }

        // Misiones
        try (Cursor c = db.query(DbHelper.T_MISION,
                new String[]{"mision_id", "progreso", "reclamada", "dia"},
                "partida_id = ?", new String[]{pid}, null, null, null)) {
            while (c.moveToNext()) {
                Mision m = p.getMisiones().porId(c.getString(0));
                if (m == null) continue;
                m.setProgreso(c.getInt(1));
                m.setReclamada(c.getInt(2) != 0);
                m.setDia(c.isNull(3) ? null : c.getString(3));
            }
        }

        return p;
    }

    private Partida leerPartida(Cursor c) {
        Partida p = new Partida();
        p.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        p.setCuentaId(c.getLong(c.getColumnIndexOrThrow("cuenta_id")));
        p.setNombreMascota(c.getString(c.getColumnIndexOrThrow("nombre_mascota")));
        p.setPersonaje(Personaje.desdeClave(c.getString(c.getColumnIndexOrThrow("personaje"))));
        p.setEtapa(c.getInt(c.getColumnIndexOrThrow("etapa")));
        p.setRuta(RutaEvolucion.desdeClave(c.getString(c.getColumnIndexOrThrow("ruta"))));
        p.setDificultad(c.getFloat(c.getColumnIndexOrThrow("dificultad")));

        Necesidades n = p.getNecesidades();
        n.setAlimentacion(c.getFloat(c.getColumnIndexOrThrow("alimentacion")));
        n.setFelicidad(c.getFloat(c.getColumnIndexOrThrow("felicidad")));
        n.setEnergia(c.getFloat(c.getColumnIndexOrThrow("energia")));
        n.setHigiene(c.getFloat(c.getColumnIndexOrThrow("higiene")));
        n.setSalud(c.getFloat(c.getColumnIndexOrThrow("salud")));
        n.setFuerza(c.getFloat(c.getColumnIndexOrThrow("fuerza")));
        n.setFuria(c.getFloat(c.getColumnIndexOrThrow("furia")));

        p.setDurmiendo(c.getInt(c.getColumnIndexOrThrow("durmiendo")) != 0);
        p.setMonedas(c.getInt(c.getColumnIndexOrThrow("monedas")));
        p.setXp(c.getInt(c.getColumnIndexOrThrow("xp")));
        p.setNivel(c.getInt(c.getColumnIndexOrThrow("nivel")));

        p.setUltimaActualizacion(c.getLong(c.getColumnIndexOrThrow("ultima_actualizacion")));
        p.setCreada(c.getLong(c.getColumnIndexOrThrow("creada")));
        int iDia = c.getColumnIndexOrThrow("ultimo_dia");
        p.setUltimoDia(c.isNull(iDia) ? "" : c.getString(iDia));
        p.setUltimoJugar(c.getLong(c.getColumnIndexOrThrow("ultimo_jugar")));
        p.setUltimoEntrenar(c.getLong(c.getColumnIndexOrThrow("ultimo_entrenar")));
        p.setInicioSueno(c.getLong(c.getColumnIndexOrThrow("inicio_sueno")));

        p.setContAlimentar(c.getInt(c.getColumnIndexOrThrow("cont_alimentar")));
        p.setContJugar(c.getInt(c.getColumnIndexOrThrow("cont_jugar")));
        p.setContEntrenar(c.getInt(c.getColumnIndexOrThrow("cont_entrenar")));
        p.setContBanar(c.getInt(c.getColumnIndexOrThrow("cont_banar")));
        p.setContCurar(c.getInt(c.getColumnIndexOrThrow("cont_curar")));
        p.setContDormir(c.getInt(c.getColumnIndexOrThrow("cont_dormir")));
        p.setMinijuegosJugados(c.getInt(c.getColumnIndexOrThrow("minijuegos_jugados")));
        p.setMinijuegosGanados(c.getInt(c.getColumnIndexOrThrow("minijuegos_ganados")));

        p.setSumaBienestar(c.getDouble(c.getColumnIndexOrThrow("suma_bienestar")));
        p.setMuestrasBienestar(c.getInt(c.getColumnIndexOrThrow("muestras_bienestar")));
        p.setRecordMemoria(c.getInt(c.getColumnIndexOrThrow("record_memoria")));
        p.setRecordReflejos(c.getInt(c.getColumnIndexOrThrow("record_reflejos")));
        p.setRecordAtrapar(c.getInt(c.getColumnIndexOrThrow("record_atrapar")));
        p.setRecordSalto(c.getInt(c.getColumnIndexOrThrow("record_salto")));
        return p;
    }

    /** Guarda la partida entera: fila principal, inventario, equipado y misiones. */
    public void guardarPartida(Partida p) {
        if (p == null || p.getCuentaId() <= 0) return;

        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("cuenta_id", p.getCuentaId());
            cv.put("nombre_mascota", p.getNombreMascota());
            cv.put("personaje", p.getPersonaje().getClave());
            cv.put("etapa", p.getEtapa());
            cv.put("ruta", p.getRuta().name());
            cv.put("dificultad", p.getDificultad());

            Necesidades n = p.getNecesidades();
            cv.put("alimentacion", n.getAlimentacion());
            cv.put("felicidad", n.getFelicidad());
            cv.put("energia", n.getEnergia());
            cv.put("higiene", n.getHigiene());
            cv.put("salud", n.getSalud());
            cv.put("fuerza", n.getFuerza());
            cv.put("furia", n.getFuria());

            cv.put("durmiendo", p.isDurmiendo() ? 1 : 0);
            cv.put("monedas", p.getMonedas());
            cv.put("xp", p.getXp());
            cv.put("nivel", p.getNivel());

            cv.put("ultima_actualizacion", p.getUltimaActualizacion());
            cv.put("creada", p.getCreada());
            cv.put("ultimo_dia", p.getUltimoDia());
            cv.put("ultimo_jugar", p.getUltimoJugar());
            cv.put("ultimo_entrenar", p.getUltimoEntrenar());
            cv.put("inicio_sueno", p.getInicioSueno());

            cv.put("cont_alimentar", p.getContAlimentar());
            cv.put("cont_jugar", p.getContJugar());
            cv.put("cont_entrenar", p.getContEntrenar());
            cv.put("cont_banar", p.getContBanar());
            cv.put("cont_curar", p.getContCurar());
            cv.put("cont_dormir", p.getContDormir());
            cv.put("minijuegos_jugados", p.getMinijuegosJugados());
            cv.put("minijuegos_ganados", p.getMinijuegosGanados());

            cv.put("suma_bienestar", p.getSumaBienestar());
            cv.put("muestras_bienestar", p.getMuestrasBienestar());
            cv.put("record_memoria", p.getRecordMemoria());
            cv.put("record_reflejos", p.getRecordReflejos());
            cv.put("record_atrapar", p.getRecordAtrapar());
            cv.put("record_salto", p.getRecordSalto());

            if (p.getId() > 0) {
                db.update(DbHelper.T_PARTIDA, cv, "id = ?",
                        new String[]{String.valueOf(p.getId())});
            } else {
                long id = db.insert(DbHelper.T_PARTIDA, null, cv);
                p.setId(id);
            }

            String pid = String.valueOf(p.getId());

            // Inventario: se reescribe completo, son pocas filas.
            db.delete(DbHelper.T_INVENTARIO, "partida_id = ?", new String[]{pid});
            for (Map.Entry<String, Integer> e : p.getInventario().todas().entrySet()) {
                if (e.getValue() == null || e.getValue() <= 0) continue;
                ContentValues inv = new ContentValues();
                inv.put("partida_id", p.getId());
                inv.put("articulo_id", e.getKey());
                inv.put("cantidad", e.getValue());
                db.insert(DbHelper.T_INVENTARIO, null, inv);
            }

            // Decoracion equipada
            db.delete(DbHelper.T_EQUIPADO, "partida_id = ?", new String[]{pid});
            for (Map.Entry<SlotDecoracion, String> e : p.getInventario().equipados().entrySet()) {
                if (e.getValue() == null) continue;
                ContentValues eq = new ContentValues();
                eq.put("partida_id", p.getId());
                eq.put("slot", e.getKey().name());
                eq.put("articulo_id", e.getValue());
                db.insert(DbHelper.T_EQUIPADO, null, eq);
            }

            // Accesorios puestos
            db.delete(DbHelper.T_ACCESORIO, "partida_id = ?", new String[]{pid});
            for (Map.Entry<SlotAccesorio, String> e : p.getInventario().accesoriosEquipados().entrySet()) {
                if (e.getValue() == null) continue;
                ContentValues ac = new ContentValues();
                ac.put("partida_id", p.getId());
                ac.put("slot", e.getKey().name());
                ac.put("articulo_id", e.getValue());
                db.insert(DbHelper.T_ACCESORIO, null, ac);
            }

            // Misiones
            db.delete(DbHelper.T_MISION, "partida_id = ?", new String[]{pid});
            for (Mision m : p.getMisiones().todas()) {
                ContentValues mv = new ContentValues();
                mv.put("partida_id", p.getId());
                mv.put("mision_id", m.getId());
                mv.put("progreso", m.getProgreso());
                mv.put("reclamada", m.isReclamada() ? 1 : 0);
                mv.put("dia", m.getDia());
                db.insert(DbHelper.T_MISION, null, mv);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
