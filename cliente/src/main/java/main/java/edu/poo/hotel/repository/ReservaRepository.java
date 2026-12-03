/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import main.java.edu.poo.hotel.model.Pago;
import main.java.edu.poo.hotel.model.Reserva;
import java.util.List;

/**
 * Gestiona las operaciones relacionadas con las reservas
 * mediante la comunicación con la API del hotel.
 * Nos permite consultar los pagos asociados a una reserva.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class ReservaRepository extends ApiCrudRepository<Reserva> {
    /**
     * Construye el repositorio de reservas.
     * @param apiClient cliente encargado de la comunicación con la API
     */
    public ReservaRepository(ApiClient apiClient) {
        super(apiClient, "reservas", Reserva.class);
    }

    /**
     * Consulta los pagos asociados a una reserva.
     * @param id identificador de la reserva
     * @return lista de pagos asociados a la reserva
     */
    public List<Pago> listarPagos(int id) {
        return apiClient.getLista( "/reservas/" + id + "/pagos", Pago.class);
    }
}
