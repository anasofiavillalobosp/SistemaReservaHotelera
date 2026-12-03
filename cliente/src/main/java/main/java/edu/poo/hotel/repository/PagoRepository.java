/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import main.java.edu.poo.hotel.model.Pago;

/**
 * Repositorio encargado de gestionar las operaciones de los pagos
 * mediante la API del sistema de reservas hoteleras.
 * Aqui hereda las operaciones CRUD de ApiCrudRepository.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class PagoRepository extends ApiCrudRepository<Pago> {
    /**
     * Construye el repositorio de pagos y configura el recurso
     * correspondiente de la API.
     * @param apiClient cliente encargado de realizar las solicitudes HTTP
     */
    public PagoRepository(ApiClient apiClient) {
        super(apiClient, "pagos", Pago.class);
    }
}
