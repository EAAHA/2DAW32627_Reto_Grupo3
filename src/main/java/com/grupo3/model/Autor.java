package com.grupo3.model;

import java.io.Serializable;

/**
 * Autor de un libro del catálogo (tabla CV_AUTORES).
 */
public class Autor implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idAutor;
    private String nombre;

    public int getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(int idAutor) {
        this.idAutor = idAutor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
