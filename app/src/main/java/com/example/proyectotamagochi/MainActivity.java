package com.example.proyectotamagochi;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.notif.Notificaciones;
import com.example.proyectotamagochi.ui.HomeActivity;
import com.example.proyectotamagochi.ui.LoginActivity;
import com.example.proyectotamagochi.ui.SeleccionPersonajeActivity;

/**
 * Pantalla de arranque. No muestra interfaz: decide a donde mandar al jugador.
 *
 * <ul>
 *   <li>Sin sesion -> login.</li>
 *   <li>Con sesion pero sin partida -> seleccion de personaje.</li>
 *   <li>Con sesion y partida -> hogar.</li>
 * </ul>
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Notificaciones.crearCanales(this);

        Prefs prefs = new Prefs(this);
        Intent destino;

        if (!prefs.haySesion()) {
            destino = new Intent(this, LoginActivity.class);
        } else {
            MotorJuego motor = MotorJuego.instancia(this);
            if (motor.cargarDeSesion()) {
                destino = new Intent(this, HomeActivity.class);
            } else {
                destino = new Intent(this, SeleccionPersonajeActivity.class);
            }
        }

        startActivity(destino);
        finish();
    }
}
