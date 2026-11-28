package com.example.proyectotamagochi.motor;

import android.content.Context;

import com.example.proyectotamagochi.datos.Prefs;
import com.example.proyectotamagochi.datos.Repositorio;
import com.example.proyectotamagochi.modelo.Articulo;
import com.example.proyectotamagochi.modelo.Catalogo;
import com.example.proyectotamagochi.modelo.EstadoAnimo;
import com.example.proyectotamagochi.modelo.EventoJuego;
import com.example.proyectotamagochi.modelo.Evolucion;
import com.example.proyectotamagochi.modelo.Fechas;
import com.example.proyectotamagochi.modelo.Indicador;
import com.example.proyectotamagochi.modelo.Mision;
import com.example.proyectotamagochi.modelo.Necesidades;
import com.example.proyectotamagochi.modelo.Partida;
import com.example.proyectotamagochi.modelo.Personaje;
import com.example.proyectotamagochi.modelo.Progresion;
import com.example.proyectotamagochi.modelo.ResultadoAccion;
import com.example.proyectotamagochi.modelo.RutaEvolucion;
import com.example.proyectotamagochi.modelo.SlotAccesorio;
import com.example.proyectotamagochi.modelo.SlotDecoracion;
import com.example.proyectotamagochi.modelo.TipoAccion;
import com.example.proyectotamagochi.modelo.TipoArticulo;
import com.example.proyectotamagochi.notif.Notificaciones;

/**
 * Cerebro del juego. Toda accion pasa por aqui: valida, cambia el estado,
 * reparte experiencia, avanza misiones y guarda.
 *
 * <p>Ninguna pantalla modifica la partida directamente.
 */
public class MotorJuego {

    /** Umbral de Furia a partir del cual entra el modo rudo. */
    public static final float FURIA_BLOQUEO = 80f;

    private static final long ESPERA_JUGAR = 20000L;
    private static final long ESPERA_ENTRENAR = 20000L;
    private static final long INTERVALO_MUESTRA = 60000L;

    private static MotorJuego instancia;

    private final Context app;
    private final Repositorio repo;
    private final Prefs prefs;

    private Partida partida;
    private long ultimaMuestra;

    private MotorJuego(Context contexto) {
        this.app = contexto.getApplicationContext();
        this.repo = Repositorio.instancia(app);
        this.prefs = new Prefs(app);
    }

    public static synchronized MotorJuego instancia(Context contexto) {
        if (instancia == null) instancia = new MotorJuego(contexto);
        return instancia;
    }

    // ==================================================================
    //  Ciclo de vida de la partida
    // ==================================================================

    /** Carga la partida de la cuenta con sesion abierta. */
    public boolean cargarDeSesion() {
        long cuentaId = prefs.getCuentaId();
        if (cuentaId <= 0) {
            partida = null;
            return false;
        }
        partida = repo.cargarPartida(cuentaId);
        ultimaMuestra = System.currentTimeMillis();
        return partida != null;
    }

    public void setPartida(Partida p) {
        this.partida = p;
        ultimaMuestra = System.currentTimeMillis();
    }

    public Partida getPartida() { return partida; }

    public boolean hayPartida() { return partida != null; }

    public void soltarPartida() { partida = null; }

    public Repositorio getRepositorio() { return repo; }

    public Prefs getPrefs() { return prefs; }

    public void guardar() {
        if (partida != null) repo.guardarPartida(partida);
    }

    /**
     * Aplica el tiempo transcurrido, renueva las misiones diarias y guarda.
     * Se llama al abrir la app y en cada latido mientras esta abierta.
     */
    public ReglasTiempo.Resumen sincronizar() {
        ReglasTiempo.Resumen r = new ReglasTiempo.Resumen();
        if (partida == null) return r;

        long ahora = System.currentTimeMillis();
        r = ReglasTiempo.aplicar(partida, ahora);

        // Renovacion de misiones diarias al cambiar el dia.
        String hoy = Fechas.diaDeHoy();
        if (partida.getMisiones().renovarDiarias(hoy)) {
            partida.setUltimoDia(hoy);
        }

        // Muestreo del bienestar para el promedio historico (una vez por minuto).
        if (ahora - ultimaMuestra >= INTERVALO_MUESTRA) {
            partida.muestrearBienestar();
            ultimaMuestra = ahora;
        }

        if (r.desperto) {
            Notificaciones.cancelarFinDescanso(app);
        }

        guardar();
        return r;
    }

    // ==================================================================
    //  Estado y mensajes
    // ==================================================================

    public EstadoAnimo estadoActual() {
        if (partida == null) return EstadoAnimo.NORMAL;
        Necesidades n = partida.getNecesidades();
        if (partida.isDurmiendo()) return EstadoAnimo.DORMIDO;
        if (n.getSalud() < 30f) return EstadoAnimo.ENFERMO;
        if (n.getFuria() >= FURIA_BLOQUEO && !partida.inmuneAlCaracter()) return EstadoAnimo.FURIOSO;
        if (n.getFelicidad() < 30f || n.getAlimentacion() < 25f || n.getHigiene() < 25f) {
            return EstadoAnimo.TRISTE;
        }
        if (n.getFelicidad() >= 75f && n.promedioBienestar() >= 65f) return EstadoAnimo.FELIZ;
        return EstadoAnimo.NORMAL;
    }

    /** Mensaje que explica por qué está así, con el dato concreto que lo causa. */
    public String mensajeContextual() {
        if (partida == null) return "";
        Necesidades n = partida.getNecesidades();
        String nombre = partida.getNombreMascota();
        EstadoAnimo e = estadoActual();

        switch (e) {
            case DORMIDO: {
                long falta = ReglasTiempo.milisParaDespertar(partida);
                return nombre + " está dormida. Le falta " + Fechas.duracionCorta(falta)
                        + " para tener la energía al tope.";
            }
            case ENFERMO:
                return nombre + " se enfermó: la Salud va en " + (int) n.getSalud()
                        + ". Úsale un botiquín o un jarabe.";
            case FURIOSO:
                return "¡" + nombre + " está en modo rudo! Furia en " + (int) n.getFuria()
                        + ": no se deja bañar ni curar. Cálmala con su sándwich de atún,"
                        + " entrenando o ganando un minijuego.";
            case TRISTE: {
                Indicador peor = peorIndicador();
                return nombre + " anda de bajón. Lo que más le urge: "
                        + peor.getEtiqueta() + " en " + (int) n.valor(peor) + ".";
            }
            case FELIZ:
                return "¡" + nombre + " está feliz! Bienestar promedio en "
                        + Math.round(n.promedioBienestar()) + ". Aprovecha para entrenar o jugar.";
            default: {
                Indicador peor = peorIndicador();
                return nombre + " está tranquila. Lo más bajo es "
                        + peor.getEtiqueta() + " en " + (int) n.valor(peor) + ".";
            }
        }
    }

    private Indicador peorIndicador() {
        Necesidades n = partida.getNecesidades();
        Indicador peor = Indicador.ALIMENTACION;
        for (Indicador i : Indicador.BIENESTAR) {
            if (n.valor(i) < n.valor(peor)) peor = i;
        }
        return peor;
    }

    public boolean enModoRudo() {
        return partida != null
                && !partida.inmuneAlCaracter()
                && partida.getNecesidades().getFuria() >= FURIA_BLOQUEO;
    }

    // ==================================================================
    //  Acciones de cuidado
    // ==================================================================

    public ResultadoAccion ejecutar(TipoAccion accion, String idArticulo) {
        switch (accion) {
            case ALIMENTAR: return alimentar(idArticulo);
            case JUGAR:     return jugar();
            case DORMIR:    return dormir();
            case DESPERTAR: return despertar();
            case BANAR:     return banar();
            case CURAR:     return curar(idArticulo);
            case ENTRENAR:  return entrenar();
            default:        return ResultadoAccion.error("Acción desconocida.");
        }
    }

    public ResultadoAccion alimentar(String idArticulo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");

        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.ALIMENTO) {
            return ResultadoAccion.error("Elige un alimento de tu inventario.");
        }
        if (!partida.getInventario().tiene(idArticulo)) {
            return ResultadoAccion.error("Ya no te queda " + a.getNombre() + ". Pasa a la tienda.");
        }
        Necesidades n = partida.getNecesidades();
        if (n.getAlimentacion() >= 98f) {
            return ResultadoAccion.error("Ya está llena, no le cabe otro bocado.");
        }

        partida.getInventario().consumir(idArticulo);

        ResultadoAccion r = ResultadoAccion.ok("Se comió el " + a.getNombre().toLowerCase() + ".");
        aplicarArticulo(r, a);

        partida.setContAlimentar(partida.getContAlimentar() + 1);
        cerrarAccion(r, EventoJuego.ALIMENTAR, 1, 8);
        return r;
    }

    public ResultadoAccion jugar() {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");

        Necesidades n = partida.getNecesidades();
        int costo = costoConModoRudo(TipoAccion.JUGAR.getCostoEnergia());
        if (n.getEnergia() < costo) {
            return ResultadoAccion.error("No le queda energía (necesita " + costo
                    + ", tiene " + (int) n.getEnergia() + "). Ponla a dormir.");
        }
        long espera = ESPERA_JUGAR - (System.currentTimeMillis() - partida.getUltimoJugar());
        if (espera > 0) {
            return ResultadoAccion.error("Acaba de jugar. Espera "
                    + Math.max(1, espera / 1000) + " s.");
        }

        ResultadoAccion r = ResultadoAccion.ok("¡Jugaron un rato y se le fue el mal humor!");
        aplicar(r, Indicador.FELICIDAD, 18);
        aplicar(r, Indicador.ENERGIA, -costo);
        aplicar(r, Indicador.ALIMENTACION, -6);
        aplicar(r, Indicador.HIGIENE, -5);
        aplicar(r, Indicador.FURIA, -12);

        partida.setUltimoJugar(System.currentTimeMillis());
        partida.setContJugar(partida.getContJugar() + 1);
        cerrarAccion(r, EventoJuego.JUGAR, 1, 10);
        return r;
    }

    public ResultadoAccion dormir() {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Ya está dormida.");
        if (partida.getNecesidades().getEnergia() >= 95f) {
            return ResultadoAccion.error("Trae la energía al tope, no tiene sueño.");
        }
        if (enModoRudo()) {
            return ResultadoAccion.error("En modo rudo no se quiere acostar. Cálmala primero.");
        }

        partida.setDurmiendo(true);
        partida.setInicioSueno(System.currentTimeMillis());

        ResultadoAccion r = ResultadoAccion.ok("Se fue a dormir. Recupera 18 de energía por hora.");
        aplicar(r, Indicador.FELICIDAD, 3);

        partida.setContDormir(partida.getContDormir() + 1);
        cerrarAccion(r, EventoJuego.DORMIR, 1, 5);

        // Alerta local 2: fin del descanso.
        Notificaciones.programarFinDescanso(app, ReglasTiempo.milisParaDespertar(partida));
        return r;
    }

    public ResultadoAccion despertar() {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (!partida.isDurmiendo()) return ResultadoAccion.error("No está dormida.");

        float energia = partida.getNecesidades().getEnergia();
        partida.setDurmiendo(false);
        Notificaciones.cancelarFinDescanso(app);

        ResultadoAccion r;
        if (energia < 60f) {
            r = ResultadoAccion.ok("La levantaste a medio sueño y se molestó.");
            aplicar(r, Indicador.FELICIDAD, -8);
            aplicar(r, Indicador.FURIA, 10);
        } else {
            r = ResultadoAccion.ok("Despertó descansada.");
            aplicar(r, Indicador.FELICIDAD, 2);
        }
        cerrarAccion(r, null, 0, 0);
        return r;
    }

    public ResultadoAccion banar() {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");
        if (enModoRudo()) {
            return ResultadoAccion.error("¡Ni lo intentes! En modo rudo no se deja bañar.");
        }
        Necesidades n = partida.getNecesidades();
        int costo = TipoAccion.BANAR.getCostoEnergia();
        if (n.getEnergia() < costo) {
            return ResultadoAccion.error("Le falta energía para el baño (necesita " + costo + ").");
        }
        if (n.getHigiene() >= 98f) {
            return ResultadoAccion.error("Está recién bañada, no hace falta.");
        }

        ResultadoAccion r = ResultadoAccion.ok("Quedó limpia, aunque no le gustó nada.");
        aplicar(r, Indicador.HIGIENE, 50);
        aplicar(r, Indicador.SALUD, 6);
        aplicar(r, Indicador.FELICIDAD, -8);
        aplicar(r, Indicador.ENERGIA, -costo);
        aplicar(r, Indicador.FURIA, 10f * partida.getPersonaje().getFactorFuriaBano());

        partida.setContBanar(partida.getContBanar() + 1);
        cerrarAccion(r, EventoJuego.BANAR, 1, 8);
        return r;
    }

    public ResultadoAccion curar(String idArticulo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");
        if (enModoRudo()) {
            return ResultadoAccion.error("En modo rudo no acepta medicina. Cálmala primero.");
        }

        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.CUIDADO) {
            return ResultadoAccion.error("Elige un artículo de cuidado.");
        }
        if (!partida.getInventario().tiene(idArticulo)) {
            return ResultadoAccion.error("No tienes " + a.getNombre() + " en el inventario.");
        }
        if (partida.getNecesidades().getSalud() >= 95f) {
            return ResultadoAccion.error("Está sana, no gastes medicina.");
        }

        partida.getInventario().consumir(idArticulo);

        ResultadoAccion r = ResultadoAccion.ok("Le diste " + a.getNombre().toLowerCase() + ".");
        aplicarArticulo(r, a);

        partida.setContCurar(partida.getContCurar() + 1);
        cerrarAccion(r, EventoJuego.CURAR, 1, 10);
        return r;
    }

    /** Mecánica propia 1: entrenamiento que sube el medidor de Fuerza. */
    public ResultadoAccion entrenar() {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");

        Necesidades n = partida.getNecesidades();
        int costo = partida.costoEntrenar();
        if (n.getEnergia() < costo) {
            return ResultadoAccion.error("Entrenar cuesta " + costo + " de energía y solo trae "
                    + (int) n.getEnergia() + ".");
        }
        if (n.getAlimentacion() < 15f) {
            return ResultadoAccion.error("Con el estómago vacío no entrena. Dale de comer.");
        }
        long espera = ESPERA_ENTRENAR - (System.currentTimeMillis() - partida.getUltimoEntrenar());
        if (espera > 0) {
            return ResultadoAccion.error("Está recuperando el aire. Espera "
                    + Math.max(1, espera / 1000) + " s.");
        }

        float ganancia = 6f * partida.getPersonaje().getFactorEntrenamiento();

        ResultadoAccion r = ResultadoAccion.ok("¡Entrenamiento de lucha libre completado!");
        aplicar(r, Indicador.FUERZA, ganancia);
        aplicar(r, Indicador.FELICIDAD, 10);
        aplicar(r, Indicador.ENERGIA, -costo);
        aplicar(r, Indicador.ALIMENTACION, -8);
        aplicar(r, Indicador.HIGIENE, -6);
        aplicar(r, Indicador.FURIA, -8);

        partida.setUltimoEntrenar(System.currentTimeMillis());
        partida.setContEntrenar(partida.getContEntrenar() + 1);
        cerrarAccion(r, EventoJuego.ENTRENAR, 1, 15);
        return r;
    }

    // ==================================================================
    //  Tienda, inventario y habitación
    // ==================================================================

    public ResultadoAccion comprar(String idArticulo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null) return ResultadoAccion.error("Ese artículo no existe.");

        if (partida.getNivel() < a.getNivelRequerido()) {
            return ResultadoAccion.error("Se desbloquea en el nivel " + a.getNivelRequerido() + ".");
        }
        if (a.getTipo() == TipoArticulo.DECORACION
                && partida.getInventario().tiene(idArticulo)) {
            return ResultadoAccion.error("Ya tienes esa decoración.");
        }
        if (!partida.puedePagar(a.getPrecio())) {
            return ResultadoAccion.error("Te faltan "
                    + (a.getPrecio() - partida.getMonedas()) + " monedas.");
        }

        partida.sumarMonedas(-a.getPrecio());
        partida.getInventario().agregar(idArticulo, 1);

        ResultadoAccion r = ResultadoAccion.ok("Compraste " + a.getNombre()
                + " por " + a.getPrecio() + " monedas.");
        r.setMonedasGanadas(-a.getPrecio());

        if (a.getTipo() == TipoArticulo.DECORACION) {
            cerrarAccion(r, EventoJuego.COMPRA_DECORACION, 1, 5);
        } else {
            cerrarAccion(r, null, 0, 3);
        }
        return r;
    }

    public ResultadoAccion equipar(String idArticulo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.DECORACION) {
            return ResultadoAccion.error("Eso no se puede poner en la habitación.");
        }
        if (!partida.getInventario().tiene(idArticulo)) {
            return ResultadoAccion.error("No tienes esa decoración. Cómprala primero.");
        }
        if (!partida.getInventario().equipar(idArticulo)) {
            return ResultadoAccion.error("No se pudo equipar.");
        }

        ResultadoAccion r = ResultadoAccion.ok(a.getNombre() + " colocada en "
                + a.getSlot().getEtiqueta().toLowerCase() + ".");
        aplicar(r, Indicador.FELICIDAD, 2);
        cerrarAccion(r, EventoJuego.EQUIPAR_DECORACION, 1, 2);
        return r;
    }

    public ResultadoAccion retirar(SlotDecoracion slot) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (slot == null || partida.getInventario().equipadoEn(slot) == null) {
            return ResultadoAccion.error("Ese lugar ya está vacío.");
        }
        partida.getInventario().retirar(slot);
        ResultadoAccion r = ResultadoAccion.ok("Quitaste la decoración de "
                + slot.getEtiqueta().toLowerCase() + ".");
        cerrarAccion(r, null, 0, 0);
        return r;
    }

    /** Le pone un accesorio a la mascota. */
    public ResultadoAccion equiparAccesorio(String idArticulo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null || a.getTipo() != TipoArticulo.ACCESORIO) {
            return ResultadoAccion.error("Eso no se puede poner.");
        }
        if (!partida.getInventario().tiene(idArticulo)) {
            return ResultadoAccion.error("No tienes ese accesorio. Cómpralo primero.");
        }
        if (!partida.getInventario().equiparAccesorio(idArticulo)) {
            return ResultadoAccion.error("No se pudo poner el accesorio.");
        }

        ResultadoAccion r = ResultadoAccion.ok("¡" + partida.getNombreMascota()
                + " se puso " + a.getNombre().toLowerCase() + "!");
        aplicar(r, Indicador.FELICIDAD, 4);
        cerrarAccion(r, null, 0, 2);
        return r;
    }

    public ResultadoAccion retirarAccesorio(SlotAccesorio slot) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (slot == null || partida.getInventario().accesorioEn(slot) == null) {
            return ResultadoAccion.error("No trae nada puesto ahí.");
        }
        partida.getInventario().retirarAccesorio(slot);
        ResultadoAccion r = ResultadoAccion.ok("Se quitó el accesorio de "
                + slot.getEtiqueta().toLowerCase() + ".");
        cerrarAccion(r, null, 0, 0);
        return r;
    }

    /** Usa un consumible desde el inventario: decide solo si alimenta o cura. */
    public ResultadoAccion usarConsumible(String idArticulo) {
        Articulo a = Catalogo.porId(idArticulo);
        if (a == null) return ResultadoAccion.error("Ese artículo no existe.");
        if (a.getTipo() == TipoArticulo.ALIMENTO) return alimentar(idArticulo);
        if (a.getTipo() == TipoArticulo.CUIDADO) return curar(idArticulo);
        if (a.getTipo() == TipoArticulo.ACCESORIO) return equiparAccesorio(idArticulo);
        return equipar(idArticulo);
    }

    // ==================================================================
    //  Misiones
    // ==================================================================

    public ResultadoAccion reclamarMision(String idMision) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        Mision m = partida.getMisiones().porId(idMision);
        if (m == null) return ResultadoAccion.error("Esa misión no existe.");
        if (!m.estaCompletada()) {
            return ResultadoAccion.error("Todavía no la terminas: " + m.textoAvance() + ".");
        }
        if (m.isReclamada()) {
            return ResultadoAccion.error("Ya reclamaste esa recompensa.");
        }

        m.setReclamada(true);
        partida.sumarMonedas(m.getRecompensaMonedas());

        ResultadoAccion r = ResultadoAccion.ok("¡Misión cumplida: " + m.getTitulo() + "!");
        r.setMonedasGanadas(m.getRecompensaMonedas());
        cerrarAccion(r, null, 0, m.getRecompensaXp());
        return r;
    }

    // ==================================================================
    //  Minijuegos
    // ==================================================================

    /** Valida si se puede entrar a un minijuego y cobra la energía. */
    public ResultadoAccion entrarMinijuego(int costoEnergia, int nivelMinimo) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");
        if (partida.isDurmiendo()) return ResultadoAccion.error("Está dormida. Despiértala primero.");
        if (partida.getNivel() < nivelMinimo) {
            return ResultadoAccion.error("Este minijuego se desbloquea en el nivel " + nivelMinimo + ".");
        }
        Necesidades n = partida.getNecesidades();
        if (n.getEnergia() < costoEnergia) {
            return ResultadoAccion.error("Necesita " + costoEnergia + " de energía y trae "
                    + (int) n.getEnergia() + ".");
        }
        if (n.getSalud() < 20f) {
            return ResultadoAccion.error("Está muy enferma para jugar. Cúrala primero.");
        }

        ResultadoAccion r = ResultadoAccion.ok("¡A jugar!");
        aplicar(r, Indicador.ENERGIA, -costoEnergia);
        aplicar(r, Indicador.HIGIENE, -3);
        guardar();
        return r;
    }

    /**
     * Cierra un minijuego: guarda récord, reparte premio proporcional y avanza misiones.
     *
     * @param monedasBase premio en monedas antes de los multiplicadores
     * @param xpBase      experiencia antes de los multiplicadores
     */
    public ResultadoAccion terminarMinijuego(String claveJuego, boolean gano,
                                             int puntaje, int monedasBase, int xpBase) {
        if (partida == null) return ResultadoAccion.error("No hay partida cargada.");

        partida.setMinijuegosJugados(partida.getMinijuegosJugados() + 1);

        boolean nuevoRecord = false;
        if ("memoria".equals(claveJuego)) {
            if (puntaje > partida.getRecordMemoria()) {
                partida.setRecordMemoria(puntaje);
                nuevoRecord = true;
            }
        } else if ("reflejos".equals(claveJuego)) {
            if (puntaje > partida.getRecordReflejos()) {
                partida.setRecordReflejos(puntaje);
                nuevoRecord = true;
            }
        } else if ("atrapar".equals(claveJuego)) {
            if (puntaje > partida.getRecordAtrapar()) {
                partida.setRecordAtrapar(puntaje);
                nuevoRecord = true;
            }
        } else if ("salto".equals(claveJuego)) {
            if (puntaje > partida.getRecordSalto()) {
                partida.setRecordSalto(puntaje);
                nuevoRecord = true;
            }
        }

        ResultadoAccion r = ResultadoAccion.ok(gano
                ? (nuevoRecord ? "¡Ganaste y rompiste tu récord!" : "¡Ganaste!")
                : "Perdiste esta vez. Vuelve a intentarlo.");

        if (gano) {
            partida.setMinijuegosGanados(partida.getMinijuegosGanados() + 1);
            aplicar(r, Indicador.FELICIDAD, 8);
            aplicar(r, Indicador.FURIA, -15);
        } else {
            aplicar(r, Indicador.FELICIDAD, -4);
            aplicar(r, Indicador.FURIA, 10);
        }

        int monedas = Math.round(monedasBase * partida.multiplicadorMonedas());
        if (monedas > 0) {
            partida.sumarMonedas(monedas);
            r.setMonedasGanadas(monedas);
        }

        r.agregarMisiones(partida.getMisiones()
                .registrarEvento(EventoJuego.MINIJUEGO_JUGADO, 1));
        if (gano) {
            r.agregarMisiones(partida.getMisiones()
                    .registrarEvento(EventoJuego.MINIJUEGO_GANADO, 1));
        }

        cerrarAccion(r, null, 0, xpBase);
        return r;
    }

    // ==================================================================
    //  Evolución
    // ==================================================================

    public boolean puedeEvolucionar() {
        return partida != null && Evolucion.puedeEvolucionar(partida);
    }

    /** Ejecuta la evolución. Devuelve la ruta alcanzada o null si no cumplía. */
    public RutaEvolucion evolucionar() {
        if (partida == null) return null;
        RutaEvolucion ruta = Evolucion.evolucionar(partida);
        if (ruta != null) {
            // Al evolucionar queda como nueva: la experiencia la premia.
            partida.sumarXp(120);
            partida.setNivel(Progresion.nivelPara(partida.getXp()));
            partida.getNecesidades().sumarFelicidad(25);
            guardar();
        }
        return ruta;
    }

    // ==================================================================
    //  Ayudantes internos
    // ==================================================================

    private void aplicar(ResultadoAccion r, Indicador ind, float delta) {
        Necesidades n = partida.getNecesidades();
        float antes = n.valor(ind);
        n.sumar(ind, delta);
        r.registrarCambio(ind, n.valor(ind) - antes);
    }

    private void aplicarArticulo(ResultadoAccion r, Articulo a) {
        aplicar(r, Indicador.ALIMENTACION, a.getDAlimentacion());
        aplicar(r, Indicador.FELICIDAD, a.getDFelicidad());
        aplicar(r, Indicador.ENERGIA, a.getDEnergia());
        aplicar(r, Indicador.HIGIENE, a.getDHigiene());
        aplicar(r, Indicador.SALUD, a.getDSalud());
        aplicar(r, Indicador.FURIA, a.getDFuria());
    }

    /** En modo rudo todo cuesta 50% más de energía. */
    private int costoConModoRudo(int costo) {
        return enModoRudo() ? Math.round(costo * 1.5f) : costo;
    }

    /**
     * Pasos comunes al final de cada acción: experiencia, subida de nivel,
     * misiones y guardado.
     */
    private void cerrarAccion(ResultadoAccion r, EventoJuego evento, int valor, int xpBase) {
        if (xpBase > 0) {
            int xp = Math.max(1, Math.round(xpBase * partida.multiplicadorXp()));
            partida.sumarXp(xp);
            r.setXpGanado(xp);
        }

        int nivelAntes = partida.getNivel();
        int nivelNuevo = Progresion.nivelPara(partida.getXp());
        if (nivelNuevo > nivelAntes) {
            partida.setNivel(nivelNuevo);
            r.agregarMisiones(partida.getMisiones()
                    .registrarEvento(EventoJuego.NIVEL_ALCANZADO, nivelNuevo));
        }
        r.setNiveles(nivelAntes, partida.getNivel());

        if (evento != null) {
            r.agregarMisiones(partida.getMisiones().registrarEvento(evento, valor));
        }

        // Logro de cuidado perfecto: los cinco indicadores arriba de 70.
        if (todosArriba(70f)) {
            r.agregarMisiones(partida.getMisiones()
                    .registrarEvento(EventoJuego.BIENESTAR_ALTO, 1));
        }

        guardar();
    }

    private boolean todosArriba(float limite) {
        Necesidades n = partida.getNecesidades();
        for (Indicador i : Indicador.BIENESTAR) {
            if (n.valor(i) <= limite) return false;
        }
        return true;
    }

    /** Nombre de la mecánica de Fuerza según el personaje elegido. */
    public String etiquetaFuerza() {
        return partida == null ? "Fuerza" : partida.getPersonaje().getNombreFuerza();
    }

    /** Nombre de la mecánica de Furia según el personaje elegido. */
    public String etiquetaFuria() {
        return partida == null ? "Furia" : partida.getPersonaje().getNombreFuria();
    }

    public Personaje personaje() {
        return partida == null ? Personaje.SPINELLI : partida.getPersonaje();
    }
}
