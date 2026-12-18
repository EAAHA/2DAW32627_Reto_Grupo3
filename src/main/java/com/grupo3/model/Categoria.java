package com.grupo3.model;

import java.io.Serializable;

/**
 * Categoría o subcategoría de producto/libro (tabla CV_CATEGORIAS).
 */
public class Categoria implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idCategoria;
    private Integer idCategoriaPadre;
    private String nombre;
    private String nombrePadre;

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Integer getIdCategoriaPadre() {
        return idCategoriaPadre;
    }

    public void setIdCategoriaPadre(Integer idCategoriaPadre) {
        this.idCategoriaPadre = idCategoriaPadre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombrePadre() {
        return nombrePadre;
    }

    public void setNombrePadre(String nombrePadre) {
        this.nombrePadre = nombrePadre;
    }

    public String getNombreCompleto() {
        return (nombrePadre != null && !nombrePadre.isBlank())
                ? nombrePadre + " > " + nombre
                : nombre;
    }
}
