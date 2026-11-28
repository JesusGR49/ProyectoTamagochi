package com.example.proyectotamagochi.datos;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Base de datos local del juego. Cinco tablas:
 * cuenta, partida, inventario, equipado y mision.
 */
public class DbHelper extends SQLiteOpenHelper {

    public static final String NOMBRE_BD = "retropet90.db";
    public static final int VERSION = 3;

    // ---- Tablas y columnas ----
    public static final String T_CUENTA = "cuenta";
    public static final String C_CUENTA_ID = "id";
    public static final String C_CUENTA_USUARIO = "usuario";
    public static final String C_CUENTA_SAL = "sal";
    public static final String C_CUENTA_HASH = "hash";
    public static final String C_CUENTA_CREADA = "creada";

    public static final String T_PARTIDA = "partida";
    public static final String T_INVENTARIO = "inventario";
    public static final String T_EQUIPADO = "equipado";
    public static final String T_ACCESORIO = "accesorio_puesto";
    public static final String T_MISION = "mision";

    private static final String CREAR_CUENTA =
            "CREATE TABLE " + T_CUENTA + " ("
            + C_CUENTA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + C_CUENTA_USUARIO + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
            + C_CUENTA_SAL + " TEXT NOT NULL, "
            + C_CUENTA_HASH + " TEXT NOT NULL, "
            + C_CUENTA_CREADA + " INTEGER NOT NULL)";

    private static final String CREAR_PARTIDA =
            "CREATE TABLE " + T_PARTIDA + " ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "cuenta_id INTEGER NOT NULL UNIQUE, "
            + "nombre_mascota TEXT NOT NULL, "
            + "personaje TEXT NOT NULL, "
            + "etapa INTEGER NOT NULL DEFAULT 1, "
            + "ruta TEXT NOT NULL DEFAULT 'NINGUNA', "
            + "dificultad REAL NOT NULL DEFAULT 1.0, "
            + "alimentacion REAL NOT NULL, "
            + "felicidad REAL NOT NULL, "
            + "energia REAL NOT NULL, "
            + "higiene REAL NOT NULL, "
            + "salud REAL NOT NULL, "
            + "fuerza REAL NOT NULL DEFAULT 0, "
            + "furia REAL NOT NULL DEFAULT 0, "
            + "durmiendo INTEGER NOT NULL DEFAULT 0, "
            + "monedas INTEGER NOT NULL DEFAULT 0, "
            + "xp INTEGER NOT NULL DEFAULT 0, "
            + "nivel INTEGER NOT NULL DEFAULT 1, "
            + "ultima_actualizacion INTEGER NOT NULL, "
            + "creada INTEGER NOT NULL, "
            + "ultimo_dia TEXT, "
            + "ultimo_jugar INTEGER NOT NULL DEFAULT 0, "
            + "ultimo_entrenar INTEGER NOT NULL DEFAULT 0, "
            + "inicio_sueno INTEGER NOT NULL DEFAULT 0, "
            + "cont_alimentar INTEGER NOT NULL DEFAULT 0, "
            + "cont_jugar INTEGER NOT NULL DEFAULT 0, "
            + "cont_entrenar INTEGER NOT NULL DEFAULT 0, "
            + "cont_banar INTEGER NOT NULL DEFAULT 0, "
            + "cont_curar INTEGER NOT NULL DEFAULT 0, "
            + "cont_dormir INTEGER NOT NULL DEFAULT 0, "
            + "minijuegos_jugados INTEGER NOT NULL DEFAULT 0, "
            + "minijuegos_ganados INTEGER NOT NULL DEFAULT 0, "
            + "suma_bienestar REAL NOT NULL DEFAULT 0, "
            + "muestras_bienestar INTEGER NOT NULL DEFAULT 0, "
            + "record_memoria INTEGER NOT NULL DEFAULT 0, "
            + "record_reflejos INTEGER NOT NULL DEFAULT 0, "
            + "record_atrapar INTEGER NOT NULL DEFAULT 0, "
            + "record_salto INTEGER NOT NULL DEFAULT 0, "
            + "FOREIGN KEY(cuenta_id) REFERENCES " + T_CUENTA + "(id) ON DELETE CASCADE)";

    private static final String CREAR_INVENTARIO =
            "CREATE TABLE " + T_INVENTARIO + " ("
            + "partida_id INTEGER NOT NULL, "
            + "articulo_id TEXT NOT NULL, "
            + "cantidad INTEGER NOT NULL DEFAULT 0, "
            + "PRIMARY KEY (partida_id, articulo_id), "
            + "FOREIGN KEY(partida_id) REFERENCES " + T_PARTIDA + "(id) ON DELETE CASCADE)";

    private static final String CREAR_EQUIPADO =
            "CREATE TABLE " + T_EQUIPADO + " ("
            + "partida_id INTEGER NOT NULL, "
            + "slot TEXT NOT NULL, "
            + "articulo_id TEXT NOT NULL, "
            + "PRIMARY KEY (partida_id, slot), "
            + "FOREIGN KEY(partida_id) REFERENCES " + T_PARTIDA + "(id) ON DELETE CASCADE)";

    private static final String CREAR_ACCESORIO =
            "CREATE TABLE " + T_ACCESORIO + " ("
            + "partida_id INTEGER NOT NULL, "
            + "slot TEXT NOT NULL, "
            + "articulo_id TEXT NOT NULL, "
            + "PRIMARY KEY (partida_id, slot), "
            + "FOREIGN KEY(partida_id) REFERENCES " + T_PARTIDA + "(id) ON DELETE CASCADE)";

    private static final String CREAR_MISION =
            "CREATE TABLE " + T_MISION + " ("
            + "partida_id INTEGER NOT NULL, "
            + "mision_id TEXT NOT NULL, "
            + "progreso INTEGER NOT NULL DEFAULT 0, "
            + "reclamada INTEGER NOT NULL DEFAULT 0, "
            + "dia TEXT, "
            + "PRIMARY KEY (partida_id, mision_id), "
            + "FOREIGN KEY(partida_id) REFERENCES " + T_PARTIDA + "(id) ON DELETE CASCADE)";

    public DbHelper(Context contexto) {
        super(contexto.getApplicationContext(), NOMBRE_BD, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREAR_CUENTA);
        db.execSQL(CREAR_PARTIDA);
        db.execSQL(CREAR_INVENTARIO);
        db.execSQL(CREAR_EQUIPADO);
        db.execSQL(CREAR_ACCESORIO);
        db.execSQL(CREAR_MISION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int viejo, int nuevo) {
        // Las migraciones agregan columnas sin borrar nada, para que el jugador
        // no pierda su partida al actualizar la app.
        if (viejo < 2) {
            db.execSQL("ALTER TABLE " + T_PARTIDA
                    + " ADD COLUMN record_atrapar INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + T_PARTIDA
                    + " ADD COLUMN record_salto INTEGER NOT NULL DEFAULT 0");
        }
        if (viejo < 3) {
            db.execSQL(CREAR_ACCESORIO);
        }
    }
}
