package com.example.proyectotamagochi.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.proyectotamagochi.R;
import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.datos.Repositorio;
import com.example.proyectotamagochi.modelo.Cuenta;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.motor.MotorJuego;
import com.example.proyectotamagochi.arte.EscenaView;

/**
 * Inicio de sesión local. Sirve para entrar y para crear cuenta; el mismo
 * formulario cambia de modo con el botón de abajo.
 *
 * <p>La contraseña se guarda solo como hash con sal (ver {@code Seguridad}).
 */
public class LoginActivity extends AppCompatActivity {

    private static final int MIN_USUARIO = 3;
    private static final int MIN_CONTRASENA = 4;

    private EditText campoUsuario;
    private EditText campoContrasena;
    private TextView textoError;
    private TextView tituloFormulario;
    private AppCompatButton botonPrincipal;
    private AppCompatButton botonCambiarModo;

    private boolean modoRegistro;
    private Repositorio repo;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        com.example.proyectotamagochi.vista.Pantalla.ajustarBordes(this);

        repo = Repositorio.instancia(this);
        prefs = new Prefs(this);

        campoUsuario = findViewById(R.id.campoUsuario);
        campoContrasena = findViewById(R.id.campoContrasena);
        textoError = findViewById(R.id.textoError);
        tituloFormulario = findViewById(R.id.tituloFormulario);
        botonPrincipal = findViewById(R.id.botonPrincipal);
        botonCambiarModo = findViewById(R.id.botonCambiarModo);

        EscenaView escena = findViewById(R.id.escenaLogin);
        escena.setFondo(EscenaView.Fondo.PATIO);
        escena.configurarAspecto(Personaje.SPINELLI, 1, RutaEvolucion.NINGUNA, EstadoAnimo.FELIZ);

        // Si no hay ninguna cuenta todavía, arrancamos directo en modo registro.
        modoRegistro = repo.contarCuentas() == 0;
        aplicarModo();

        botonPrincipal.setOnClickListener(v -> enviar());
        botonCambiarModo.setOnClickListener(v -> {
            modoRegistro = !modoRegistro;
            ocultarError();
            aplicarModo();
        });

        String recordado = prefs.getUsuario();
        if (!TextUtils.isEmpty(recordado)) {
            campoUsuario.setText(recordado);
        }
    }

    private void aplicarModo() {
        if (modoRegistro) {
            tituloFormulario.setText("Crear cuenta");
            botonPrincipal.setText(R.string.crear_cuenta);
            botonCambiarModo.setText("Ya tengo cuenta, quiero entrar");
        } else {
            tituloFormulario.setText("Iniciar sesión");
            botonPrincipal.setText(R.string.entrar);
            botonCambiarModo.setText("Crear una cuenta nueva");
        }
    }

    private void enviar() {
        ocultarError();
        String usuario = campoUsuario.getText().toString().trim();
        String contrasena = campoContrasena.getText().toString();

        if (usuario.length() < MIN_USUARIO) {
            mostrarError("El usuario necesita al menos " + MIN_USUARIO + " caracteres.");
            return;
        }
        if (!usuario.matches("[A-Za-z0-9_.\\-]+")) {
            mostrarError("Usa solo letras, números, punto, guion o guion bajo.");
            return;
        }
        if (contrasena.length() < MIN_CONTRASENA) {
            mostrarError("La contraseña necesita al menos " + MIN_CONTRASENA + " caracteres.");
            return;
        }

        if (modoRegistro) {
            Cuenta cuenta = repo.crearCuenta(usuario, contrasena);
            if (cuenta == null) {
                mostrarError("Ese usuario ya existe. Prueba con otro o inicia sesión.");
                return;
            }
            entrarCon(cuenta);
        } else {
            Cuenta cuenta = repo.autenticar(usuario, contrasena);
            if (cuenta == null) {
                mostrarError("Usuario o contraseña incorrectos.");
                return;
            }
            entrarCon(cuenta);
        }
    }

    private void entrarCon(Cuenta cuenta) {
        prefs.iniciarSesion(cuenta.getId(), cuenta.getUsuario());
        MotorJuego motor = MotorJuego.instancia(this);

        Intent destino = motor.cargarDeSesion()
                ? new Intent(this, HomeActivity.class)
                : new Intent(this, SeleccionPersonajeActivity.class);

        destino.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(destino);
        finish();
    }

    private void mostrarError(String mensaje) {
        textoError.setText(mensaje);
        textoError.setVisibility(View.VISIBLE);
    }

    private void ocultarError() {
        textoError.setVisibility(View.GONE);
    }
}
