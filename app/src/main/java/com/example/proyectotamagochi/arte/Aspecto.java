package com.example.proyectotamagochi.arte;

import com.example.proyectotamagochi.modelo.Catalogo;
import com.example.proyectotamagochi.modelo.Inventario;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.RutaEvolucion;

/**
 * La paleta y los adornos de cada personaje. El artista solo sabe dibujar
 * "una nina con gorro"; este objeto decide de que color y con que accesorios,
 * asi los tres personajes y las tres evoluciones salen del mismo dibujo.
 */
public class Aspecto {

    public enum Sombrero { GORRO_ESTAMBRE, GORRA_VOLTEADA, SIN_SOMBRERO, MASCARA_LUCHA,
                           GORRA_CAPITAN, GORRO_REBELDE, CASCO, DIADEMA }
    public enum Pelo { COLETAS_CORTAS, COLETAS_LARGAS, FLEQUILLO }

    public int piel        = 0xFFF6D3B0;
    public int pelo        = 0xFF2A2135;
    public int sombrero    = 0xFFF2902F;
    public int ropa        = 0xFFD9453A;
    public int ropaDetalle = 0xFF9E2419;
    public int pantalon    = 0xFF2E2E45;
    public int zapato      = 0xFF7A4A2B;
    public int acento      = 0xFFFFD23F;

    public Sombrero tipoSombrero = Sombrero.GORRO_ESTAMBRE;
    public Pelo tipoPelo = Pelo.COLETAS_CORTAS;

    public boolean lentes;
    public boolean lentesOscuros;
    public boolean audifonos;
    public boolean cinturonCampeona;
    public boolean bandaDiagonal;
    public boolean silbato;
    public boolean bufanda;

    /**
     * Aspecto completo de una partida: personaje, evolucion y, encima de todo,
     * los accesorios que trae puestos.
     */
    public static Aspecto de(Partida partida) {
        if (partida == null) return new Aspecto();
        Aspecto a = de(partida.getPersonaje(), partida.getEtapa(), partida.getRuta());
        aplicarAccesorios(a, partida.getInventario());
        return a;
    }

    /** Los accesorios se aplican al final: mandan sobre el look base. */
    private static void aplicarAccesorios(Aspecto a, Inventario inv) {
        if (inv == null) return;

        String cabeza = inv.accesorioEn(SlotAccesorio.SOMBRERO);
        if (cabeza != null) {
            switch (cabeza) {
                case Catalogo.GORRA_ROJA:
                    a.tipoSombrero = Sombrero.GORRA_VOLTEADA;
                    a.sombrero = 0xFFDC4A3E;
                    break;
                case Catalogo.CASCO_SOLDADO:
                    a.tipoSombrero = Sombrero.CASCO;
                    a.sombrero = 0xFF6E7A4A;
                    break;
                case Catalogo.DIADEMA_FLOR:
                    a.tipoSombrero = Sombrero.DIADEMA;
                    a.sombrero = 0xFFFF6FA5;
                    break;
                case Catalogo.MASCARA_LUCHADORA:
                    a.tipoSombrero = Sombrero.MASCARA_LUCHA;
                    a.sombrero = 0xFFD9453A;
                    a.acento = 0xFFFFD23F;
                    break;
                default:
                    break;
            }
        }

        String ropa = inv.accesorioEn(SlotAccesorio.ROPA);
        if (ropa != null) {
            switch (ropa) {
                case Catalogo.SUDADERA_EQUIPO:
                    a.ropa = 0xFF46B36B;
                    a.ropaDetalle = 0xFF2C7E49;
                    break;
                case Catalogo.CHAMARRA_MEZCLILLA:
                    a.ropa = 0xFF5B82C4;
                    a.ropaDetalle = 0xFF36538A;
                    break;
                case Catalogo.TRAJE_LUCHADORA:
                    a.ropa = 0xFF8B3FD1;
                    a.ropaDetalle = 0xFF5A24A0;
                    a.cinturonCampeona = true;
                    break;
                default:
                    break;
            }
        }

        String extra = inv.accesorioEn(SlotAccesorio.EXTRA);
        if (extra != null) {
            switch (extra) {
                case Catalogo.LENTES_SOL:     a.lentesOscuros = true; break;
                case Catalogo.AUDIFONOS:      a.audifonos = true; break;
                case Catalogo.BUFANDA_RAYADA: a.bufanda = true; break;
                default: break;
            }
        }
    }

    public static Aspecto de(Personaje personaje, int etapa, RutaEvolucion ruta) {
        Aspecto a = base(personaje == null ? Personaje.SPINELLI : personaje);
        if (etapa >= 2 && ruta != null && ruta != RutaEvolucion.NINGUNA) {
            evolucionar(a, ruta);
        }
        return a;
    }

    private static Aspecto base(Personaje personaje) {
        Aspecto a = new Aspecto();
        switch (personaje) {
            case TJ:
                a.pelo = 0xFF7A4A24;
                a.sombrero = 0xFFDC4A3E;
                a.ropa = 0xFF46B36B;
                a.ropaDetalle = 0xFF2C7E49;
                a.pantalon = 0xFF3C6FC4;
                a.zapato = 0xFFF0F0F0;
                a.tipoSombrero = Sombrero.GORRA_VOLTEADA;
                a.tipoPelo = Pelo.FLEQUILLO;
                break;

            case GRETCHEN:
                a.pelo = 0xFFC05A2E;
                a.ropa = 0xFF8FCEEA;
                a.ropaDetalle = 0xFF5FA3C4;
                a.pantalon = 0xFF3C4A8C;
                a.zapato = 0xFF2A2135;
                a.tipoSombrero = Sombrero.SIN_SOMBRERO;
                a.tipoPelo = Pelo.COLETAS_LARGAS;
                a.lentes = true;
                break;

            case SPINELLI:
            default:
                // Los valores por defecto ya son los de Spinelli.
                break;
        }
        return a;
    }

    private static void evolucionar(Aspecto a, RutaEvolucion ruta) {
        switch (ruta) {
            case FUERZA:
                a.tipoSombrero = Sombrero.MASCARA_LUCHA;
                a.sombrero = 0xFFD9453A;
                a.ropa = 0xFFD9453A;
                a.ropaDetalle = 0xFF8E1F18;
                a.cinturonCampeona = true;
                a.zapato = 0xFFE8B733;
                a.acento = 0xFFFFD23F;
                break;

            case CUIDADO:
                a.tipoSombrero = Sombrero.GORRA_CAPITAN;
                a.sombrero = 0xFF3F8EE0;
                a.ropa = 0xFF2F6FD0;
                a.ropaDetalle = 0xFF1C4C99;
                a.pantalon = 0xFF1C4C99;
                a.zapato = 0xFFF0F0F0;
                a.bandaDiagonal = true;
                a.silbato = true;
                break;

            case REBELDE:
                a.tipoSombrero = Sombrero.GORRO_REBELDE;
                a.sombrero = 0xFF8B5CF6;
                a.ropa = 0xFF2A2333;
                a.ropaDetalle = 0xFF15111C;
                a.pantalon = 0xFF1A1620;
                a.zapato = 0xFF15111C;
                a.lentesOscuros = true;
                a.audifonos = true;
                break;

            default:
                break;
        }
    }
}
