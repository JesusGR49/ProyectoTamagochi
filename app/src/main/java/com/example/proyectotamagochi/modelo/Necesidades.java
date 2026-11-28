package com.example.proyectotamagochi.modelo;

/**
 * Las estadisticas de la mascota. Guarda los valores como float para que el
 * deterioro por tiempo sea continuo, pero siempre los recorta al rango 0..100.
 *
 * <p>Ninguna estadistica puede salirse de [0, 100]: el recorte se hace dentro de
 * esta clase, no en la interfaz, para que ninguna pantalla pueda romper la regla.
 */
public class Necesidades {

    public static final float MIN = 0f;
    public static final float MAX = 100f;

    /** Debajo de este valor un indicador se considera critico. */
    public static final float UMBRAL_CRITICO = 20f;

    private float alimentacion;
    private float felicidad;
    private float energia;
    private float higiene;
    private float salud;

    /** Mecanica exclusiva 1. */
    private float fuerza;
    /** Mecanica exclusiva 2. */
    private float furia;

    public Necesidades() {
        this(70, 70, 70, 70, 70);
    }

    public Necesidades(float alimentacion, float felicidad, float energia, float higiene, float salud) {
        setAlimentacion(alimentacion);
        setFelicidad(felicidad);
        setEnergia(energia);
        setHigiene(higiene);
        setSalud(salud);
        setFuerza(0);
        setFuria(0);
    }

    public static float recortar(float v) {
        if (v < MIN) return MIN;
        if (v > MAX) return MAX;
        return v;
    }

    public float getAlimentacion() { return alimentacion; }
    public float getFelicidad() { return felicidad; }
    public float getEnergia() { return energia; }
    public float getHigiene() { return higiene; }
    public float getSalud() { return salud; }
    public float getFuerza() { return fuerza; }
    public float getFuria() { return furia; }

    public void setAlimentacion(float v) { alimentacion = recortar(v); }
    public void setFelicidad(float v) { felicidad = recortar(v); }
    public void setEnergia(float v) { energia = recortar(v); }
    public void setHigiene(float v) { higiene = recortar(v); }
    public void setSalud(float v) { salud = recortar(v); }
    public void setFuerza(float v) { fuerza = recortar(v); }
    public void setFuria(float v) { furia = recortar(v); }

    public void sumarAlimentacion(float d) { setAlimentacion(alimentacion + d); }
    public void sumarFelicidad(float d) { setFelicidad(felicidad + d); }
    public void sumarEnergia(float d) { setEnergia(energia + d); }
    public void sumarHigiene(float d) { setHigiene(higiene + d); }
    public void sumarSalud(float d) { setSalud(salud + d); }
    public void sumarFuerza(float d) { setFuerza(fuerza + d); }
    public void sumarFuria(float d) { setFuria(furia + d); }

    public float valor(Indicador ind) {
        switch (ind) {
            case ALIMENTACION: return alimentacion;
            case FELICIDAD:    return felicidad;
            case ENERGIA:      return energia;
            case HIGIENE:      return higiene;
            case SALUD:        return salud;
            case FUERZA:       return fuerza;
            case FURIA:        return furia;
            default:           return 0f;
        }
    }

    public void sumar(Indicador ind, float d) {
        switch (ind) {
            case ALIMENTACION: sumarAlimentacion(d); break;
            case FELICIDAD:    sumarFelicidad(d);    break;
            case ENERGIA:      sumarEnergia(d);      break;
            case HIGIENE:      sumarHigiene(d);      break;
            case SALUD:        sumarSalud(d);        break;
            case FUERZA:       sumarFuerza(d);       break;
            case FURIA:        sumarFuria(d);        break;
        }
    }

    /** Promedio de los cinco indicadores obligatorios. Se usa en la regla de evolucion. */
    public float promedioBienestar() {
        return (alimentacion + felicidad + energia + higiene + salud) / 5f;
    }

    /** Devuelve el indicador critico mas bajo, o null si ninguno lo esta. */
    public Indicador peorCritico() {
        Indicador peor = null;
        float min = UMBRAL_CRITICO;
        for (Indicador ind : Indicador.BIENESTAR) {
            float v = valor(ind);
            if (v < min) {
                min = v;
                peor = ind;
            }
        }
        return peor;
    }

    public boolean hayCritico() {
        return peorCritico() != null;
    }
}
