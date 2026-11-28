package com.example.proyectotamagochi.vista;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.proyectotamagochi.modelo.Indicador;

/**
 * Renglon de un indicador: nombre, barra segmentada y el numero exacto.
 * Se arma en codigo para no repetir el mismo bloque XML siete veces.
 */
public class FilaStatView extends LinearLayout {

    private final TextView etiqueta;
    private final TextView numero;
    private final BarraStatView barra;
    private Indicador indicador = Indicador.ALIMENTACION;

    public FilaStatView(Context context) {
        this(context, null);
    }

    public FilaStatView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;

        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(0, (int) (4 * d), 0, (int) (4 * d));

        etiqueta = new TextView(context);
        etiqueta.setTextSize(11f);
        etiqueta.setTypeface(android.graphics.Typeface.MONOSPACE,
                android.graphics.Typeface.BOLD);
        etiqueta.setAllCaps(true);
        etiqueta.setTextColor(0xFFA8AFD8);
        etiqueta.setIncludeFontPadding(false);
        LayoutParams lpEtiqueta = new LayoutParams((int) (86 * d), LayoutParams.WRAP_CONTENT);
        addView(etiqueta, lpEtiqueta);

        barra = new BarraStatView(context);
        LayoutParams lpBarra = new LayoutParams(0, (int) (14 * d), 1f);
        lpBarra.setMarginEnd((int) (8 * d));
        addView(barra, lpBarra);

        numero = new TextView(context);
        numero.setTextSize(12f);
        numero.setTypeface(android.graphics.Typeface.MONOSPACE,
                android.graphics.Typeface.BOLD);
        numero.setTextColor(0xFFF2F4FF);
        numero.setGravity(Gravity.END);
        numero.setIncludeFontPadding(false);
        addView(numero, new LayoutParams((int) (34 * d), LayoutParams.WRAP_CONTENT));
    }

    public void vincular(Indicador ind, String etiquetaPersonalizada) {
        this.indicador = ind;
        etiqueta.setText(etiquetaPersonalizada != null ? etiquetaPersonalizada : ind.getEtiqueta());
        barra.setColor(ind.getColor());
        // Solo los cinco indicadores de bienestar avisan en rojo cuando van bajos.
        // Fuerza baja no es una urgencia, y en Furia lo malo es tenerla alta.
        barra.setAvisaCritico(ind.esBienestar());
    }

    public void vincular(Indicador ind) {
        vincular(ind, null);
    }

    public Indicador getIndicador() { return indicador; }

    public void setValor(float v) {
        barra.setValor(v);
        numero.setText(String.valueOf(Math.round(v)));
    }
}
