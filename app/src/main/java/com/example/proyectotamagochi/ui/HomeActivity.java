package com.example.proyectotamagochi.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Progresion;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.motor.ReglasTiempo;
import com.example.proyectotamagochi.notif.Notificaciones;
import com.example.proyectotamagochi.vista.BarraStatView;
import com.example.proyectotamagochi.vista.Retro;
import com.example.proyectotamagochi.vista.SpriteObjetos;
import com.example.proyectotamagochi.vista.SpriteView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Pantalla principal. Arriba la identidad, el nivel, la experiencia y las
 * monedas; abajo las cinco pestañas; en medio el contenido.
 *
 * <p>Mientras está abierta, un latido cada 5 segundos vuelve a aplicar las
 * reglas de tiempo, así que los indicadores bajan a la vista sin tocar nada.
 */
public class HomeActivity extends AppCompatActivity {

    private static final long LATIDO = 5000L;
    private static final int COD_PERMISO_NOTIF = 77;

    private MotorJuego motor;

    private TextView nombreMascota;
    private TextView formaMascota;
    private TextView textoMonedas;
    private TextView textoNivel;
    private TextView textoXp;
    private BarraStatView barraXp;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable latido = new Runnable() {
        @Override public void run() {
            if (motor.hayPartida()) {
                motor.sincronizar();
                refrescar();
            }
            handler.postDelayed(this, LATIDO);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        motor = MotorJuego.instancia(this);
        if (!motor.hayPartida() && !motor.cargarDeSesion()) {
            irAlInicio();
            return;
        }

        setContentView(R.layout.activity_home);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        nombreMascota = findViewById(R.id.nombreMascota);
        formaMascota = findViewById(R.id.formaMascota);
        textoMonedas = findViewById(R.id.textoMonedas);
        textoNivel = findViewById(R.id.textoNivel);
        textoXp = findViewById(R.id.textoXp);
        barraXp = findViewById(R.id.barraXp);
        barraXp.setColor(0xFFFFD23F);
        barraXp.setAvisaCritico(false);

        SpriteView moneda = findViewById(R.id.spriteMoneda);
        moneda.setSprite(SpriteObjetos.moneda());

        findViewById(R.id.botonProgreso).setOnClickListener(v ->
                startActivity(new Intent(this, ProgresoActivity.class)));
        findViewById(R.id.botonAjustes).setOnClickListener(v ->
                startActivity(new Intent(this, ConfiguracionActivity.class)));

        BottomNavigationView nav = findViewById(R.id.navInferior);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.nav_cuidados)      f = new CuidadosFragment();
            else if (id == R.id.nav_juegos)   f = new JuegosFragment();
            else if (id == R.id.nav_tienda)   f = new TiendaFragment();
            else if (id == R.id.nav_misiones) f = new MisionesFragment();
            else                              f = new HogarFragment();
            mostrar(f);
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_hogar);
        }

        Notificaciones.crearCanales(this);
        pedirPermisoNotificaciones();
        Notificaciones.programarRevisionCuidados(this);
    }

    private void mostrar(Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.contenedor, f)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!motor.hayPartida()) {
            irAlInicio();
            return;
        }

        // Caso obligatorio: al volver se aplica el tiempo transcurrido sin tocar nada.
        ReglasTiempo.Resumen r = motor.sincronizar();
        refrescar();

        if (r.horas >= 0.05f) {
            StringBuilder sb = new StringBuilder();
            sb.append("Pasaron ").append(Fechas.duracionCorta((long) (r.horas * 3600000L)));
            String cambios = r.resumenTexto();
            if (!cambios.isEmpty()) sb.append('\n').append(cambios);
            if (r.topeAplicado) {
                sb.append("\n(Se aplicó el tope de ")
                  .append((int) ReglasTiempo.MAX_HORAS_OFFLINE).append(" h)");
            }
            if (r.desperto) sb.append("\n¡Ya despertó!");
            Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();
        }

        handler.removeCallbacks(latido);
        handler.postDelayed(latido, LATIDO);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(latido);
        if (motor.hayPartida()) motor.guardar();
        super.onPause();
    }

    /** Vuelve a pintar la cabecera y la pestaña visible. */
    public void refrescar() {
        Partida p = motor.getPartida();
        if (p == null || nombreMascota == null) return;

        nombreMascota.setText(p.getNombreMascota());
        formaMascota.setText(p.nombreForma());
        textoMonedas.setText(String.valueOf(p.getMonedas()));
        textoNivel.setText("NIVEL " + p.getNivel());

        barraXp.setValor(Progresion.fraccionNivel(p.getXp()) * 100f);
        int sig = Progresion.xpInicioSiguiente(p.getNivel());
        if (sig < 0) {
            textoXp.setText("MAX");
        } else {
            textoXp.setText(Progresion.xpEnNivel(p.getXp()) + "/" + Progresion.xpDelNivel(p.getXp()));
        }

        Fragment actual = getSupportFragmentManager().findFragmentById(R.id.contenedor);
        if (actual instanceof Refrescable && actual.isAdded()) {
            ((Refrescable) actual).refrescar();
        }
    }

    /** Muestra el resultado de una acción con mensaje, sonido y vibración. */
    public void mostrarResultado(ResultadoAccion r) {
        if (r == null) return;

        StringBuilder sb = new StringBuilder(r.getMensaje());
        String cambios = r.resumenCambios();
        if (!cambios.isEmpty()) sb.append('\n').append(cambios);
        if (r.getXpGanado() > 0) sb.append("\n+").append(r.getXpGanado()).append(" XP");
        if (r.getMonedasGanadas() > 0) {
            sb.append("   +").append(r.getMonedasGanadas()).append(" monedas");
        }
        if (r.subioNivel()) {
            sb.append("\n¡NIVEL ").append(r.getNivelNuevo()).append("! Desbloqueaste: ")
              .append(Progresion.desbloqueoDe(r.getNivelNuevo()));
        }
        for (Mision m : r.getMisionesCompletadas()) {
            sb.append("\nMisión lista: ").append(m.getTitulo()).append(" (ve a reclamarla)");
        }

        Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();

        if (r.isExito()) {
            if (r.subioNivel() || !r.getMisionesCompletadas().isEmpty()) Retro.premio(this);
            else Retro.exito(this);
        } else {
            Retro.error(this);
        }

        refrescar();
    }

    private void irAlInicio() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (motor.getPrefs().isPermisoPedido()) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;

        motor.getPrefs().setPermisoPedido(true);
        ActivityCompat.requestPermissions(this,
                new String[]{ Manifest.permission.POST_NOTIFICATIONS }, COD_PERMISO_NOTIF);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == COD_PERMISO_NOTIF && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Notificaciones.programarRevisionCuidados(this);
        }
    }
}
