package com.example.proyectotamagochi.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.Articulo;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.modelo.TipoAccion;
import com.example.proyectotamagochi.modelo.TipoArticulo;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.arte.EscenaView;
import com.example.proyectotamagochi.vista.FilaStatView;

import java.util.ArrayList;
import java.util.List;

/**
 * Pestaña Cuidar: las seis acciones con sus validaciones, el mensaje del
 * resultado y los indicadores para ver el efecto en el momento.
 */
public class CuidadosFragment extends Fragment implements Refrescable {

    private MotorJuego motor;

    private EscenaView escena;
    private TextView textoEstado;
    private TextView textoMensaje;
    private TextView textoResultado;
    private TextView textoCostos;
    private LinearLayout contenedorStats;

    private AppCompatButton botonAlimentar;
    private AppCompatButton botonJugar;
    private AppCompatButton botonDormir;
    private AppCompatButton botonBanar;
    private AppCompatButton botonCurar;
    private AppCompatButton botonEntrenar;

    private final List<FilaStatView> filas = new ArrayList<>();
    private EstadoAnimo estadoPintado;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_cuidados, container, false);
        motor = MotorJuego.instancia(requireContext());

        escena = v.findViewById(R.id.escena);
        textoEstado = v.findViewById(R.id.textoEstado);
        textoMensaje = v.findViewById(R.id.textoMensaje);
        textoResultado = v.findViewById(R.id.textoResultado);
        textoCostos = v.findViewById(R.id.textoCostos);
        contenedorStats = v.findViewById(R.id.contenedorStats);

        botonAlimentar = v.findViewById(R.id.botonAlimentar);
        botonJugar = v.findViewById(R.id.botonJugar);
        botonDormir = v.findViewById(R.id.botonDormir);
        botonBanar = v.findViewById(R.id.botonBanar);
        botonCurar = v.findViewById(R.id.botonCurar);
        botonEntrenar = v.findViewById(R.id.botonEntrenar);

        for (Indicador ind : Indicador.BIENESTAR) {
            FilaStatView fila = new FilaStatView(requireContext());
            fila.vincular(ind);
            contenedorStats.addView(fila);
            filas.add(fila);
        }
        FilaStatView fuerza = new FilaStatView(requireContext());
        fuerza.vincular(Indicador.FUERZA, motor.etiquetaFuerza());
        contenedorStats.addView(fuerza);
        filas.add(fuerza);

        FilaStatView furia = new FilaStatView(requireContext());
        furia.vincular(Indicador.FURIA, motor.etiquetaFuria());
        contenedorStats.addView(furia);
        filas.add(furia);

        botonAlimentar.setOnClickListener(x -> elegirConsumible(TipoArticulo.ALIMENTO));
        botonCurar.setOnClickListener(x -> elegirConsumible(TipoArticulo.CUIDADO));
        botonJugar.setOnClickListener(x -> correr(motor.jugar()));
        botonBanar.setOnClickListener(x -> correr(motor.banar()));
        botonEntrenar.setOnClickListener(x -> correr(motor.entrenar()));
        botonDormir.setOnClickListener(x -> {
            Partida p = motor.getPartida();
            if (p == null) return;
            correr(p.isDurmiendo() ? motor.despertar() : motor.dormir());
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refrescar();
    }

    private void correr(ResultadoAccion r) {
        if (r == null) return;

        StringBuilder sb = new StringBuilder(r.getMensaje());
        String cambios = r.resumenCambios();
        if (!cambios.isEmpty()) sb.append('\n').append(cambios);
        if (r.getXpGanado() > 0) sb.append("\n+").append(r.getXpGanado()).append(" XP");
        textoResultado.setText(sb.toString());

        estadoPintado = null;
        ((HomeActivity) requireActivity()).mostrarResultado(r);
    }

    /** Diálogo con los consumibles que de verdad tiene en el inventario. */
    private void elegirConsumible(TipoArticulo tipo) {
        Partida p = motor.getPartida();
        if (p == null) return;

        List<Articulo> opciones = p.getInventario().poseidosDeTipo(tipo);
        if (opciones.isEmpty()) {
            Toast.makeText(requireContext(),
                    tipo == TipoArticulo.ALIMENTO
                            ? "No te queda comida. Pasa a la tienda."
                            : "No tienes artículos de cuidado. Pasa a la tienda.",
                    Toast.LENGTH_LONG).show();
            com.example.proyectotamagochi.vista.Retro.error(requireContext());
            return;
        }

        String[] nombres = new String[opciones.size()];
        for (int i = 0; i < opciones.size(); i++) {
            Articulo a = opciones.get(i);
            nombres[i] = a.getNombre() + "  x" + p.getInventario().cantidad(a.getId())
                    + "\n" + a.resumenEfectos();
        }

        new AlertDialog.Builder(requireContext(), R.style.DialogoRetro)
                .setTitle(tipo == TipoArticulo.ALIMENTO ? "¿Qué le das de comer?" : "¿Qué le das?")
                .setItems(nombres, (d, which) -> {
                    Articulo a = opciones.get(which);
                    correr(tipo == TipoArticulo.ALIMENTO
                            ? motor.alimentar(a.getId())
                            : motor.curar(a.getId()));
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void refrescar() {
        Partida p = motor.getPartida();
        if (p == null || escena == null) return;

        EstadoAnimo estado = motor.estadoActual();
        escena.configurar(p, estado);
        estadoPintado = estado;

        textoEstado.setText(estado.getEtiqueta());
        textoMensaje.setText(motor.mensajeContextual());

        for (FilaStatView fila : filas) {
            fila.setValor(p.getNecesidades().valor(fila.getIndicador()));
        }

        botonDormir.setText(p.isDurmiendo()
                ? R.string.accion_despertar : R.string.accion_dormir);

        // Mientras duerme solo se puede despertarla.
        boolean despierta = !p.isDurmiendo();
        botonAlimentar.setEnabled(despierta);
        botonJugar.setEnabled(despierta);
        botonBanar.setEnabled(despierta);
        botonCurar.setEnabled(despierta);
        botonEntrenar.setEnabled(despierta);

        textoCostos.setText(
                "Jugar: " + TipoAccion.JUGAR.getCostoEnergia() + " energía (espera 20 s)   ·   "
                + "Bañar: " + TipoAccion.BANAR.getCostoEnergia() + " energía   ·   "
                + "Entrenar: " + p.costoEntrenar() + " energía (espera 20 s)\n"
                + "Alimentar y curar gastan un artículo del inventario."
                + (motor.enModoRudo()
                    ? "\n¡MODO RUDO ACTIVO! Bañar, curar y dormir están bloqueados y todo cuesta 50% más."
                    : ""));
    }
}
