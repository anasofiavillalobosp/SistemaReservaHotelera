/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.model;

import java.time.LocalDate;

/**
 * Representa una reserva realizada en el sistema de reservas del hotel.
 * Contiene las fechas de alojamiento, los huéspedes y la habitación asignada.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-11-27
 */
public class Reserva {
    private Integer id;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private Integer numeroHuespedes;
    private String estado;
    private Integer huespedId;
    private Integer habitacionId;
    /**
     * Construye una reserva vacía.
     * Lo uso para facilitar la conversión de JSON a Java.
     */
    public Reserva() {
    }

    /**
     * Construye una reserva con todos sus atributos.
     * @param id identificador de la reserva
     * @param fechaEntrada fecha de entrada
     * @param fechaSalida fecha de salida
     * @param numeroHuespedes cantidad de huéspedes
     * @param estado estado actual de la reserva
     * @param huespedId identificador del huésped
     * @param habitacionId identificador de la habitación
     */
    public Reserva(Integer id, LocalDate fechaEntrada, LocalDate fechaSalida, Integer numeroHuespedes, String estado,
                   Integer huespedId, Integer habitacionId) {
        this.id = id;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.numeroHuespedes = numeroHuespedes;
        this.estado = estado;
        this.huespedId = huespedId;
        this.habitacionId = habitacionId;
    }

    /**
     * Obtiene el identificador de la reserva.
     * @return identificador de la reserva
     */
    public Integer getId() {
        return id;
    }

    /**
     * Modifica el identificador de la reserva.
     * @param id nuevo identificador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene la fecha de entrada.
     * @return fecha de entrada
     */
    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    /**
     * Modifica la fecha de entrada.
     * @param fechaEntrada nueva fecha de entrada
     */
    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    /**
     * Obtiene la fecha de salida.
     * @return fecha de salida
     */
    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    /**
     * Modifica la fecha de salida.
     * @param fechaSalida nueva fecha de salida
     */
    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    /**
     * Obtiene la cantidad de huéspedes.
     * @return número de huéspedes
     */
    public Integer getNumeroHuespedes() {
        return numeroHuespedes;
    }

    /**
     * Modifica la cantidad de huéspedes.
     * @param numeroHuespedes nueva cantidad de huéspedes
     */
    public void setNumeroHuespedes(Integer numeroHuespedes) {
        this.numeroHuespedes = numeroHuespedes;
    }

    /**
     * Obtiene el estado de la reserva.
     * @return estado de la reserva
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Modifica el estado de la reserva.
     * @param estado nuevo estado
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene el identificador del huésped asociado.
     * @return identificador del huésped
     */
    public Integer getHuespedId() {
        return huespedId;
    }

    /**
     * Modifica el identificador del huésped asociado.
     * @param huespedId nuevo identificador del huésped
     */
    public void setHuespedId(Integer huespedId) {
        this.huespedId = huespedId;
    }

    /**
     * Obtiene el identificador de la habitación asignada.
     * @return identificador de la habitación
     */
    public Integer getHabitacionId() {
        return habitacionId;
    }

    /**
     * Modifica el identificador de la habitación asignada.
     * @param habitacionId nuevo identificador de la habitación
     */
    public void setHabitacionId(Integer habitacionId) {
        this.habitacionId = habitacionId;
    }

    /**
     * Devuelve una cadena de texto con la informacion la reserva.
     * @return información de la reserva
     */
    @Override
    public String toString() {
        return "Reserva{" + "id=" + id + ", fechaEntrada=" + fechaEntrada + ", fechaSalida=" + fechaSalida +
                ", numeroHuespedes=" + numeroHuespedes + ", estado='" + estado + '\'' + ", huespedId=" + huespedId +
                ", habitacionId=" + habitacionId + '}';
    }
}
