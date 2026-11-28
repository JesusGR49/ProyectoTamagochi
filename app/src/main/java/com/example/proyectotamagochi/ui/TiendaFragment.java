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
import com.example.proyectotamagochi.modelo.Articulo;
import com.example.proyectotamagochi.modelo.Catalogo;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.TipoArticulo;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.SpriteObjetos;
import com.example.proyectotamagochi.vista.SpriteView;

import java.util.ArrayList;
import java.util.List;

/**
 * Pestaña Tienda: compra con saldo persistente y el inventario con cantidades,
 * uso de consumibles y equipamiento de decoraciones.
 */
public class TiendaFragment extends Fragment implements Refrescable {

    private MotorJuego motor;

    private LinearLayout contenedor;
    private TextView textoInfo;
    private AppCompatButton botonTienda;
    private AppCompatButton botonInventario;

    private boolean viendoTienda = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tienda, container, false);
        motor = MotorJuego.instancia(requireContext());

        contenedor = v.findViewById(R.id.contenedorLista);
        textoInfo = v.findViewById(R.id.textoInfo);
        botonTienda = v.findViewById(R.id.botonTienda);
        botonInventario = v.findViewById(R.id.botonInventario);

        botonTienda.setOnClickListener(x -> { viendoTienda = true; refrescar(); });
        botonInventario.setOnClickListener(x -> { viendoTienda = false; refrescar(); });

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

        botonTienda.setBackgroundResource(
                viendoTienda ? R.drawable.btn_naranja : R.drawable.btn_gris);
        botonInventario.setBackgroundResource(
                viendoTienda ? R.drawable.btn_gris : R.drawable.btn_naranja);

        contenedor.removeAllViews();

        if (viendoTienda) {
            textoInfo.setText("Tienes " + p.getMonedas() + " monedas. "
                    + Catalogo.todos().size() + " artículos en total: "
                    + Catalogo.porTipo(TipoArticulo.ALIMENTO).size() + " alimentos, "
                    + Catalogo.porTipo(TipoArticulo.CUIDADO).size() + " de cuidado, "
                    + Catalogo.totalDecoraciones() + " decoraciones y "
                    + Catalogo.totalAccesorios() + " accesorios.");
            pintarTienda(p);
        } else {
            textoInfo.setText("Consumibles en mochila: " + p.getInventario().totalConsumibles()
                    + "   ·   Decoraciones: " + p.getInventario().decoracionesPoseidas()
                    + " de " + Catalogo.totalDecoraciones()
                    + "   ·   Equipadas: " + p.getInventario().slotsOcupados() + " de 3"
                    + "\nAccesorios: " + p.getInventario().accesoriosPoseidos()
                    + " de " + Catalogo.totalAccesorios()
                    + "   ·   Puestos: " + p.getInventario().accesoriosPuestos() + " de 3");
            pintarInventario(p);
        }
    }

    // ==================================================================
    //  Tienda
    // ==================================================================

    private void pintarTienda(Partida p) {
        agregarTitulo("Alimentos");
        for (Articulo a : Catalogo.porTipo(TipoArticulo.ALIMENTO)) filaTienda(p, a);

        agregarTitulo("Artículos de cuidado");
        for (Articulo a : Catalogo.porTipo(TipoArticulo.CUIDADO)) filaTienda(p, a);

        agregarTitulo("Decoraciones");
        for (Articulo a : Catalogo.porTipo(TipoArticulo.DECORACION)) filaTienda(p, a);

        agregarTitulo("Accesorios");
        for (Articulo a : Catalogo.porTipo(TipoArticulo.ACCESORIO)) filaTienda(p, a);
    }

    private void filaTienda(Partida p, Articulo a) {
        View fila = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_articulo, contenedor, false);

        boolean bloqueadoPorNivel = p.getNivel() < a.getNivelRequerido();
        // Decoraciones y accesorios se compran una sola vez.
        boolean yaTieneDeco = !a.esConsumible() && p.getInventario().tiene(a.getId());
        boolean sinSaldo = !p.puedePagar(a.getPrecio());

        SpriteView sprite = fila.findViewById(R.id.sprite);
        sprite.setSprite(bloqueadoPorNivel
                ? SpriteObjetos.candado() : SpriteObjetos.icono(a.getId()));

        ((TextView) fila.findViewById(R.id.nombre)).setText(a.getNombre());
        ((TextView) fila.findViewById(R.id.descripcion)).setText(a.getDescripcion());
        ((TextView) fila.findViewById(R.id.efectos)).setText(a.resumenEfectos());

        TextView derecha = fila.findViewById(R.id.textoDerecha);
        AppCompatButton boton = fila.findViewById(R.id.boton);

        if (bloqueadoPorNivel) {
            derecha.setText("Nv." + a.getNivelRequerido());
            boton.setText("Cerrado");
            boton.setEnabled(false);
        } else if (yaTieneDeco) {
            derecha.setText(a.getPrecio() + "");
            boton.setText("Comprado");
            boton.setEnabled(false);
        } else {
            derecha.setText(String.valueOf(a.getPrecio()));
            boton.setText(R.string.comprar);
            boton.setEnabled(!sinSaldo);
            boton.setBackgroundResource(
                    sinSaldo ? R.drawable.btn_gris : R.drawable.btn_verde);
            boton.setOnClickListener(x -> {
                ((HomeActivity) requireActivity()).mostrarResultado(motor.comprar(a.getId()));
                refrescar();
            });
        }

        contenedor.addView(fila);
    }

    // ==================================================================
    //  Inventario
    // ==================================================================

    private void pintarInventario(Partida p) {
        List<Articulo> consumibles = new ArrayList<>();
        consumibles.addAll(p.getInventario().poseidosDeTipo(TipoArticulo.ALIMENTO));
        consumibles.addAll(p.getInventario().poseidosDeTipo(TipoArticulo.CUIDADO));

        agregarTitulo("Consumibles");
        if (consumibles.isEmpty()) {
            agregarAviso("No te queda nada. Compra comida y medicina en la tienda.");
        } else {
            for (Articulo a : consumibles) filaInventario(p, a);
        }

        agregarTitulo("Decoraciones");
        List<Articulo> decos = p.getInventario().poseidosDeTipo(TipoArticulo.DECORACION);
        if (decos.isEmpty()) {
            agregarAviso("Todavía no tienes decoraciones. Se equipan en la pestaña Hogar.");
        } else {
            for (Articulo a : decos) filaInventario(p, a);
        }

        agregarTitulo("Accesorios");
        List<Articulo> accesorios = p.getInventario().poseidosDeTipo(TipoArticulo.ACCESORIO);
        if (accesorios.isEmpty()) {
            agregarAviso("Todavía no tienes accesorios. Al ponérselos se le ven de verdad.");
        } else {
            for (Articulo a : accesorios) filaInventario(p, a);
        }
    }

    private void filaInventario(Partida p, Articulo a) {
        View fila = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_articulo, contenedor, false);

        ((SpriteView) fila.findViewById(R.id.sprite)).setSprite(SpriteObjetos.icono(a.getId()));
        ((TextView) fila.findViewById(R.id.nombre)).setText(a.getNombre());
        ((TextView) fila.findViewById(R.id.descripcion)).setText(a.getDescripcion());
        ((TextView) fila.findViewById(R.id.efectos)).setText(a.resumenEfectos());

        TextView derecha = fila.findViewById(R.id.textoDerecha);
        AppCompatButton boton = fila.findViewById(R.id.boton);

        if (a.getTipo() == TipoArticulo.ACCESORIO) {
            boolean puesto = p.getInventario().accesorioEstaPuesto(a.getId());
            derecha.setText(a.getSlotAccesorio().getEtiqueta());
            if (puesto) {
                boton.setText("Quitar");
                boton.setBackgroundResource(R.drawable.btn_gris);
                boton.setOnClickListener(x -> {
                    ((HomeActivity) requireActivity())
                            .mostrarResultado(motor.retirarAccesorio(a.getSlotAccesorio()));
                    refrescar();
                });
            } else {
                boton.setText("Poner");
                boton.setBackgroundResource(R.drawable.btn_magenta);
                boton.setOnClickListener(x -> {
                    ((HomeActivity) requireActivity())
                            .mostrarResultado(motor.equiparAccesorio(a.getId()));
                    refrescar();
                });
            }
        } else if (a.getTipo() == TipoArticulo.DECORACION) {
            boolean equipada = p.getInventario().estaEquipado(a.getId());
            derecha.setText(a.getSlot().getEtiqueta());
            if (equipada) {
                boton.setText(R.string.retirar);
                boton.setBackgroundResource(R.drawable.btn_gris);
                boton.setOnClickListener(x -> {
                    ((HomeActivity) requireActivity())
                            .mostrarResultado(motor.retirar(a.getSlot()));
                    refrescar();
                });
            } else {
                boton.setText(R.string.equipar);
                boton.setBackgroundResource(R.drawable.btn_turquesa);
                boton.setOnClickListener(x -> {
                    ((HomeActivity) requireActivity())
                            .mostrarResultado(motor.equipar(a.getId()));
                    refrescar();
                });
            }
        } else {
            derecha.setText("x" + p.getInventario().cantidad(a.getId()));
            boton.setText(R.string.usar);
            boton.setBackgroundResource(R.drawable.btn_amarillo);
            boton.setOnClickListener(x -> {
                ((HomeActivity) requireActivity())
                        .mostrarResultado(motor.usarConsumible(a.getId()));
                refrescar();
            });
        }

        contenedor.addView(fila);
    }

    // ==================================================================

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

    private void agregarAviso(String texto) {
        TextView t = new TextView(requireContext());
        t.setText(texto);
        t.setTextSize(12f);
        t.setTypeface(android.graphics.Typeface.MONOSPACE);
        t.setTextColor(0xFF6B72A6);
        contenedor.addView(t);
    }
}
