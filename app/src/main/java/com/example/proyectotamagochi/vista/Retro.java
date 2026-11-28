package com.example.proyectotamagochi.vista;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import com.example.proyectotamagochi.datos.Prefs;

/**
 * Retroalimentación sonora y táctil con tonos del sistema: no hace falta
 * ningún archivo de audio y suena a consola vieja.
 *
 * <p>Respeta el interruptor de sonido de la pantalla de configuración.
 */
public final class Retro {

    private Retro() { }

    public static void exito(Context ctx) {
        tono(ctx, ToneGenerator.TONE_PROP_BEEP, 120);
        vibrar(ctx, 25);
    }

    public static void error(Context ctx) {
        tono(ctx, ToneGenerator.TONE_PROP_NACK, 180);
        vibrar(ctx, 70);
    }

    public static void premio(Context ctx) {
        tono(ctx, ToneGenerator.TONE_PROP_BEEP2, 200);
        vibrar(ctx, 40);
    }

    private static void tono(Context ctx, int tipo, int duracion) {
        if (ctx == null || !new Prefs(ctx).isSonido()) return;
        try {
            final ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_SYSTEM, 75);
            tg.startTone(tipo, duracion);
            new Handler(Looper.getMainLooper()).postDelayed(tg::release, duracion + 120L);
        } catch (RuntimeException ignorada) {
            // Algunos equipos no dejan abrir el generador de tonos; no pasa nada.
        }
    }

    public static void vibrar(Context ctx, long millis) {
        if (ctx == null || !new Prefs(ctx).isSonido()) return;
        try {
            Vibrator v;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = ctx.getSystemService(VibratorManager.class);
                v = vm == null ? null : vm.getDefaultVibrator();
            } else {
                v = ctx.getSystemService(Vibrator.class);
            }
            if (v == null || !v.hasVibrator()) return;
            v.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE));
        } catch (RuntimeException ignorada) {
            // Sin vibrador o sin permiso: se ignora.
        }
    }
}
