/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

/**
 * Son excepciones personalizada para los errores que ocurren durante la comunicación con la API.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-01
 */
public class ApiException extends RuntimeException {
    /**
     * Construye una excepción con un mensaje descriptivo.
     * @param mensaje descripción del error ocurrido
     */
    public ApiException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una excepción con un mensaje y una causa.
     * @param mensaje descripción del error ocurrido
     * @param causa excepción que originó el error
     */
    public ApiException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
