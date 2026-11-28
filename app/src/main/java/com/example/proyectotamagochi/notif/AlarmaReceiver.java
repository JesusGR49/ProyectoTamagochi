package com.example.proyectotamagochi.notif;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.datos.Repositorio;
import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.motor.ReglasTiempo;

/**
 * Recibe las alarmas locales. Para el aviso de necesidad critica vuelve a leer la
 * partida de la base de datos y recalcula el deterioro, asi el aviso dice la
 * verdad y no un valor viejo.
 */
public class AlarmaReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String tipo = intent.getStringExtra(Notificaciones.EXTRA_TIPO);
        Context app = context.getApplicationContext();

        Prefs prefs = new Prefs(app);
        long cuentaId = prefs.getCuentaId();
        if (cuentaId <= 0) return;

        Partida p = Repositorio.instancia(app).cargarPartida(cuentaId);
        if (p == null) return;

        if (Notificaciones.TIPO_DESCANSO.equals(tipo)) {
            // Recalculamos para confirmar que ya se completo el descanso.
            ReglasTiempo.aplicar(p, System.currentTimeMillis());
            Repositorio.instancia(app).guardarPartida(p);
            if (!p.isDurmiendo() || p.getNecesidades().getEnergia() >= 99f) {
                Notificaciones.avisoFinDescanso(app, p.getNombreMascota());
            }
            return;
        }

        // Revision de necesidades criticas.
        ReglasTiempo.aplicar(p, System.currentTimeMillis());
        Repositorio.instancia(app).guardarPartida(p);

        Indicador peor = p.getNecesidades().peorCritico();
        if (peor != null) {
            Notificaciones.avisoCritico(app, p.getNombreMascota(),
                    peor.getEtiqueta(), Math.round(p.getNecesidades().valor(peor)));
        }
        // Se reprograma para seguir vigilando.
        Notificaciones.programarRevisionCuidados(app);
    }
}
