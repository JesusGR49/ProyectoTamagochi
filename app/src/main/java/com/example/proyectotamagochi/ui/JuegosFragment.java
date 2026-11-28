package com.example.proyectotamagochi.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.juegos.AtraparActivity;
import com.example.proyectotamagochi.juegos.MemoriaActivity;
import com.example.proyectotamagochi.juegos.ReflejosActivity;
import com.example.proyectotamagochi.juegos.SaltoActivity;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.Retro;

import java.util.ArrayList;
import java.util.List;

/**
 * Pestaña Jugar: los cuatro minijuegos con sus instrucciones, costo de energía,
 * condiciones de acceso y récords.
 */
public class JuegosFragment extends Fragment implements Refrescable {

    /** Ficha de un minijuego en la lista. */
    private static class Ficha {
        final String nombre;
        final String resumen;
        final String descripcion;
        final Class<?> actividad;
        final int costo;
        final int nivel;
        final int colorBoton;

        Ficha(String nombre, String resumen, String descripcion,
              Class<?> actividad, int costo, int nivel, int colorBoton) {
            this.nombre = nombre;
            this.resumen = resumen;
            this.descripcion = descripcion;
            this.actividad = actividad;
            this.costo = costo;
            this.nivel = nivel;
            this.colorBoton = colorBoton;
        }
    }

    private MotorJuego motor;
    private final List<Ficha> fichas = new ArrayList<>();

    private TextView textoEnergia;
    private TextView textoHistorial;
    private LinearLayout contenedor;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_juegos, container, false);
        motor = MotorJuego.instancia(requireContext());

        textoEnergia = v.findViewById(R.id.textoEnergia);
        textoHistorial = v.findViewById(R.id.textoHistorial);
        contenedor = v.findViewById(R.id.contenedorJuegos);

        armarFichas();
        return v;
    }

    private void armarFichas() {
        fichas.clear();

        fichas.add(new Ficha("Memoria del recreo",
                "8 pares · 24 movimientos · 90 segundos",
                "Destapa dos cartas por turno y encuentra las parejas. Ganas si juntas los "
                        + "8 pares antes de agotar los movimientos o el tiempo. Mientras menos "
                        + "movimientos gastes, más monedas te llevas.",
                MemoriaActivity.class, MemoriaActivity.COSTO_ENERGIA,
                MemoriaActivity.NIVEL_MINIMO, R.drawable.btn_turquesa));

        fichas.add(new Ficha("Lonchera voladora",
                "Atrapar · 3 vidas · 60 segundos",
                "Arrastra el dedo para mover a tu mascota y atrapar la comida que cae. "
                        + "Esquiva la basura y los zapatos viejos. Las atrapadas seguidas suben "
                        + "el combo. Ganas con 250 puntos.",
                AtraparActivity.class, AtraparActivity.COSTO_ENERGIA,
                AtraparActivity.NIVEL_MINIMO, R.drawable.btn_verde));

        fichas.add(new Ficha("Ring de lucha",
                "Reflejos · 3 vidas · la ventana se hace más corta",
                "Aparece una flecha y tienes que tocar ese mismo botón antes de que se acabe "
                        + "la barra. Cada acierto sube el combo y acelera el juego. Ganas si "
                        + "llegas a 20 aciertos.",
                ReflejosActivity.class, ReflejosActivity.COSTO_ENERGIA,
                ReflejosActivity.NIVEL_MINIMO, R.drawable.btn_magenta));

        fichas.add(new Ficha("Brinca el recreo",
                "Saltos · plataformas · 50 metros",
                "Tu mascota rebota sola y tú la mueves de lado arrastrando el dedo. Sube de "
                        + "tabla en tabla sin caerte. Los resortes rosas te avientan más alto y "
                        + "las tablas azules se mueven.",
                SaltoActivity.class, SaltoActivity.COSTO_ENERGIA,
                SaltoActivity.NIVEL_MINIMO, R.drawable.btn_azul));

        LayoutInflater inflador = LayoutInflater.from(requireContext());
        for (Ficha f : fichas) {
            View fila = inflador.inflate(R.layout.item_juego, contenedor, false);
            ((TextView) fila.findViewById(R.id.nombre)).setText(f.nombre);
            ((TextView) fila.findViewById(R.id.resumen)).setText(f.resumen);
            ((TextView) fila.findViewById(R.id.descripcion)).setText(f.descripcion);
            fila.setTag(f);
            contenedor.addView(fila);
        }
    }

    /** Cobra la energía y valida el acceso antes de abrir el minijuego. */
    private void lanzar(Ficha f) {
        ResultadoAccion r = motor.entrarMinijuego(f.costo, f.nivel);
        if (!r.isExito()) {
            ((HomeActivity) requireActivity()).mostrarResultado(r);
            return;
        }
        Retro.exito(requireContext());
        startActivity(new Intent(requireContext(), f.actividad));
    }

    private int recordDe(Partida p, Ficha f) {
        if (f.actividad == MemoriaActivity.class)  return p.getRecordMemoria();
        if (f.actividad == ReflejosActivity.class) return p.getRecordReflejos();
        if (f.actividad == AtraparActivity.class)  return p.getRecordAtrapar();
        if (f.actividad == SaltoActivity.class)    return p.getRecordSalto();
        return 0;
    }

    @Override
    public void onResume() {
        super.onResume();
        refrescar();
    }

    @Override
    public void refrescar() {
        Partida p = motor.getPartida();
        if (p == null || contenedor == null) return;

        int energia = Math.round(p.getNecesidades().getEnergia());

        textoEnergia.setText(p.isDurmiendo()
                ? "Está dormida: despiértala en la pestaña Cuidar para poder jugar."
                : "Energía disponible: " + energia
                  + ". Los minijuegos la gastan y dan monedas y experiencia según tu resultado.");

        for (int i = 0; i < contenedor.getChildCount(); i++) {
            View fila = contenedor.getChildAt(i);
            Object etiqueta = fila.getTag();
            if (!(etiqueta instanceof Ficha)) continue;
            Ficha f = (Ficha) etiqueta;

            boolean bloqueadoNivel = p.getNivel() < f.nivel;
            boolean sinEnergia = energia < f.costo;
            boolean disponible = !bloqueadoNivel && !sinEnergia && !p.isDurmiendo();

            TextView datos = fila.findViewById(R.id.datos);
            AppCompatButton boton = fila.findViewById(R.id.boton);

            if (bloqueadoNivel) {
                datos.setText("Bloqueado: se abre en el nivel " + f.nivel
                        + " (vas en el " + p.getNivel() + ")");
                datos.setTextColor(0xFFFF4D8D);
                boton.setText("Cerrado");
            } else {
                datos.setText("Cuesta " + f.costo + " de energía   ·   Récord: "
                        + recordDe(p, f) + " pts");
                datos.setTextColor(0xFF2BE0D0);
                boton.setText("Jugar");
            }

            boton.setEnabled(disponible);
            boton.setBackgroundResource(disponible ? f.colorBoton : R.drawable.btn_gris);
            boton.setOnClickListener(disponible ? x -> lanzar(f) : null);
        }

        textoHistorial.setText("Partidas jugadas: " + p.getMinijuegosJugados()
                + "   ·   Ganadas: " + p.getMinijuegosGanados()
                + "\nMultiplicador de monedas actual: x"
                + String.format("%.2f", p.multiplicadorMonedas())
                + " (sube con " + motor.etiquetaFuerza() + ", nivel y evolución)");
    }
}
