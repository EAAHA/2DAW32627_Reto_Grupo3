package com.grupo3.model;

import java.io.Serializable;

/**
 * Imagen asociada a un anuncio de producto (tabla CV_IMAGENES_PRODUCTO).
 */
public class ImagenProducto implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idImagen;
    private int idProducto;
    private String rutaImagen;
    private int orden;

    public int getIdImagen() {
        return idImagen;
    }

    public void setIdImagen(int idImagen) {
        this.idImagen = idImagen;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }
}
