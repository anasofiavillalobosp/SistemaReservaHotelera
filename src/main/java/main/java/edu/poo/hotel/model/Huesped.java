/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.model;

/**
 * Representa un huésped registrado en el sistema de reservas del hotel.
 * Contiene sus datos personales y de contacto.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-11-26
 */
public class Huesped {
    private Integer id;
    private String nombres;
    private String apellidos;
    private String documento;
    private String correo;
    private String telefono;

    /**
     * Construye un huésped vacío.
     * Lo uso para facilitar la conversión de JSON a Java.
     */
    public Huesped() { }
    /**
     * Construye un huésped con todos sus atributos.
     * @param id identificador del huésped
     * @param nombres nombres del huésped
     * @param apellidos apellidos del huésped
     * @param documento documento de identidad
     * @param correo correo electrónico
     * @param telefono número de teléfono
     */
    public Huesped(Integer id, String nombres, String apellidos, String documento, String correo, String telefono) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.documento = documento;
        this.correo = correo;
        this.telefono = telefono;
    }

    /**
     * Obtiene el identificador del huésped.
     * @return identificador del huésped
     */
    public Integer getId() {
        return id;
    }

    /**
     * Modifica el identificador del huésped.
     * @param id nuevo identificador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene los nombres del huésped.
     * @return nombres del huésped
     */
    public String getNombres() {
        return nombres;
    }

    /**
     * Modifica los nombres del huésped.
     * @param nombres nuevos nombres
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /**
     * Obtiene los apellidos del huésped.
     * @return apellidos del huésped
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Modifica los apellidos del huésped.
     * @param apellidos nuevos apellidos
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * Obtiene el documento de identidad.
     * @return documento del huésped
     */
    public String getDocumento() {
        return documento;
    }

    /**
     * Modifica el documento de identidad.
     * @param documento nuevo documento
     */
    public void setDocumento(String documento) {
        this.documento = documento;
    }

    /**
     * Obtiene el correo electrónico.
     * @return correo del huésped
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Modifica el correo electrónico.
     * @param correo nuevo correo
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene el teléfono del huésped.
     * @return teléfono del huésped
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Modifica el teléfono del huesped.
     * @param telefono nuevo teléfono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Devuelve una cadena de texto con la informacion del huesped.
     * @return información del huésped
     */
    @Override
    public String toString() {
        return "Huesped{" + "id=" + id + ", nombres='" + nombres + '\'' + ", apellidos='" + apellidos + '\'' +
                ", documento='" + documento + '\'' + ", correo='" + correo + '\'' + ", telefono='" + telefono + '\'' + '}';
    }
}

