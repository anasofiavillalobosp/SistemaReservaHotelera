/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import main.java.edu.poo.hotel.model.Huesped;
import main.java.edu.poo.hotel.model.Reserva;
import java.util.List;

/**
 * Gestiona las operaciones relacionadas con los huéspedes
 * mediante la comunicación con la API del hotel.
 * Nos permite consultar las reservas asociadas a un huésped.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class HuespedRepository extends ApiCrudRepository<Huesped> {

    /**
     * Construye el repositorio de huéspedes.
     * @param apiClient cliente encargado de la comunicación con la API
     */
    public HuespedRepository(ApiClient apiClient) {
        super(apiClient, "huespedes", Huesped.class);
    }

    /**
     * Consulta las reservas asociadas a un huésped.
     * @param id identificador del huésped
     * @return lista de reservas realizadas por el huésped
     */
    public List<Reserva> listarReservas(int id) {
        return apiClient.getLista("/huespedes/" + id + "/reservas", Reserva.class);
    }
}
