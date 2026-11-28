package com.example.proyectotamagochi.vista;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Ajuste de bordes para pantalla completa.
 *
 * <p>Desde Android 15 el sistema dibuja la app por debajo de la barra de estado
 * y de la de navegacion. Sin esto, la cabecera se encima con el reloj y la
 * bateria. Se aplica el relleno una sola vez sobre el contenedor raiz, asi que
 * cada pantalla solo tiene que llamar a este metodo.
 */
public final class Pantalla {

    private Pantalla() { }

    public static void ajustarBordes(Activity actividad) {
        if (actividad == null) return;
        final View raiz = actividad.findViewById(android.R.id.content);
        if (raiz == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets barras = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(raiz);
    }
}
