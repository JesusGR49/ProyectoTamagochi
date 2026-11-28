package com.example.proyectotamagochi.notif;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.ui.HomeActivity;

/**
 * Las dos alertas locales del juego:
 * <ol>
 *   <li><b>Necesidad critica</b>: una alarma revisa cada cierto tiempo el estado
 *       real de la mascota y avisa si alguna barra se fue debajo de 20.</li>
 *   <li><b>Fin de descanso</b>: al dormirla se programa el aviso para el momento
 *       exacto en que la Energia llegaria a 100.</li>
 * </ol>
 *
 * <p>Se usa {@code setAndAllowWhileIdle}, que no pide el permiso de alarmas
 * exactas. No se busca precision al segundo.
 */
public final class Notificaciones {

    public static final String CANAL_CUIDADOS = "canal_cuidados";
    public static final String CANAL_DESCANSO = "canal_descanso";

    public static final String EXTRA_TIPO = "tipo";
    public static final String TIPO_CUIDADO = "cuidado";
    public static final String TIPO_DESCANSO = "descanso";

    private static final int ID_NOTIF_CUIDADO = 1001;
    private static final int ID_NOTIF_DESCANSO = 1002;

    private static final int COD_ALARMA_CUIDADO = 2001;
    private static final int COD_ALARMA_DESCANSO = 2002;

    /** Cada cuanto se revisa el estado de la mascota en segundo plano. */
    private static final long INTERVALO_REVISION = 2L * 60L * 60L * 1000L; // 2 horas

    private Notificaciones() { }

    public static void crearCanales(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm == null) return;

        NotificationChannel cuidados = new NotificationChannel(
                CANAL_CUIDADOS,
                ctx.getString(R.string.canal_cuidados),
                NotificationManager.IMPORTANCE_DEFAULT);
        cuidados.setDescription(ctx.getString(R.string.canal_cuidados_desc));
        nm.createNotificationChannel(cuidados);

        NotificationChannel descanso = new NotificationChannel(
                CANAL_DESCANSO,
                ctx.getString(R.string.canal_descanso),
                NotificationManager.IMPORTANCE_DEFAULT);
        descanso.setDescription(ctx.getString(R.string.canal_descanso_desc));
        nm.createNotificationChannel(descanso);
    }

    /** true si el usuario dio el permiso y no apago las notificaciones en Ajustes. */
    public static boolean permitido(Context ctx) {
        if (!new Prefs(ctx).isNotificaciones()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return NotificationManagerCompat.from(ctx).areNotificationsEnabled();
    }

    // ==================================================================
    //  Avisos
    // ==================================================================

    public static void avisoCritico(Context ctx, String nombre, String indicador, int valor) {
        if (!permitido(ctx)) return;
        mostrar(ctx, CANAL_CUIDADOS, ID_NOTIF_CUIDADO,
                nombre + " te necesita",
                indicador + " va en " + valor + ". Entra a atenderla antes de que se enferme.");
    }

    public static void avisoFinDescanso(Context ctx, String nombre) {
        if (!permitido(ctx)) return;
        mostrar(ctx, CANAL_DESCANSO, ID_NOTIF_DESCANSO,
                nombre + " ya desperto",
                "Termino su descanso con la energia al tope. Lista para jugar.");
    }

    private static void mostrar(Context ctx, String canal, int id, String titulo, String texto) {
        Intent abrir = new Intent(ctx, HomeActivity.class);
        abrir.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, id, abrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, canal)
                .setSmallIcon(R.drawable.ic_notificacion)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        try {
            NotificationManagerCompat.from(ctx).notify(id, b.build());
        } catch (SecurityException ignorada) {
            // El usuario quito el permiso entre la revision y el aviso.
        }
    }

    // ==================================================================
    //  Alarmas
    // ==================================================================

    private static PendingIntent intentAlarma(Context ctx, String tipo, int codigo) {
        Intent i = new Intent(ctx, AlarmaReceiver.class);
        i.putExtra(EXTRA_TIPO, tipo);
        return PendingIntent.getBroadcast(ctx, codigo, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Programa la siguiente revision de necesidades criticas. */
    public static void programarRevisionCuidados(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am == null) return;
        long cuando = System.currentTimeMillis() + INTERVALO_REVISION;
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando,
                intentAlarma(ctx, TIPO_CUIDADO, COD_ALARMA_CUIDADO));
    }

    public static void cancelarRevisionCuidados(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(intentAlarma(ctx, TIPO_CUIDADO, COD_ALARMA_CUIDADO));
    }

    /** Programa el aviso de fin de descanso dentro de {@code millis}. */
    public static void programarFinDescanso(Context ctx, long millis) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am == null) return;
        if (millis < 15000L) millis = 15000L;
        long cuando = System.currentTimeMillis() + millis;
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando,
                intentAlarma(ctx, TIPO_DESCANSO, COD_ALARMA_DESCANSO));
    }

    public static void cancelarFinDescanso(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(intentAlarma(ctx, TIPO_DESCANSO, COD_ALARMA_DESCANSO));
        NotificationManagerCompat.from(ctx).cancel(ID_NOTIF_DESCANSO);
    }
}
