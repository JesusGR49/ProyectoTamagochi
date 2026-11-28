package com.example.proyectotamagochi.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.datos.Repositorio;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.vista.FilaStatView;
import com.example.proyectotamagochi.arte.EscenaView;

import java.util.ArrayList;
import java.util.List;

/**
 * Selección de personaje: imagen animada, descripción, rasgo propio,
 * estadísticas iniciales y configuración de arranque (nombre y dificultad).
 */
public class SeleccionPersonajeActivity extends AppCompatActivity {

    private static final float DIF_FACIL = 0.75f;
    private static final float DIF_NORMAL = 1.0f;
    private static final float DIF_RUDA = 1.35f;

    private Personaje elegido = Personaje.SPINELLI;
    private float dificultad = DIF_NORMAL;

    private final List<View> cartas = new ArrayList<>();
    private final List<Personaje> orden = new ArrayList<>();

    private TextView nombreElegido;
    private TextView descripcionElegido;
    private TextView rasgoElegido;
    private TextView mecanicasElegido;
    private TextView textoDificultad;
    private LinearLayout contenedorStats;
    private EditText campoNombre;

    private AppCompatButton botonFacil;
    private AppCompatButton botonNormal;
    private AppCompatButton botonRuda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccion);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        nombreElegido = findViewById(R.id.nombreElegido);
        descripcionElegido = findViewById(R.id.descripcionElegido);
        rasgoElegido = findViewById(R.id.rasgoElegido);
        mecanicasElegido = findViewById(R.id.mecanicasElegido);
        textoDificultad = findViewById(R.id.textoDificultad);
        contenedorStats = findViewById(R.id.contenedorStatsIniciales);
        campoNombre = findViewById(R.id.campoNombre);

        botonFacil = findViewById(R.id.botonFacil);
        botonNormal = findViewById(R.id.botonNormal);
        botonRuda = findViewById(R.id.botonRuda);

        construirFichas();
        construirStats();

        botonFacil.setOnClickListener(v -> elegirDificultad(DIF_FACIL));
        botonNormal.setOnClickListener(v -> elegirDificultad(DIF_NORMAL));
        botonRuda.setOnClickListener(v -> elegirDificultad(DIF_RUDA));

        findViewById(R.id.botonEmpezar).setOnClickListener(v -> empezar());

        elegirPersonaje(Personaje.SPINELLI);
        elegirDificultad(DIF_NORMAL);
    }

    private void construirFichas() {
        LinearLayout contenedor = findViewById(R.id.contenedorPersonajes);
        LayoutInflater inflador = LayoutInflater.from(this);
        float d = getResources().getDisplayMetrics().density;

        Personaje[] disponibles = { Personaje.SPINELLI, Personaje.TJ, Personaje.GRETCHEN };
        for (int i = 0; i < disponibles.length; i++) {
            Personaje p = disponibles[i];
            View carta = inflador.inflate(R.layout.item_personaje, contenedor, false);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < disponibles.length - 1) lp.setMarginEnd((int) (8 * d));
            carta.setLayoutParams(lp);

            EscenaView sprite = carta.findViewById(R.id.sprite);
            sprite.setFondo(EscenaView.Fondo.NINGUNO);
            sprite.setProporcionPersonaje(0.94f);
            sprite.configurarAspecto(p, 1, RutaEvolucion.NINGUNA, EstadoAnimo.NORMAL);

            ((TextView) carta.findViewById(R.id.nombre)).setText(p.getNombre());

            if (p == Personaje.SPINELLI) {
                TextView extra = carta.findViewById(R.id.etiquetaExtra);
                extra.setText("RECOMENDADA");
                extra.setVisibility(View.VISIBLE);
            }

            carta.setOnClickListener(v -> elegirPersonaje(p));

            contenedor.addView(carta);
            cartas.add(carta);
            orden.add(p);
        }
    }

    private void construirStats() {
        for (Indicador ind : Indicador.BIENESTAR) {
            FilaStatView fila = new FilaStatView(this);
            fila.vincular(ind);
            contenedorStats.addView(fila);
        }
    }

    private void elegirPersonaje(Personaje p) {
        elegido = p;

        for (int i = 0; i < cartas.size(); i++) {
            boolean activa = orden.get(i) == p;
            cartas.get(i).setBackgroundResource(
                    activa ? R.drawable.carta_seleccionada : R.drawable.carta_tienda);
        }

        nombreElegido.setText(p.getNombre());
        descripcionElegido.setText(p.getDescripcion());
        rasgoElegido.setText(p.getRasgoNombre() + ": " + p.getRasgoDescripcion());
        mecanicasElegido.setText("1) " + p.getNombreMecanicaUno()
                + " (medidor de " + p.getNombreFuerza() + ")\n"
                + "2) " + p.getNombreMecanicaDos()
                + " (medidor de " + p.getNombreFuria() + ")");

        for (int i = 0; i < contenedorStats.getChildCount(); i++) {
            FilaStatView fila = (FilaStatView) contenedorStats.getChildAt(i);
            fila.setValor(valorInicial(p, fila.getIndicador()));
        }

        if (campoNombre.getText().toString().trim().isEmpty()) {
            campoNombre.setHint(p.getNombre().split(" ")[0]);
        }
    }

    private static float valorInicial(Personaje p, Indicador ind) {
        switch (ind) {
            case ALIMENTACION: return p.getIniAlimentacion();
            case FELICIDAD:    return p.getIniFelicidad();
            case ENERGIA:      return p.getIniEnergia();
            case HIGIENE:      return p.getIniHigiene();
            case SALUD:        return p.getIniSalud();
            default:           return 0f;
        }
    }

    private void elegirDificultad(float valor) {
        dificultad = valor;

        botonFacil.setBackgroundResource(R.drawable.btn_gris);
        botonNormal.setBackgroundResource(R.drawable.btn_gris);
        botonRuda.setBackgroundResource(R.drawable.btn_gris);

        String texto;
        if (valor == DIF_FACIL) {
            botonFacil.setBackgroundResource(R.drawable.btn_verde);
            texto = "Tranqui: las necesidades bajan 25% más despacio. Bueno para probar el juego.";
        } else if (valor == DIF_RUDA) {
            botonRuda.setBackgroundResource(R.drawable.btn_rojo);
            texto = "Ruda: las necesidades bajan 35% más rápido. Hay que entrar varias veces al día.";
        } else {
            botonNormal.setBackgroundResource(R.drawable.btn_naranja);
            texto = "Normal: las tasas documentadas tal cual (Alimentación -8/h, Higiene -6/h, etc.).";
        }
        textoDificultad.setText(texto);
    }

    private void empezar() {
        Prefs prefs = new Prefs(this);
        long cuentaId = prefs.getCuentaId();
        if (cuentaId <= 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String nombre = campoNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            nombre = elegido.getNombre().split(" ")[0];
        }
        if (nombre.length() < 2) {
            Toast.makeText(this, "Ponle un nombre de al menos 2 letras.", Toast.LENGTH_SHORT).show();
            return;
        }

        Partida partida = Repositorio.instancia(this)
                .crearPartida(cuentaId, elegido, nombre, dificultad);

        MotorJuego.instancia(this).setPartida(partida);

        Intent i = new Intent(this, HomeActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
