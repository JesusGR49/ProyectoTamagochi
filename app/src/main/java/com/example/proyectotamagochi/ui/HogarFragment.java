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
import com.example.proyectotamagochi.modelo.Catalogo;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.SlotDecoracion;
import com.example.proyectotamagochi.modelo.TipoArticulo;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.FilaStatView;
import com.example.proyectotamagochi.arte.EscenaView;
import com.example.proyectotamagochi.vista.SpriteObjetos;
import com.example.proyectotamagochi.vista.SpriteView;

import java.util.ArrayList;
import java.util.List;

/**
 * Pestaña Hogar: la habitación con la mascota, los cinco indicadores,
 * los dos medidores exclusivos y los controles de decoración.
 */
public class HogarFragment extends Fragment implements Refrescable {

    private MotorJuego motor;

    private EscenaView escena;
    private AppCompatButton botonPatio;
    private AppCompatButton botonCuarto;
    private TextView textoEstado;
    private TextView textoMensaje;
    private TextView textoMecanicas;
    private TextView textoConfort;
    private TextView tituloMecanicas;
    private LinearLayout contenedorStats;
    private LinearLayout contenedorMecanicas;
    private LinearLayout contenedorSlots;
    private LinearLayout contenedorAccesorios;
    private TextView textoAccesorios;

    private final List<FilaStatView> filas = new ArrayList<>();
    private final List<View> vistasSlot = new ArrayList<>();
    private final List<View> vistasAccesorio = new ArrayList<>();

    private EstadoAnimo estadoPintado;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_hogar, container, false);
        motor = MotorJuego.instancia(requireContext());

        escena = v.findViewById(R.id.escena);
        botonPatio = v.findViewById(R.id.botonPatio);
        botonCuarto = v.findViewById(R.id.botonCuarto);
        botonPatio.setOnClickListener(x -> cambiarEscena(EscenaView.Fondo.PATIO));
        botonCuarto.setOnClickListener(x -> cambiarEscena(EscenaView.Fondo.CUARTO));
        textoEstado = v.findViewById(R.id.textoEstado);
        textoMensaje = v.findViewById(R.id.textoMensaje);
        textoMecanicas = v.findViewById(R.id.textoMecanicas);
        textoConfort = v.findViewById(R.id.textoConfort);
        tituloMecanicas = v.findViewById(R.id.tituloMecanicas);
        contenedorStats = v.findViewById(R.id.contenedorStats);
        contenedorMecanicas = v.findViewById(R.id.contenedorMecanicas);
        contenedorSlots = v.findViewById(R.id.contenedorSlots);
        contenedorAccesorios = v.findViewById(R.id.contenedorAccesorios);
        textoAccesorios = v.findViewById(R.id.textoAccesorios);

        construirFilas(inflater);
        return v;
    }

    private void construirFilas(LayoutInflater inflater) {
        for (Indicador ind : Indicador.BIENESTAR) {
            FilaStatView fila = new FilaStatView(requireContext());
            fila.vincular(ind);
            contenedorStats.addView(fila);
            filas.add(fila);
        }

        FilaStatView fuerza = new FilaStatView(requireContext());
        fuerza.vincular(Indicador.FUERZA, motor.etiquetaFuerza());
        contenedorMecanicas.addView(fuerza);
        filas.add(fuerza);

        FilaStatView furia = new FilaStatView(requireContext());
        furia.vincular(Indicador.FURIA, motor.etiquetaFuria());
        contenedorMecanicas.addView(furia);
        filas.add(furia);

        for (SlotDecoracion slot : SlotDecoracion.values()) {
            View fila = inflater.inflate(R.layout.item_slot, contenedorSlots, false);
            ((TextView) fila.findViewById(R.id.slotNombre)).setText(slot.getEtiqueta());

            fila.findViewById(R.id.botonCambiar).setOnClickListener(x -> elegirDecoracion(slot));
            fila.findViewById(R.id.botonQuitar).setOnClickListener(x -> {
                inicio().mostrarResultado(motor.retirar(slot));
                cambiarEscena(EscenaView.Fondo.CUARTO);
                refrescar();
            });

            contenedorSlots.addView(fila);
            vistasSlot.add(fila);
        }

        for (SlotAccesorio slot : SlotAccesorio.values()) {
            View fila = inflater.inflate(R.layout.item_slot, contenedorAccesorios, false);
            ((TextView) fila.findViewById(R.id.slotNombre)).setText(slot.getEtiqueta());

            fila.findViewById(R.id.botonCambiar).setOnClickListener(x -> elegirAccesorio(slot));
            fila.findViewById(R.id.botonQuitar).setOnClickListener(x -> {
                inicio().mostrarResultado(motor.retirarAccesorio(slot));
                refrescar();
            });

            contenedorAccesorios.addView(fila);
            vistasAccesorio.add(fila);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refrescar();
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

        tituloMecanicas.setText("Mecánicas exclusivas de " + p.getPersonaje().getNombre());
        textoMecanicas.setText(
                p.getPersonaje().getNombreMecanicaUno() + ": entrena para subir "
                + motor.etiquetaFuerza() + ". Cada punto da más monedas en minijuegos"
                + " (ahora x" + String.format("%.2f", p.multiplicadorMonedas()) + ").\n"
                + p.getPersonaje().getNombreMecanicaDos() + ": si "
                + motor.etiquetaFuria() + " llega a 80 se bloquean el baño, la medicina"
                + " y el sueño, y todo cuesta 50% más energía.");

        int confort = p.getInventario().confortTotal();
        textoConfort.setText("Confort equipado: " + confort
                + " (frena " + String.format("%.1f", confort * 0.5f)
                + " puntos/hora la caída de Felicidad)");

        textoAccesorios.setText("Lo que trae puesto se le ve en la escena. "
                + p.getInventario().accesoriosPuestos() + " de 3 puestos.");

        SlotAccesorio[] slotsAcc = SlotAccesorio.values();
        for (int i = 0; i < vistasAccesorio.size() && i < slotsAcc.length; i++) {
            View fila = vistasAccesorio.get(i);
            SlotAccesorio slot = slotsAcc[i];
            String id = p.getInventario().accesorioEn(slot);
            Articulo a = Catalogo.porId(id);

            TextView nombre = fila.findViewById(R.id.articuloNombre);
            SpriteView sprite = fila.findViewById(R.id.sprite);
            AppCompatButton quitar = fila.findViewById(R.id.botonQuitar);
            AppCompatButton cambiar = fila.findViewById(R.id.botonCambiar);

            if (a == null) {
                nombre.setText("Como siempre");
                sprite.setSprite(null);
                quitar.setEnabled(false);
                cambiar.setText("Poner");
            } else {
                nombre.setText(a.getNombre());
                sprite.setSprite(SpriteObjetos.icono(a.getId()));
                quitar.setEnabled(true);
                cambiar.setText("Cambiar");
            }
        }

        SlotDecoracion[] slots = SlotDecoracion.values();
        for (int i = 0; i < vistasSlot.size() && i < slots.length; i++) {
            View fila = vistasSlot.get(i);
            SlotDecoracion slot = slots[i];
            String id = p.getInventario().equipadoEn(slot);
            Articulo a = Catalogo.porId(id);

            TextView nombre = fila.findViewById(R.id.articuloNombre);
            SpriteView sprite = fila.findViewById(R.id.sprite);
            AppCompatButton quitar = fila.findViewById(R.id.botonQuitar);
            AppCompatButton cambiar = fila.findViewById(R.id.botonCambiar);

            if (a == null) {
                nombre.setText("Vacío");
                sprite.setSprite(null);
                quitar.setEnabled(false);
                cambiar.setText("Poner");
            } else {
                nombre.setText(a.getNombre());
                sprite.setSprite(SpriteObjetos.icono(a.getId()));
                quitar.setEnabled(true);
                cambiar.setText("Cambiar");
            }
        }
    }

    /** Lista solo las decoraciones de ese slot que el jugador de verdad posee. */
    private void elegirDecoracion(SlotDecoracion slot) {
        Partida p = motor.getPartida();
        if (p == null) return;

        List<Articulo> opciones = new ArrayList<>();
        for (Articulo a : p.getInventario().poseidosDeTipo(TipoArticulo.DECORACION)) {
            if (a.getSlot() == slot) opciones.add(a);
        }

        if (opciones.isEmpty()) {
            Toast.makeText(requireContext(),
                    "No tienes decoraciones de " + slot.getEtiqueta().toLowerCase()
                            + ". Pasa a la tienda.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String[] nombres = new String[opciones.size()];
        for (int i = 0; i < opciones.size(); i++) {
            Articulo a = opciones.get(i);
            nombres[i] = a.getNombre() + "  (Confort +" + a.getConfort() + ")";
        }

        new AlertDialog.Builder(requireContext(), R.style.DialogoRetro)
                .setTitle(slot.getEtiqueta())
                .setItems(nombres, (d, which) -> {
                    inicio().mostrarResultado(motor.equipar(opciones.get(which).getId()));
                    cambiarEscena(EscenaView.Fondo.CUARTO);
                    refrescar();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Alterna entre el patio y el cuarto, y repinta el escenario. */
    private void cambiarEscena(EscenaView.Fondo destino) {
        escena.setFondo(destino);
        escena.refrescarEscenario();
        boolean cuarto = destino == EscenaView.Fondo.CUARTO;
        botonPatio.setBackgroundResource(cuarto ? R.drawable.btn_gris : R.drawable.btn_naranja);
        botonCuarto.setBackgroundResource(cuarto ? R.drawable.btn_naranja : R.drawable.btn_gris);
    }

    /** Lista solo los accesorios de ese slot que el jugador de verdad posee. */
    private void elegirAccesorio(SlotAccesorio slot) {
        Partida p = motor.getPartida();
        if (p == null) return;

        List<Articulo> opciones = new ArrayList<>();
        for (Articulo a : p.getInventario().poseidosDeTipo(TipoArticulo.ACCESORIO)) {
            if (a.getSlotAccesorio() == slot) opciones.add(a);
        }

        if (opciones.isEmpty()) {
            Toast.makeText(requireContext(),
                    "No tienes accesorios de " + slot.getEtiqueta().toLowerCase()
                            + ". Pasa a la tienda.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String[] nombres = new String[opciones.size()];
        for (int i = 0; i < opciones.size(); i++) {
            Articulo a = opciones.get(i);
            nombres[i] = a.getNombre() + "  (Confort +" + a.getConfort() + ")";
        }

        new AlertDialog.Builder(requireContext(), R.style.DialogoRetro)
                .setTitle(slot.getEtiqueta())
                .setItems(nombres, (d, which) -> {
                    inicio().mostrarResultado(motor.equiparAccesorio(opciones.get(which).getId()));
                    refrescar();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private HomeActivity inicio() {
        return (HomeActivity) requireActivity();
    }
}
