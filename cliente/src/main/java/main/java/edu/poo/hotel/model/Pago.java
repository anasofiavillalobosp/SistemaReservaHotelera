/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un pago asociado a una reserva del hotel.
 * Contiene el monto, método de pago, estado y fecha de registro.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-11-26
 */
public class Pago {
    private Integer id;
    private BigDecimal monto;
    private String metodoPago;
    private String estadoPago;
    private LocalDate fechaPago;
    private Integer reservaId;

    /**
     * Construye un pago vacío.
     *Lo uso para facilitar la conversión de JSON a Java.
     */
    public Pago() {
    }

    /**
     * Construye un pago con todos sus atributos.
     * @param id identificador del pago
     * @param monto cantidad de dinero del pago
     * @param metodoPago método utilizado para realizar el pago
     * @param estadoPago estado actual del pago
     * @param fechaPago fecha en que se realizó el pago
     * @param reservaId identificador de la reserva asociada
     */
    public Pago(Integer id, BigDecimal monto, String metodoPago, String estadoPago, 
                LocalDate fechaPago, Integer reservaId) {
        this.id = id;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.estadoPago = estadoPago;
        this.fechaPago = fechaPago;
        this.reservaId = reservaId;
    }

    /**
     * Obtiene el identificador del pago.
     * @return identificador del pago
     */
    public Integer getId() {
        return id;
    }

    /**
     * Modifica el identificador del pago.
     * @param id nuevo identificador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene el monto del pago.
     * @return monto del pago
     */
    public BigDecimal getMonto() {
        return monto;
    }

    /**
     * Modifica el monto del pago.
     * @param monto nuevo monto
     */
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    /**
     * Obtiene el método de pago.
     * @return método de pago
     */
    public String getMetodoPago() {
        return metodoPago;
    }

    /**
     * Modifica el método de pago.
     * @param metodoPago nuevo método de pago
     */
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    /**
     * Obtiene el estado del pago.
     * @return estado del pago
     */
    public String getEstadoPago() {
        return estadoPago;
    }

    /**
     * Modifica el estado del pago.
     * @param estadoPago nuevo estado del pago
     */
    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    /**
     * Obtiene la fecha del pago.
     * @return fecha del pago, o null si no está registrada
     */
    public LocalDate getFechaPago() {
        return fechaPago;
    }

    /**
     * Modifica la fecha del pago.
     * @param fechaPago nueva fecha del pago
     */
    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    /**
     * Obtiene el identificador de la reserva asociada.
     * @return identificador de la reserva
     */
    public Integer getReservaId() {
        return reservaId;
    }

    /**
     * Modifica el identificador de la reserva asociada.
     * @param reservaId nuevo identificador de la reserva
     */
    public void setReservaId(Integer reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * Devuelve una cadena de texto con la informacion del pago.
     * @return información del pago
     */
    @Override
    public String toString() {
        return "Pago{" + "id=" + id + ", monto=" + monto + ", metodoPago='" + metodoPago + '\'' +
                ", estadoPago='" + estadoPago + '\'' + ", fechaPago=" + fechaPago + ", reservaId=" + reservaId + '}';
    }
}
