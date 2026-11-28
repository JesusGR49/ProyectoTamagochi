package com.example.proyectotamagochi.vista;

import android.graphics.Bitmap;

/**
 * Lienzo de pixeles. Todo el arte del juego se dibuja aqui con rectangulos y
 * luego se convierte a Bitmap, asi que no hace falta ningun archivo de imagen.
 *
 * <p>El color 0 es transparente.
 */
public class PixelGrid {

    public final int ancho;
    public final int alto;
    private final int[] px;

    public PixelGrid(int ancho, int alto) {
        this.ancho = Math.max(1, ancho);
        this.alto = Math.max(1, alto);
        this.px = new int[this.ancho * this.alto];
    }

    public int[] datos() { return px; }

    public boolean dentro(int x, int y) {
        return x >= 0 && y >= 0 && x < ancho && y < alto;
    }

    public int get(int x, int y) {
        return dentro(x, y) ? px[y * ancho + x] : 0;
    }

    public PixelGrid set(int x, int y, int color) {
        if (dentro(x, y)) px[y * ancho + x] = color;
        return this;
    }

    /** Pinta solo si el pixel destino esta vacio. */
    public PixelGrid setSiVacio(int x, int y, int color) {
        if (dentro(x, y) && px[y * ancho + x] == 0) px[y * ancho + x] = color;
        return this;
    }

    public PixelGrid rect(int x, int y, int w, int h, int color) {
        for (int j = y; j < y + h; j++) {
            for (int i = x; i < x + w; i++) {
                set(i, j, color);
            }
        }
        return this;
    }

    /** Rectangulo solo de contorno, de 1 pixel. */
    public PixelGrid marco(int x, int y, int w, int h, int color) {
        rect(x, y, w, 1, color);
        rect(x, y + h - 1, w, 1, color);
        rect(x, y, 1, h, color);
        rect(x + w - 1, y, 1, h, color);
        return this;
    }

    /** Rectangulo espejeado en el eje vertical del lienzo (para simetrias). */
    public PixelGrid rectSimetrico(int x, int y, int w, int h, int color) {
        rect(x, y, w, h, color);
        rect(ancho - x - w, y, w, h, color);
        return this;
    }

    public PixelGrid rellenar(int color) {
        for (int i = 0; i < px.length; i++) px[i] = color;
        return this;
    }

    /** Franjas horizontales alternadas: sirve para paredes y pisos. */
    public PixelGrid franjas(int x, int y, int w, int h, int colorA, int colorB, int grosor) {
        for (int j = y; j < y + h; j++) {
            int c = (((j - y) / Math.max(1, grosor)) % 2 == 0) ? colorA : colorB;
            rect(x, j, w, 1, c);
        }
        return this;
    }

    /** Cuadricula tipo mosaico. */
    public PixelGrid mosaico(int x, int y, int w, int h, int colorA, int colorB, int celda) {
        int c = Math.max(1, celda);
        for (int j = y; j < y + h; j++) {
            for (int i = x; i < x + w; i++) {
                boolean par = (((i - x) / c) + ((j - y) / c)) % 2 == 0;
                set(i, j, par ? colorA : colorB);
            }
        }
        return this;
    }

    public PixelGrid copia() {
        PixelGrid g = new PixelGrid(ancho, alto);
        System.arraycopy(px, 0, g.px, 0, px.length);
        return g;
    }

    /** Devuelve una copia desplazada; lo que se sale se recorta. */
    public PixelGrid desplazada(int dx, int dy) {
        PixelGrid g = new PixelGrid(ancho, alto);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int c = get(x, y);
                if (c != 0) g.set(x + dx, y + dy, c);
            }
        }
        return g;
    }

    /** Pega otro lienzo encima, respetando la transparencia. */
    public PixelGrid pegar(PixelGrid otro, int dx, int dy) {
        if (otro == null) return this;
        for (int y = 0; y < otro.alto; y++) {
            for (int x = 0; x < otro.ancho; x++) {
                int c = otro.get(x, y);
                if (c != 0) set(x + dx, y + dy, c);
            }
        }
        return this;
    }

    /**
     * Agrega un contorno de 1 pixel alrededor de todo lo dibujado.
     * Es el truco que hace que el pixel art se lea bien sobre cualquier fondo.
     */
    public PixelGrid contorno(int color) {
        PixelGrid g = copia();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                if (get(x, y) != 0) continue;
                if (get(x - 1, y) != 0 || get(x + 1, y) != 0
                        || get(x, y - 1) != 0 || get(x, y + 1) != 0) {
                    g.set(x, y, color);
                }
            }
        }
        System.arraycopy(g.px, 0, px, 0, px.length);
        return this;
    }

    public Bitmap aBitmap() {
        Bitmap bmp = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888);
        bmp.setPixels(px, 0, ancho, 0, 0, ancho, alto);
        return bmp;
    }
}
