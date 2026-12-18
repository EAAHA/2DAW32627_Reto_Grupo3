package com.grupo3.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Línea de detalle de un pedido (tabla CV_DETALLE_PEDIDO).
 */
public class DetallePedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idDetalle;
    private int idPedido;
    private int idProducto;
    private String tituloProducto;
    private String estadoProducto;
    private String imagenProducto;
    private BigDecimal precioUnitario;
    private int cantidad = 1;

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getTituloProducto() {
        return tituloProducto;
    }

    public void setTituloProducto(String tituloProducto) {
        this.tituloProducto = tituloProducto;
    }

    public String getEstadoProducto() {
        return estadoProducto;
    }

    public void setEstadoProducto(String estadoProducto) {
        this.estadoProducto = estadoProducto;
    }

    public String getImagenProducto() {
        return imagenProducto != null ? imagenProducto : "assets/img/sin-imagen.svg";
    }

    public void setImagenProducto(String imagenProducto) {
        this.imagenProducto = imagenProducto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
