package com.example.proyectotamagochi.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.datos.Repositorio;
import com.example.proyectotamagochi.datos.SembradorDemo;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.motor.ReglasTiempo;
import com.example.proyectotamagochi.notif.Notificaciones;

/**
 * Configuración: sonido, notificaciones, datos de la cuenta, reinicio de
 * partida con doble confirmación y las reglas de deterioro a la vista.
 */
public class ConfiguracionActivity extends AppCompatActivity {

    private MotorJuego motor;
    private Prefs prefs;

    private SwitchCompat switchSonido;
    private SwitchCompat switchNotificaciones;
    private TextView textoEstadoNotifs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracion);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        motor = MotorJuego.instancia(this);
        prefs = new Prefs(this);

        switchSonido = findViewById(R.id.switchSonido);
        switchNotificaciones = findViewById(R.id.switchNotificaciones);
        textoEstadoNotifs = findViewById(R.id.textoEstadoNotifs);

        switchSonido.setChecked(prefs.isSonido());
        switchSonido.setOnCheckedChangeListener((b, valor) -> {
            prefs.setSonido(valor);
            if (valor) com.example.proyectotamagochi.vista.Retro.exito(this);
        });

        switchNotificaciones.setChecked(prefs.isNotificaciones());
        switchNotificaciones.setOnCheckedChangeListener((b, valor) -> {
            prefs.setNotificaciones(valor);
            if (valor) {
                Notificaciones.programarRevisionCuidados(this);
            } else {
                Notificaciones.cancelarRevisionCuidados(this);
                Notificaciones.cancelarFinDescanso(this);
            }
            pintarEstadoNotifs();
        });

        ((TextView) findViewById(R.id.textoDemo)).setText(SembradorDemo.listaUsuarios());
        findViewById(R.id.botonDemo).setOnClickListener(v -> confirmarDemo());

        findViewById(R.id.botonCerrarSesion).setOnClickListener(v -> confirmarCerrarSesion());
        findViewById(R.id.botonReiniciar).setOnClickListener(v -> confirmarReinicio());
        findViewById(R.id.botonVolver).setOnClickListener(v -> finish());

        ((TextView) findViewById(R.id.textoReglas)).setText(
                "Por hora, con dificultad normal y despierta:\n"
                + "  Alimentación   -8.0\n"
                + "  Higiene        -6.0\n"
                + "  Felicidad      -5.0  (menos 0.5 por punto de Confort)\n"
                + "  Energía        -3.0  (dormida: +18.0)\n"
                + "  Salud          -5.0 si Alim<20, Higi<20 o Feli<15\n"
                + "                 +3.0 si los cinco pasan de 60\n"
                + "  Furia          +4.0 si Feli<30; -3.0 si Feli>70; -1.0 normal\n"
                + "Dormida: Alimentación, Higiene y Felicidad bajan a la mitad.\n"
                + "Tope sin jugar: " + (int) ReglasTiempo.MAX_HORAS_OFFLINE + " horas de deterioro.");

        pintarCuenta();
        pintarEstadoNotifs();
    }

    private void pintarEstadoNotifs() {
        boolean permiso = Notificaciones.permitido(this);
        textoEstadoNotifs.setText(permiso
                ? "Activas: te avisamos si una barra baja de 20 y cuando termine de dormir."
                : "Apagadas o sin permiso del sistema. Actívalas en los ajustes de Android si no llegan.");
    }

    private void pintarCuenta() {
        Partida p = motor.getPartida();
        StringBuilder sb = new StringBuilder();
        sb.append("Usuario: ").append(prefs.getUsuario());
        if (p != null) {
            sb.append('\n').append("Mascota: ").append(p.getNombreMascota())
              .append(" (").append(p.getPersonaje().getNombre()).append(")")
              .append('\n').append("Creada: ").append(Fechas.fechaHora(p.getCreada()))
              .append('\n').append("Última sincronización: ")
              .append(Fechas.fechaHora(p.getUltimaActualizacion()))
              .append('\n').append("Dificultad: x").append(p.getDificultad());
        }
        ((TextView) findViewById(R.id.textoCuenta)).setText(sb.toString());
    }

    /** Genera las cuentas de demostracion, avisando antes de rehacerlas. */
    private void confirmarDemo() {
        new AlertDialog.Builder(this, R.style.DialogoRetro)
                .setTitle("Generar cuentas de demostración")
                .setMessage("Se crearán ocho cuentas (nivel1 … nivel7 y completa) con la "
                        + "contraseña «" + SembradorDemo.CONTRASENA + "».\n\n"
                        + "Si ya existían, su partida se rehace desde cero. "
                        + "Tu cuenta y tu partida no se tocan.")
                .setPositiveButton("Generar", (d, w) -> {
                    SembradorDemo.Resultado r = SembradorDemo.sembrar(this);
                    com.example.proyectotamagochi.vista.Retro.premio(this);
                    new AlertDialog.Builder(this, R.style.DialogoRetro)
                            .setTitle("Listo")
                            .setMessage(r.texto() + ".\n\nCierra sesión y entra con "
                                    + "cualquiera de ellas para enseñarlas.\n\n"
                                    + SembradorDemo.listaUsuarios())
                            .setPositiveButton("Entendido", null)
                            .show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarCerrarSesion() {
        new AlertDialog.Builder(this, R.style.DialogoRetro)
                .setTitle("Cerrar sesión")
                .setMessage("Tu partida queda guardada. Tendrás que volver a entrar con tu usuario y contraseña.")
                .setPositiveButton("Cerrar sesión", (d, w) -> {
                    motor.guardar();
                    motor.soltarPartida();
                    prefs.cerrarSesion();
                    Notificaciones.cancelarRevisionCuidados(this);
                    Notificaciones.cancelarFinDescanso(this);

                    Intent i = new Intent(this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Doble confirmación para que nadie borre su avance por accidente. */
    private void confirmarReinicio() {
        new AlertDialog.Builder(this, R.style.DialogoRetro)
                .setTitle("¿Reiniciar la partida?")
                .setMessage("Se borra todo el avance de esta mascota y no se puede recuperar.")
                .setPositiveButton("Sí, continuar", (d, w) -> segundaConfirmacion())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void segundaConfirmacion() {
        Partida p = motor.getPartida();
        String nombre = p == null ? "tu mascota" : p.getNombreMascota();
        new AlertDialog.Builder(this, R.style.DialogoRetro)
                .setTitle("Última oportunidad")
                .setMessage("Vas a borrar la partida de " + nombre
                        + ". Después tendrás que elegir personaje otra vez.")
                .setPositiveButton("Borrar partida", (d, w) -> {
                    long cuentaId = prefs.getCuentaId();
                    Repositorio.instancia(this).borrarPartida(cuentaId);
                    motor.soltarPartida();
                    Notificaciones.cancelarFinDescanso(this);

                    Intent i = new Intent(this, SeleccionPersonajeActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Mejor no", null)
                .show();
    }
}
