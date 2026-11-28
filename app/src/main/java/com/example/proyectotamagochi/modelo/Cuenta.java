package com.example.proyectotamagochi.modelo;

/**
 * Cuenta local del jugador. El inicio de sesion es necesario para guardar el
 * avance, pero no necesita internet: todo vive en la base de datos del telefono.
 *
 * <p>La contrasena nunca se guarda en claro: solo su hash SHA-256 con sal.
 */
public class Cuenta {

    private long id = -1;
    private String usuario;
    private String sal;
    private String hash;
    private long creada;

    public Cuenta() { }

    public Cuenta(long id, String usuario, String sal, String hash, long creada) {
        this.id = id;
        this.usuario = usuario;
        this.sal = sal;
        this.hash = hash;
        this.creada = creada;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getSal() { return sal; }
    public void setSal(String sal) { this.sal = sal; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

    public long getCreada() { return creada; }
    public void setCreada(long creada) { this.creada = creada; }
}
