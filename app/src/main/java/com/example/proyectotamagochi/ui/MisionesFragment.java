package com.example.proyectotamagochi.ui;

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
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.BarraStatView;

import java.util.List;

/**
 * Pestaña Misiones: tres diarias que se renuevan al cambiar el día y cinco
 * logros que no se reinician. Cada una muestra descripción, avance, estado y
 * recompensa, y solo se puede reclamar una vez.
 */
public class MisionesFragment extends Fragment implements Refrescable {

    private MotorJuego motor;
    private LinearLayout contenedor;
    private TextView textoInfo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_misiones, container, false);
        motor = MotorJuego.instancia(requireContext());
        contenedor = v.findViewById(R.id.contenedorLista);
        textoInfo = v.findViewById(R.id.textoInfo);
        return v;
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

        int listas = p.getMisiones().totalConRecompensaLista();
        textoInfo.setText("Día de hoy: " + Fechas.diaDeHoy()
                + "   ·   Reclamadas: " + p.getMisiones().totalReclamadas()
                + (listas > 0 ? "\n¡Tienes " + listas + " recompensa(s) por reclamar!" : ""));

        contenedor.removeAllViews();

        agregarTitulo("Diarias (se renuevan cada día)");
        pintar(p.getMisiones().porTipo(Mision.Tipo.DIARIA));

        agregarTitulo("Logros (permanentes)");
        pintar(p.getMisiones().porTipo(Mision.Tipo.LOGRO));
    }

    private void pintar(List<Mision> misiones) {
        for (Mision m : misiones) {
            View fila = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_mision, contenedor, false);

            ((TextView) fila.findViewById(R.id.titulo)).setText(m.getTitulo());
            ((TextView) fila.findViewById(R.id.descripcion)).setText(m.getDescripcion());
            ((TextView) fila.findViewById(R.id.avance)).setText(m.textoAvance());
            ((TextView) fila.findViewById(R.id.recompensa)).setText(
                    "+" + m.getRecompensaMonedas() + " monedas   +"
                    + m.getRecompensaXp() + " XP");

            BarraStatView barra = fila.findViewById(R.id.barra);
            barra.setColor(m.getTipo() == Mision.Tipo.DIARIA ? 0xFF2BE0D0 : 0xFF8B5CF6);
            barra.setAvisaCritico(false);
            barra.setValor(m.progresoVisible() * 100f / m.getMeta());

            TextView estado = fila.findViewById(R.id.estado);
            AppCompatButton boton = fila.findViewById(R.id.botonReclamar);

            if (m.isReclamada()) {
                estado.setText(R.string.reclamada);
                estado.setTextColor(0xFF4CD964);
                boton.setText(R.string.reclamada);
                boton.setEnabled(false);
                boton.setBackgroundResource(R.drawable.btn_gris);
            } else if (m.estaCompletada()) {
                estado.setText("Completada");
                estado.setTextColor(0xFFFFD23F);
                boton.setText(R.string.reclamar);
                boton.setEnabled(true);
                boton.setBackgroundResource(R.drawable.btn_verde);
                boton.setOnClickListener(x -> {
                    ((HomeActivity) requireActivity())
                            .mostrarResultado(motor.reclamarMision(m.getId()));
                    refrescar();
                });
            } else {
                estado.setText("En curso");
                estado.setTextColor(0xFF6B72A6);
                boton.setText("Pendiente");
                boton.setEnabled(false);
                boton.setBackgroundResource(R.drawable.btn_gris);
            }

            contenedor.addView(fila);
        }
    }

    private void agregarTitulo(String texto) {
        TextView t = new TextView(requireContext());
        t.setText(texto);
        t.setAllCaps(true);
        t.setTextSize(12f);
        t.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        t.setTextColor(0xFF2BE0D0);
        float d = getResources().getDisplayMetrics().density;
        t.setPadding(0, (int) (14 * d), 0, (int) (2 * d));
        contenedor.addView(t);
    }
}
