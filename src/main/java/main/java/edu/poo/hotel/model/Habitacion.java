/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.model;

import java.math.BigDecimal;

/**
 * Representa una habitación registrada en el sistema de reservas del hotel.
 * Contiene sus características, capacidad, precio y estado físico.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-11-26
 */
public class Habitacion {
    private Integer id;
    private Integer numero;
    private String tipo;
    private Integer capacidad;
    private BigDecimal precioPorNoche;
    private String estadoFisico;

    /**
     * Construye una habitación vacía.
     * Lo uso para facilitar la conversión de JSON a Java.
     */
    public Habitacion() {
    }

    /**
     * Construye una habitación con todos sus atributos.
     * @param id identificador de la habitación
     * @param numero número de la habitación
     * @param tipo tipo de habitación
     * @param capacidad cantidad máxima de huéspedes
     * @param precioPorNoche precio por noche
     * @param estadoFisico estado físico de la habitación
     */
    public Habitacion(Integer id, Integer numero, String tipo, Integer capacidad, BigDecimal precioPorNoche,
                      String estadoFisico) {
        this.id = id;
        this.numero = numero;
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.precioPorNoche = precioPorNoche;
        this.estadoFisico = estadoFisico;
    }

    /**
     * Obtiene el identificador de la habitación.
     * @return identificador de la habitación
     */
    public Integer getId() {
        return id;
    }

    /**
     * Modifica el identificador de la habitación.
     * @param id nuevo identificador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene el número de la habitación.
     * @return número de la habitación
     */
    public Integer getNumero() {
        return numero;
    }

    /**
     * Modifica el número de la habitación.
     * @param numero nuevo número
     */
    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    /**
     * Obtiene el tipo de habitación.
     * @return tipo de habitación
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Modifica el tipo de habitación.
     * @param tipo nuevo tipo
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtiene la capacidad máxima de huéspedes.
     * @return capacidad de la habitación
     */
    public Integer getCapacidad() {
        return capacidad;
    }

    /**
     * Modifica la capacidad de la habitación.
     * @param capacidad nueva capacidad
     */
    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    /**
     * Obtiene el precio por noche.
     * @return precio por noche
     */
    public BigDecimal getPrecioPorNoche() {
        return precioPorNoche;
    }

    /**
     * Modifica el precio por noche.
     * @param precioPorNoche nuevo precio por noche
     */
    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    /**
     * Obtiene el estado físico de la habitación.
     * @return estado físico
     */
    public String getEstadoFisico() {
        return estadoFisico;
    }

    /**
     * Modifica el estado físico de la habitación.
     * @param estadoFisico nuevo estado físico
     */
    public void setEstadoFisico(String estadoFisico) {
        this.estadoFisico = estadoFisico;
    }

    /**
     * Devuelve una cadena de texto con la informacion de la habitación.
     * @return información de la habitación
     */
    @Override
    public String toString() {
        return "Habitacion{" + "id=" + id + ", numero=" + numero + ", tipo='" + tipo + '\'' + ", capacidad=" + capacidad + 
                ", precioPorNoche=" + precioPorNoche + ", estadoFisico='" + estadoFisico + '\'' + '}';
    }
}
