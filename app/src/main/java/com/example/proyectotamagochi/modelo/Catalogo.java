package com.example.proyectotamagochi.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catalogo fijo de la tienda: 14 articulos (3 alimentos, 3 de cuidado y
 * 8 decoraciones repartidas en los tres slots de la habitacion).
 */
public final class Catalogo {

    // --- Alimentos ---
    public static final String SANDWICH_ATUN   = "sandwich_atun";
    public static final String PALETA_HIELO    = "paleta_hielo";
    public static final String LECHE_CAFETERIA = "leche_cafeteria";

    // --- Cuidado ---
    public static final String JABON_ESCUELA   = "jabon_escuela";
    public static final String BOTIQUIN        = "botiquin";
    public static final String JARABE_NARANJA  = "jarabe_naranja";

    // --- Decoraciones ---
    public static final String POSTER_LUCHA      = "poster_lucha";
    public static final String RELOJ_SALON       = "reloj_salon";
    public static final String CINTURON_CAMPEONA = "cinturon_campeona";
    public static final String ALFOMBRA_RAYOS    = "alfombra_rayos";
    public static final String RED_TETHERBALL    = "red_tetherball";
    public static final String CACTUS_MACETA     = "cactus_maceta";
    public static final String LAMPARA_LAVA      = "lampara_lava";
    public static final String TELE_CAJA         = "tele_caja";

    // --- Accesorios: cabeza ---
    public static final String GORRA_ROJA       = "gorra_roja";
    public static final String CASCO_SOLDADO    = "casco_soldado";
    public static final String DIADEMA_FLOR     = "diadema_flor";
    public static final String MASCARA_LUCHADORA = "mascara_luchadora";

    // --- Accesorios: ropa ---
    public static final String SUDADERA_EQUIPO    = "sudadera_equipo";
    public static final String CHAMARRA_MEZCLILLA = "chamarra_mezclilla";
    public static final String TRAJE_LUCHADORA    = "traje_luchadora";

    // --- Accesorios: extra ---
    public static final String LENTES_SOL     = "lentes_sol";
    public static final String AUDIFONOS      = "audifonos";
    public static final String BUFANDA_RAYADA = "bufanda_rayada";

    private static final Map<String, Articulo> POR_ID = new LinkedHashMap<>();
    private static final List<Articulo> TODOS = new ArrayList<>();

    static {
        // ---------------- Alimentos ----------------
        registrar(Articulo.consumible(SANDWICH_ATUN, "Sandwich de atun",
                "Su comida favorita. Es lo unico que acepta cuando anda de malas.",
                TipoArticulo.ALIMENTO, 25, 1,
                /*alim*/ 35, /*feli*/ 15, /*ener*/ 5, /*higi*/ -5, /*salud*/ 0, /*furia*/ -25));

        registrar(Articulo.consumible(PALETA_HIELO, "Paleta de hielo",
                "Dulce y fria. Sube el animo pero deja las manos pegajosas.",
                TipoArticulo.ALIMENTO, 15, 1,
                20, 10, 0, -8, 0, -5));

        registrar(Articulo.consumible(LECHE_CAFETERIA, "Leche de la cafeteria",
                "La de carton de la escuela. Alimenta poco pero hace bien.",
                TipoArticulo.ALIMENTO, 10, 1,
                15, 0, 5, 0, 6, 0));

        // ---------------- Cuidado ----------------
        registrar(Articulo.consumible(JABON_ESCUELA, "Jabon de la escuela",
                "Huele raro, pero deja la higiene al tope.",
                TipoArticulo.CUIDADO, 20, 1,
                0, -6, 0, 50, 6, 10));

        registrar(Articulo.consumible(BOTIQUIN, "Botiquin de la enfermera",
                "Cura casi cualquier descuido y reanima un poco.",
                TipoArticulo.CUIDADO, 40, 1,
                0, 0, 12, 0, 45, 0));

        registrar(Articulo.consumible(JARABE_NARANJA, "Jarabe de naranja",
                "Sabe horrible. Cura, pero la deja de mal humor.",
                TipoArticulo.CUIDADO, 30, 1,
                0, -10, 0, 0, 30, 12));

        // ---------------- Decoraciones: PARED ----------------
        registrar(Articulo.decoracion(POSTER_LUCHA, "Poster de lucha libre",
                "Su luchador favorito en la pared. Le sube el animo nomas verlo.",
                60, 1, SlotDecoracion.PARED, 2));

        registrar(Articulo.decoracion(RELOJ_SALON, "Reloj del salon",
                "Igual al del salon de clases. Marca la hora del recreo.",
                65, 1, SlotDecoracion.PARED, 1));

        registrar(Articulo.decoracion(CINTURON_CAMPEONA, "Cinturon de campeona",
                "El premio mayor. Se desbloquea al llegar al nivel 5.",
                200, 5, SlotDecoracion.PARED, 4));

        // ---------------- Decoraciones: SUELO ----------------
        registrar(Articulo.decoracion(ALFOMBRA_RAYOS, "Alfombra de rayos",
                "Morada con rayos amarillos, bien noventera.",
                70, 1, SlotDecoracion.SUELO, 2));

        registrar(Articulo.decoracion(RED_TETHERBALL, "Red de tetherball",
                "Para practicar el juego estrella del patio.",
                80, 2, SlotDecoracion.SUELO, 3));

        registrar(Articulo.decoracion(CACTUS_MACETA, "Cactus en maceta",
                "Decoracion barata y resistente, igual que ella.",
                50, 1, SlotDecoracion.SUELO, 1));

        // ---------------- Decoraciones: MESA ----------------
        registrar(Articulo.decoracion(LAMPARA_LAVA, "Lampara de lava",
                "Burbujas rosas que hipnotizan. Clasico de los noventa.",
                90, 1, SlotDecoracion.MESA, 2));

        registrar(Articulo.decoracion(TELE_CAJA, "Tele de caja con consola",
                "Television de tubo con su consola de 16 bits. Nivel 3.",
                150, 3, SlotDecoracion.MESA, 4));

        // ---------------- Accesorios: cabeza ----------------
        registrar(Articulo.accesorio(GORRA_ROJA, "Gorra roja volteada",
                "La gorra del lider de la pandilla, puesta al reves como se debe.",
                80, 1, SlotAccesorio.SOMBRERO, 1));

        registrar(Articulo.accesorio(DIADEMA_FLOR, "Diadema con flor",
                "Para los dias en que quiere verse menos ruda. Solo los dias.",
                100, 1, SlotAccesorio.SOMBRERO, 1));

        registrar(Articulo.accesorio(CASCO_SOLDADO, "Casco de soldado",
                "Casco verde del nuevo del salon. Protege de los balonazos.",
                120, 2, SlotAccesorio.SOMBRERO, 2));

        registrar(Articulo.accesorio(MASCARA_LUCHADORA, "Mascara de luchadora",
                "La mascara roja y dorada del ring. Se desbloquea en el nivel 4.",
                220, 4, SlotAccesorio.SOMBRERO, 3));

        // ---------------- Accesorios: ropa ----------------
        registrar(Articulo.accesorio(SUDADERA_EQUIPO, "Sudadera del equipo",
                "Verde, del equipo de la escuela. Comoda para el patio.",
                110, 2, SlotAccesorio.ROPA, 1));

        registrar(Articulo.accesorio(CHAMARRA_MEZCLILLA, "Chamarra de mezclilla",
                "Noventera hasta la medula. Nunca pasa de moda.",
                140, 3, SlotAccesorio.ROPA, 2));

        registrar(Articulo.accesorio(TRAJE_LUCHADORA, "Traje de luchadora",
                "Morado con cinturon dorado. El atuendo oficial del ring. Nivel 5.",
                260, 5, SlotAccesorio.ROPA, 3));

        // ---------------- Accesorios: extra ----------------
        registrar(Articulo.accesorio(BUFANDA_RAYADA, "Bufanda rayada",
                "A rayas amarillas y rojas, para el recreo de invierno.",
                70, 1, SlotAccesorio.EXTRA, 1));

        registrar(Articulo.accesorio(LENTES_SOL, "Lentes de sol",
                "Oscuros y cuadrados. Nadie sabe para donde esta viendo.",
                90, 1, SlotAccesorio.EXTRA, 1));

        registrar(Articulo.accesorio(AUDIFONOS, "Audifonos de diadema",
                "De los grandotes, con esponja. Para ignorar al mundo. Nivel 3.",
                130, 3, SlotAccesorio.EXTRA, 2));
    }

    private Catalogo() { }

    private static void registrar(Articulo a) {
        POR_ID.put(a.getId(), a);
        TODOS.add(a);
    }

    public static Articulo porId(String id) {
        return POR_ID.get(id);
    }

    public static List<Articulo> todos() {
        return Collections.unmodifiableList(TODOS);
    }

    public static List<Articulo> porTipo(TipoArticulo tipo) {
        List<Articulo> out = new ArrayList<>();
        for (Articulo a : TODOS) {
            if (a.getTipo() == tipo) out.add(a);
        }
        return out;
    }

    public static List<Articulo> porSlot(SlotDecoracion slot) {
        List<Articulo> out = new ArrayList<>();
        for (Articulo a : TODOS) {
            if (a.getTipo() == TipoArticulo.DECORACION && a.getSlot() == slot) out.add(a);
        }
        return out;
    }

    /** Articulos que se desbloquean exactamente al llegar a ese nivel. */
    public static List<Articulo> desbloqueadosEnNivel(int nivel) {
        List<Articulo> out = new ArrayList<>();
        for (Articulo a : TODOS) {
            if (a.getNivelRequerido() == nivel) out.add(a);
        }
        return out;
    }

    public static int totalDecoraciones() {
        return porTipo(TipoArticulo.DECORACION).size();
    }

    public static int totalAccesorios() {
        return porTipo(TipoArticulo.ACCESORIO).size();
    }

    public static List<Articulo> porSlotAccesorio(SlotAccesorio slot) {
        List<Articulo> out = new ArrayList<>();
        for (Articulo a : TODOS) {
            if (a.getTipo() == TipoArticulo.ACCESORIO && a.getSlotAccesorio() == slot) out.add(a);
        }
        return out;
    }
}
