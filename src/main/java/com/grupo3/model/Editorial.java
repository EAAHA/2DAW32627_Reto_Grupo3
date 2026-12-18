package com.grupo3.model;

import java.io.Serializable;

/**
 * Editorial de un libro del catálogo (tabla CV_EDITORIALES).
 */
public class Editorial implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idEditorial;
    private String nombre;

    public int getIdEditorial() {
        return idEditorial;
    }

    public void setIdEditorial(int idEditorial) {
        this.idEditorial = idEditorial;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
