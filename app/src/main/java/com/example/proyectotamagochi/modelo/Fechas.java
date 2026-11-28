package com.example.proyectotamagochi.modelo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Utilidades de fecha. El dia se guarda como yyyy-MM-dd para las misiones diarias. */
public final class Fechas {

    private static final SimpleDateFormat DIA =
            new SimpleDateFormat("yyyy-MM-dd", new Locale("es", "MX"));
    private static final SimpleDateFormat HORA =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "MX"));

    private Fechas() { }

    public static String diaDe(long millis) {
        synchronized (DIA) {
            return DIA.format(new Date(millis));
        }
    }

    public static String diaDeHoy() {
        return diaDe(System.currentTimeMillis());
    }

    public static String fechaHora(long millis) {
        synchronized (HORA) {
            return HORA.format(new Date(millis));
        }
    }

    /** Texto tipo "2 h 15 min" para el tiempo transcurrido. */
    public static String duracionCorta(long millis) {
        if (millis < 0) millis = 0;
        long minutos = millis / 60000L;
        long horas = minutos / 60;
        long dias = horas / 24;
        if (dias > 0) return dias + " d " + (horas % 24) + " h";
        if (horas > 0) return horas + " h " + (minutos % 60) + " min";
        if (minutos > 0) return minutos + " min";
        return (millis / 1000L) + " s";
    }
}
