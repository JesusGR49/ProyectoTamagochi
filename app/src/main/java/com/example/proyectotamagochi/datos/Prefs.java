package com.example.proyectotamagochi.datos;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Preferencias simples: sesion activa y ajustes. El estado del juego vive en
 * SQLite; aqui solo van cosas sueltas.
 */
public class Prefs {

    private static final String ARCHIVO = "retropet_prefs";

    private static final String K_CUENTA = "cuenta_id";
    private static final String K_USUARIO = "usuario";
    private static final String K_SONIDO = "sonido";
    private static final String K_NOTIFS = "notificaciones";
    private static final String K_PERMISO_PEDIDO = "permiso_notif_pedido";

    private final SharedPreferences sp;

    public Prefs(Context contexto) {
        sp = contexto.getApplicationContext()
                .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public long getCuentaId() { return sp.getLong(K_CUENTA, -1L); }

    public String getUsuario() { return sp.getString(K_USUARIO, ""); }

    public void iniciarSesion(long cuentaId, String usuario) {
        sp.edit().putLong(K_CUENTA, cuentaId).putString(K_USUARIO, usuario).apply();
    }

    public void cerrarSesion() {
        sp.edit().remove(K_CUENTA).remove(K_USUARIO).apply();
    }

    public boolean haySesion() { return getCuentaId() > 0; }

    public boolean isSonido() { return sp.getBoolean(K_SONIDO, true); }
    public void setSonido(boolean v) { sp.edit().putBoolean(K_SONIDO, v).apply(); }

    public boolean isNotificaciones() { return sp.getBoolean(K_NOTIFS, true); }
    public void setNotificaciones(boolean v) { sp.edit().putBoolean(K_NOTIFS, v).apply(); }

    public boolean isPermisoPedido() { return sp.getBoolean(K_PERMISO_PEDIDO, false); }
    public void setPermisoPedido(boolean v) { sp.edit().putBoolean(K_PERMISO_PEDIDO, v).apply(); }
}
