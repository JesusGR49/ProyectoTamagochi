package com.example.proyectotamagochi.vista;

import com.example.proyectotamagochi.modelo.Catalogo;

/**
 * Sprites de los articulos, de las decoraciones de la habitacion y de los
 * simbolos del minijuego de memoria. Todo dibujado con rectangulos.
 */
public final class SpriteObjetos {

    private SpriteObjetos() { }

    // ==================================================================
    //  Iconos de 16x16 para tienda e inventario
    // ==================================================================

    public static PixelGrid icono(String idArticulo) {
        PixelGrid g = new PixelGrid(16, 16);
        if (idArticulo == null) return g;
        switch (idArticulo) {
            case Catalogo.SANDWICH_ATUN:   sandwich(g); break;
            case Catalogo.PALETA_HIELO:    paleta(g); break;
            case Catalogo.LECHE_CAFETERIA: leche(g); break;
            case Catalogo.JABON_ESCUELA:   jabon(g); break;
            case Catalogo.BOTIQUIN:        botiquin(g); break;
            case Catalogo.JARABE_NARANJA:  jarabe(g); break;
            case Catalogo.POSTER_LUCHA:    posterChico(g); break;
            case Catalogo.RELOJ_SALON:     relojChico(g); break;
            case Catalogo.CINTURON_CAMPEONA: cinturonChico(g); break;
            case Catalogo.ALFOMBRA_RAYOS:  alfombraChica(g); break;
            case Catalogo.RED_TETHERBALL:  tetherChico(g); break;
            case Catalogo.CACTUS_MACETA:   cactusChico(g); break;
            case Catalogo.LAMPARA_LAVA:    lamparaChica(g); break;
            case Catalogo.TELE_CAJA:       teleChica(g); break;
            case Catalogo.GORRA_ROJA:        gorraChica(g); break;
            case Catalogo.CASCO_SOLDADO:     cascoChico(g); break;
            case Catalogo.DIADEMA_FLOR:      diademaChica(g); break;
            case Catalogo.MASCARA_LUCHADORA: mascaraChica(g); break;
            case Catalogo.SUDADERA_EQUIPO:   prendaChica(g, 0xFF46B36B, 0xFF2C7E49, true); break;
            case Catalogo.CHAMARRA_MEZCLILLA: prendaChica(g, 0xFF5B82C4, 0xFF36538A, false); break;
            case Catalogo.TRAJE_LUCHADORA:   trajeChico(g); break;
            case Catalogo.LENTES_SOL:        lentesChicos(g); break;
            case Catalogo.AUDIFONOS:         audifonosChicos(g); break;
            case Catalogo.BUFANDA_RAYADA:    bufandaChica(g); break;
            default: g.rect(4, 4, 8, 8, Paleta.GRIS); break;
        }
        g.contorno(Paleta.TINTA);
        return g;
    }

    private static void sandwich(PixelGrid g) {
        g.rect(2, 3, 12, 3, 0xFFE8B96A);
        g.rect(2, 3, 12, 1, 0xFFC18E42);
        g.rect(2, 6, 12, 1, Paleta.VERDE);
        g.rect(2, 7, 12, 2, 0xFFD98B6A);
        g.rect(2, 9, 12, 3, 0xFFE8B96A);
        g.rect(2, 11, 12, 1, 0xFFC18E42);
    }

    private static void paleta(PixelGrid g) {
        g.rect(7, 11, 2, 4, Paleta.MADERA);
        g.rect(4, 2, 8, 9, Paleta.TURQUESA);
        g.rect(4, 2, 8, 3, Paleta.ROSA);
        g.rect(5, 5, 1, 5, Paleta.BLANCO);
    }

    private static void leche(PixelGrid g) {
        g.rect(5, 1, 6, 2, Paleta.AZUL);
        g.rect(4, 3, 8, 11, Paleta.BLANCO);
        g.rect(5, 7, 6, 4, Paleta.AZUL);
        g.rect(6, 8, 4, 2, Paleta.BLANCO);
    }

    private static void jabon(PixelGrid g) {
        g.rect(3, 7, 10, 6, Paleta.AGUA);
        g.rect(4, 8, 4, 1, Paleta.BLANCO);
        g.rect(4, 3, 2, 2, Paleta.BLANCO);
        g.rect(8, 1, 2, 2, Paleta.BLANCO);
        g.rect(11, 4, 2, 2, Paleta.BLANCO);
    }

    private static void botiquin(PixelGrid g) {
        g.rect(6, 2, 4, 2, Paleta.GRIS_OSC);
        g.rect(2, 4, 12, 9, Paleta.BLANCO);
        g.marco(2, 4, 12, 9, Paleta.GRIS_OSC);
        g.rect(7, 6, 2, 5, Paleta.ROJO);
        g.rect(5, 7, 6, 2, Paleta.ROJO);
    }

    private static void jarabe(PixelGrid g) {
        g.rect(6, 1, 4, 2, Paleta.GRIS);
        g.rect(6, 3, 4, 2, Paleta.NARANJA);
        g.rect(4, 5, 8, 9, Paleta.NARANJA);
        g.rect(5, 6, 2, 2, 0xFFFFC080);
        g.rect(5, 9, 6, 4, Paleta.BLANCO);
    }

    private static void posterChico(PixelGrid g) {
        g.rect(1, 2, 14, 12, Paleta.ORO);
        g.rect(2, 3, 12, 10, 0xFF2B2B40);
        g.rect(6, 4, 4, 3, Paleta.ROJO);
        g.rect(6, 7, 4, 4, Paleta.BLANCO);
        g.rect(4, 7, 2, 2, Paleta.PIEL);
        g.rect(10, 7, 2, 2, Paleta.PIEL);
        g.rect(3, 11, 10, 1, Paleta.ORO);
    }

    private static void relojChico(PixelGrid g) {
        g.rect(2, 2, 12, 12, Paleta.GRIS_OSC);
        g.rect(3, 3, 10, 10, Paleta.BLANCO);
        g.rect(7, 5, 1, 4, Paleta.TINTA);
        g.rect(8, 8, 4, 1, Paleta.TINTA);
        g.set(7, 8, Paleta.ROJO);
    }

    private static void cinturonChico(PixelGrid g) {
        g.rect(0, 6, 16, 4, Paleta.CAFE);
        g.rect(0, 7, 16, 1, Paleta.CAFE_OSC);
        g.rect(4, 3, 8, 10, Paleta.ORO);
        g.rect(6, 6, 4, 4, Paleta.ORO_CLARO);
        g.set(7, 7, Paleta.CAFE_OSC);
        g.set(8, 8, Paleta.CAFE_OSC);
    }

    private static void alfombraChica(PixelGrid g) {
        g.rect(0, 5, 16, 7, Paleta.MORADO);
        g.rect(0, 5, 16, 1, 0xFF6D3FD1);
        g.rect(0, 11, 16, 1, 0xFF6D3FD1);
        g.rect(2, 7, 3, 2, Paleta.ORO);
        g.rect(6, 8, 3, 2, Paleta.ORO);
        g.rect(10, 7, 3, 2, Paleta.ORO);
    }

    private static void tetherChico(PixelGrid g) {
        g.rect(7, 2, 2, 12, Paleta.GRIS);
        g.rect(5, 13, 6, 2, Paleta.GRIS_OSC);
        g.set(9, 3, Paleta.BLANCO);
        g.set(10, 4, Paleta.BLANCO);
        g.rect(10, 5, 4, 4, Paleta.NARANJA);
        g.rect(10, 6, 4, 1, Paleta.BLANCO);
    }

    private static void cactusChico(PixelGrid g) {
        g.rect(5, 11, 6, 4, 0xFFC45E12);
        g.rect(4, 10, 8, 2, 0xFFE07A22);
        g.rect(7, 3, 3, 8, Paleta.VERDE);
        g.rect(4, 6, 3, 2, Paleta.VERDE);
        g.rect(4, 4, 2, 3, Paleta.VERDE);
        g.rect(10, 7, 3, 2, Paleta.VERDE);
        g.rect(11, 5, 2, 3, Paleta.VERDE);
        g.rect(7, 1, 3, 2, Paleta.ROSA);
    }

    private static void lamparaChica(PixelGrid g) {
        g.rect(4, 12, 8, 3, Paleta.GRIS_OSC);
        g.rect(6, 10, 4, 2, Paleta.GRIS);
        g.rect(5, 2, 6, 8, Paleta.ROSA);
        g.rect(6, 1, 4, 1, Paleta.GRIS);
        g.set(6, 4, Paleta.ORO_CLARO);
        g.set(8, 6, Paleta.ORO_CLARO);
        g.set(7, 8, Paleta.ORO_CLARO);
    }

    private static void teleChica(PixelGrid g) {
        g.set(5, 1, Paleta.GRIS);
        g.set(6, 2, Paleta.GRIS);
        g.set(11, 1, Paleta.GRIS);
        g.set(10, 2, Paleta.GRIS);
        g.rect(0, 3, 16, 11, 0xFF5A4A3A);
        g.rect(2, 5, 9, 7, Paleta.TURQUESA);
        g.rect(3, 6, 3, 2, Paleta.BLANCO);
        g.set(13, 6, Paleta.GRIS);
        g.set(13, 9, Paleta.GRIS);
        g.rect(2, 14, 2, 2, Paleta.CAFE_OSC);
        g.rect(12, 14, 2, 2, Paleta.CAFE_OSC);
    }

    // ------------------ Accesorios ------------------

    private static void gorraChica(PixelGrid g) {
        g.rect(4, 4, 8, 2, 0xFFDC4A3E);
        g.rect(3, 6, 10, 3, 0xFFDC4A3E);
        g.rect(2, 9, 12, 2, 0xFFB03A30);
        g.rect(12, 6, 3, 3, 0xFFB03A30);   // visera al reves
        g.rect(5, 5, 3, 1, 0xFFF08A80);
    }

    private static void cascoChico(PixelGrid g) {
        g.rect(4, 3, 8, 2, 0xFF6E7A4A);
        g.rect(3, 5, 10, 4, 0xFF6E7A4A);
        g.rect(1, 9, 14, 2, 0xFF525C36);
        g.rect(5, 4, 3, 1, 0xFF8F9C66);
        g.rect(3, 11, 2, 3, 0xFF3F4629);
        g.rect(11, 11, 2, 3, 0xFF3F4629);
    }

    private static void diademaChica(PixelGrid g) {
        g.rect(3, 6, 10, 2, 0xFFFF6FA5);
        g.rect(2, 7, 2, 3, 0xFFFF6FA5);
        g.rect(12, 7, 2, 3, 0xFFFF6FA5);
        g.rect(9, 2, 4, 4, 0xFFFF9EC4);
        g.rect(8, 3, 6, 2, 0xFFFF9EC4);
        g.rect(10, 3, 2, 2, Paleta.ORO);
    }

    private static void mascaraChica(PixelGrid g) {
        g.rect(3, 2, 10, 12, 0xFFD9453A);
        g.rect(3, 6, 10, 2, Paleta.ORO);
        g.rect(4, 8, 3, 3, Paleta.ORO_CLARO);
        g.rect(9, 8, 3, 3, Paleta.ORO_CLARO);
        g.rect(5, 9, 1, 1, Paleta.TINTA);
        g.rect(10, 9, 1, 1, Paleta.TINTA);
        g.rect(7, 1, 2, 2, Paleta.ORO);
    }

    private static void prendaChica(PixelGrid g, int claro, int oscuro, boolean capucha) {
        g.rect(4, 4, 8, 9, claro);
        g.rect(2, 5, 2, 5, oscuro);
        g.rect(12, 5, 2, 5, oscuro);
        g.rect(7, 5, 2, 8, oscuro);
        if (capucha) {
            g.rect(5, 2, 6, 3, oscuro);
        } else {
            g.rect(4, 4, 8, 1, oscuro);
            g.rect(5, 6, 1, 4, Paleta.ORO_CLARO);
            g.rect(10, 6, 1, 4, Paleta.ORO_CLARO);
        }
    }

    private static void trajeChico(PixelGrid g) {
        g.rect(4, 3, 8, 8, 0xFF8B3FD1);
        g.rect(2, 4, 2, 4, 0xFF5A24A0);
        g.rect(12, 4, 2, 4, 0xFF5A24A0);
        g.rect(3, 10, 10, 3, Paleta.ORO);
        g.rect(6, 9, 4, 5, Paleta.ORO_CLARO);
        g.rect(7, 11, 2, 2, 0xFF8B3FD1);
    }

    private static void lentesChicos(PixelGrid g) {
        g.rect(1, 6, 14, 2, Paleta.GRIS_OSC);
        g.rect(2, 5, 5, 5, Paleta.TINTA);
        g.rect(9, 5, 5, 5, Paleta.TINTA);
        g.rect(3, 6, 2, 1, 0xFF6B72A6);
        g.rect(10, 6, 2, 1, 0xFF6B72A6);
    }

    private static void audifonosChicos(PixelGrid g) {
        g.rect(4, 2, 8, 2, Paleta.GRIS);
        g.rect(2, 3, 2, 3, Paleta.GRIS);
        g.rect(12, 3, 2, 3, Paleta.GRIS);
        g.rect(1, 5, 4, 7, 0xFFFF6FA5);
        g.rect(11, 5, 4, 7, 0xFFFF6FA5);
        g.rect(2, 7, 2, 3, 0xFFC02E78);
        g.rect(12, 7, 2, 3, 0xFFC02E78);
    }

    private static void bufandaChica(PixelGrid g) {
        g.rect(2, 5, 12, 4, 0xFFCC3F36);
        g.rect(4, 5, 2, 4, 0xFFE8B733);
        g.rect(8, 5, 2, 4, 0xFFE8B733);
        g.rect(12, 5, 2, 4, 0xFFE8B733);
        g.rect(9, 9, 4, 6, 0xFFCC3F36);
        g.rect(9, 11, 4, 2, 0xFFE8B733);
    }

    // ==================================================================
    //  Decoraciones grandes para la habitacion
    // ==================================================================

    /** Sprite grande de la decoracion, alineado por su base. Null si no aplica. */
    public static PixelGrid decoracion(String idArticulo) {
        if (idArticulo == null) return null;
        PixelGrid g;
        switch (idArticulo) {
            case Catalogo.POSTER_LUCHA:
                g = new PixelGrid(20, 16);
                g.rect(0, 0, 20, 16, Paleta.ORO);
                g.rect(1, 1, 18, 14, 0xFF2B2B40);
                g.rect(8, 2, 5, 4, Paleta.ROJO);
                g.rect(9, 3, 3, 1, Paleta.ORO_CLARO);
                g.rect(8, 6, 5, 5, Paleta.BLANCO);
                g.rect(5, 6, 3, 3, Paleta.PIEL);
                g.rect(13, 6, 3, 3, Paleta.PIEL);
                g.rect(8, 11, 2, 3, Paleta.AZUL);
                g.rect(11, 11, 2, 3, Paleta.AZUL);
                g.rect(3, 13, 14, 1, Paleta.ORO);
                break;

            case Catalogo.RELOJ_SALON:
                g = new PixelGrid(16, 16);
                g.rect(0, 0, 16, 16, Paleta.GRIS_OSC);
                g.rect(1, 1, 14, 14, Paleta.BLANCO);
                g.set(8, 2, Paleta.TINTA);
                g.set(8, 13, Paleta.TINTA);
                g.set(2, 8, Paleta.TINTA);
                g.set(13, 8, Paleta.TINTA);
                g.rect(7, 5, 2, 4, Paleta.TINTA);
                g.rect(8, 8, 5, 1, Paleta.TINTA);
                g.set(7, 8, Paleta.ROJO);
                break;

            case Catalogo.CINTURON_CAMPEONA:
                g = new PixelGrid(22, 14);
                g.rect(0, 4, 22, 6, Paleta.CAFE);
                g.rect(0, 5, 22, 1, Paleta.CAFE_OSC);
                g.rect(6, 1, 10, 12, Paleta.ORO);
                g.marco(6, 1, 10, 12, Paleta.ORO_CLARO);
                g.rect(9, 4, 4, 6, Paleta.ORO_CLARO);
                g.set(10, 6, Paleta.CAFE_OSC);
                g.set(11, 6, Paleta.CAFE_OSC);
                break;

            case Catalogo.ALFOMBRA_RAYOS:
                g = new PixelGrid(28, 10);
                g.rect(0, 0, 28, 10, Paleta.MORADO);
                g.rect(0, 0, 28, 1, 0xFF6D3FD1);
                g.rect(0, 9, 28, 1, 0xFF6D3FD1);
                g.rect(2, 3, 3, 2, Paleta.ORO);
                g.rect(6, 5, 3, 2, Paleta.ORO);
                g.rect(10, 3, 3, 2, Paleta.ORO);
                g.rect(14, 5, 3, 2, Paleta.ORO);
                g.rect(18, 3, 3, 2, Paleta.ORO);
                g.rect(22, 5, 3, 2, Paleta.ORO);
                break;

            case Catalogo.RED_TETHERBALL:
                g = new PixelGrid(18, 24);
                g.rect(8, 0, 3, 21, Paleta.GRIS);
                g.rect(8, 0, 1, 21, Paleta.BLANCO);
                g.rect(5, 21, 9, 3, Paleta.GRIS_OSC);
                g.set(11, 2, Paleta.BLANCO);
                g.set(12, 3, Paleta.BLANCO);
                g.set(13, 4, Paleta.BLANCO);
                g.rect(13, 5, 5, 5, Paleta.NARANJA);
                g.rect(13, 7, 5, 1, Paleta.BLANCO);
                break;

            case Catalogo.CACTUS_MACETA:
                g = new PixelGrid(16, 22);
                g.rect(4, 15, 8, 7, 0xFFC45E12);
                g.rect(3, 14, 10, 2, 0xFFE07A22);
                g.rect(4, 19, 8, 1, 0xFF9A4A0E);
                g.rect(7, 4, 3, 11, Paleta.VERDE);
                g.rect(9, 4, 1, 11, 0xFF2FA347);
                g.rect(4, 8, 3, 2, Paleta.VERDE);
                g.rect(4, 5, 2, 4, Paleta.VERDE);
                g.rect(10, 10, 3, 2, Paleta.VERDE);
                g.rect(11, 7, 2, 4, Paleta.VERDE);
                g.set(8, 6, Paleta.ORO_CLARO);
                g.set(8, 10, Paleta.ORO_CLARO);
                g.set(5, 6, Paleta.ORO_CLARO);
                g.rect(7, 2, 3, 2, Paleta.ROSA);
                break;

            case Catalogo.LAMPARA_LAVA:
                g = new PixelGrid(14, 22);
                g.rect(2, 17, 10, 5, Paleta.GRIS_OSC);
                g.rect(2, 17, 10, 1, Paleta.GRIS);
                g.rect(4, 14, 6, 3, Paleta.GRIS);
                g.rect(3, 2, 8, 12, Paleta.ROSA);
                g.rect(4, 3, 1, 10, 0xFFFFA0C0);
                g.rect(5, 5, 2, 2, Paleta.ORO_CLARO);
                g.rect(7, 8, 2, 2, Paleta.ORO_CLARO);
                g.rect(5, 10, 2, 2, Paleta.ORO_CLARO);
                g.rect(4, 0, 6, 2, Paleta.GRIS);
                break;

            case Catalogo.TELE_CAJA:
                g = new PixelGrid(24, 20);
                g.set(7, 0, Paleta.GRIS);
                g.set(8, 1, Paleta.GRIS);
                g.set(9, 2, Paleta.GRIS);
                g.set(16, 0, Paleta.GRIS);
                g.set(15, 1, Paleta.GRIS);
                g.set(14, 2, Paleta.GRIS);
                g.rect(0, 3, 24, 15, 0xFF5A4A3A);
                g.rect(0, 3, 24, 1, 0xFF7A6A52);
                g.rect(2, 5, 15, 11, Paleta.TINTA);
                g.rect(3, 6, 13, 9, Paleta.TURQUESA);
                g.rect(4, 7, 4, 2, Paleta.BLANCO);
                g.rect(19, 7, 3, 3, Paleta.GRIS);
                g.rect(19, 12, 3, 3, Paleta.GRIS);
                g.rect(18, 16, 5, 1, Paleta.GRIS_OSC);
                g.rect(3, 18, 3, 2, Paleta.CAFE_OSC);
                g.rect(18, 18, 3, 2, Paleta.CAFE_OSC);
                break;

            default:
                return null;
        }
        g.contorno(Paleta.TINTA);
        return g;
    }

    // ==================================================================
    //  Simbolos del minijuego de memoria
    // ==================================================================

    /** Ocho simbolos distintos para los ocho pares del juego de memoria. */
    public static final int SIMBOLOS_MEMORIA = 8;

    public static PixelGrid simboloMemoria(int indice) {
        PixelGrid g = new PixelGrid(16, 16);
        switch (((indice % SIMBOLOS_MEMORIA) + SIMBOLOS_MEMORIA) % SIMBOLOS_MEMORIA) {
            case 0: // Pelota de kickball
                g.rect(5, 2, 6, 1, Paleta.ROJO);
                g.rect(3, 3, 10, 2, Paleta.ROJO);
                g.rect(2, 5, 12, 6, Paleta.ROJO);
                g.rect(3, 11, 10, 2, Paleta.ROJO);
                g.rect(5, 13, 6, 1, Paleta.ROJO);
                g.rect(2, 7, 12, 1, Paleta.BLANCO);
                g.rect(7, 3, 2, 10, Paleta.BLANCO);
                break;
            case 1: // Patineta
                g.rect(1, 5, 2, 3, Paleta.MADERA);
                g.rect(13, 5, 2, 3, Paleta.MADERA);
                g.rect(2, 7, 12, 3, Paleta.MADERA);
                g.rect(2, 7, 12, 1, 0xFFD39A5E);
                g.rect(3, 10, 3, 2, Paleta.GRIS);
                g.rect(10, 10, 3, 2, Paleta.GRIS);
                break;
            case 2: // Gorro de estambre
                g.rect(5, 3, 6, 2, Paleta.GORRO);
                g.rect(4, 5, 8, 3, Paleta.GORRO);
                g.rect(3, 8, 10, 2, Paleta.GORRO_SOMBRA);
                g.rect(7, 1, 2, 2, Paleta.GORRO_SOMBRA);
                break;
            case 3: // Sandwich
                sandwich(g);
                break;
            case 4: // Trompo
                g.rect(4, 2, 8, 2, Paleta.ORO);
                g.rect(3, 4, 10, 2, Paleta.MORADO);
                g.rect(4, 6, 8, 2, Paleta.MORADO);
                g.rect(5, 8, 6, 2, Paleta.MORADO);
                g.rect(6, 10, 4, 2, Paleta.MORADO);
                g.rect(7, 12, 2, 2, Paleta.GRIS);
                break;
            case 5: // Canica
                g.rect(4, 4, 8, 8, Paleta.TURQUESA);
                g.rect(3, 6, 10, 4, Paleta.TURQUESA);
                g.rect(6, 3, 4, 10, Paleta.TURQUESA);
                g.rect(6, 6, 4, 4, Paleta.ROSA);
                g.rect(5, 5, 2, 2, Paleta.BLANCO);
                break;
            case 6: // Silbato
                g.set(1, 4, Paleta.BLANCO);
                g.set(2, 5, Paleta.BLANCO);
                g.rect(3, 6, 8, 5, Paleta.GRIS);
                g.rect(3, 6, 8, 1, Paleta.BLANCO);
                g.rect(11, 7, 4, 2, Paleta.GRIS_OSC);
                g.rect(6, 8, 2, 2, Paleta.TINTA);
                break;
            default: // Estrella
                g.rect(7, 1, 2, 4, Paleta.ORO);
                g.rect(1, 5, 14, 2, Paleta.ORO);
                g.rect(3, 7, 10, 2, Paleta.ORO);
                g.rect(4, 9, 8, 2, Paleta.ORO);
                g.rect(3, 11, 3, 3, Paleta.ORO);
                g.rect(10, 11, 3, 3, Paleta.ORO);
                g.rect(6, 6, 4, 3, Paleta.ORO_CLARO);
                break;
        }
        g.contorno(Paleta.TINTA);
        return g;
    }

    // ==================================================================
    //  Iconos sueltos de interfaz
    // ==================================================================

    public static PixelGrid moneda() {
        PixelGrid g = new PixelGrid(12, 12);
        g.rect(4, 0, 4, 1, Paleta.ORO_CLARO);
        g.rect(2, 1, 8, 1, Paleta.ORO);
        g.rect(1, 2, 10, 7, Paleta.ORO);
        g.rect(2, 9, 8, 1, Paleta.ORO);
        g.rect(4, 10, 4, 1, 0xFFC9A016);
        g.rect(3, 2, 2, 2, Paleta.ORO_CLARO);
        g.rect(5, 4, 2, 4, 0xFFC9A016);
        g.contorno(Paleta.TINTA);
        return g;
    }

    public static PixelGrid candado() {
        PixelGrid g = new PixelGrid(12, 12);
        g.marco(3, 1, 6, 6, Paleta.GRIS);
        g.rect(2, 5, 8, 6, Paleta.GRIS);
        g.rect(2, 5, 8, 1, Paleta.BLANCO);
        g.rect(5, 7, 2, 3, Paleta.TINTA);
        g.contorno(Paleta.TINTA);
        return g;
    }

    public static PixelGrid rayo() {
        PixelGrid g = new PixelGrid(10, 14);
        g.rect(5, 0, 3, 4, Paleta.ORO);
        g.rect(3, 4, 4, 2, Paleta.ORO);
        g.rect(2, 6, 6, 2, Paleta.ORO);
        g.rect(4, 8, 3, 3, Paleta.ORO);
        g.rect(3, 11, 2, 3, Paleta.ORO);
        g.contorno(Paleta.TINTA);
        return g;
    }

    /**
     * Flecha para el minijuego de reflejos.
     *
     * @param direccion 0 arriba, 1 derecha, 2 abajo, 3 izquierda
     */
    public static PixelGrid flecha(int direccion, int color) {
        PixelGrid g = new PixelGrid(16, 16);
        g.rect(7, 1, 2, 2, color);
        g.rect(6, 3, 4, 2, color);
        g.rect(5, 5, 6, 2, color);
        g.rect(4, 7, 8, 2, color);
        g.rect(6, 9, 4, 6, color);
        int vueltas = ((direccion % 4) + 4) % 4;
        for (int i = 0; i < vueltas; i++) g = rotar90(g);
        g.contorno(Paleta.TINTA);
        return g;
    }

    /** Gira el lienzo 90 grados en el sentido del reloj. */
    private static PixelGrid rotar90(PixelGrid origen) {
        PixelGrid g = new PixelGrid(origen.alto, origen.ancho);
        for (int y = 0; y < origen.alto; y++) {
            for (int x = 0; x < origen.ancho; x++) {
                int c = origen.get(x, y);
                if (c != 0) g.set(origen.alto - 1 - y, x, c);
            }
        }
        return g;
    }

    public static PixelGrid corazon() {
        PixelGrid g = new PixelGrid(12, 11);
        g.rect(1, 1, 3, 2, Paleta.ROJO);
        g.rect(7, 1, 3, 2, Paleta.ROJO);
        g.rect(0, 3, 11, 3, Paleta.ROJO);
        g.rect(1, 6, 9, 2, Paleta.ROJO);
        g.rect(3, 8, 5, 1, Paleta.ROJO);
        g.rect(4, 9, 3, 1, Paleta.ROJO);
        g.rect(2, 2, 2, 2, 0xFFFF8A8A);
        g.contorno(Paleta.TINTA);
        return g;
    }
}
