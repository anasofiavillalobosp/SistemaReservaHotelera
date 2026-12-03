/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import com.fasterxml.jackson.databind.JsonNode;
import main.java.edu.poo.hotel.model.Habitacion;
import java.time.LocalDate;

/**
 * Gestiona las operaciones relacionadas con las habitaciones
 * mediante la comunicación con la API del hotel.
 * Nos permite consultar la disponibilidad de una habitación durante un periodo determinado.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class HabitacionRepository extends ApiCrudRepository<Habitacion> {
    /**
     * Construye el repositorio de habitaciones.
     * @param apiClient cliente encargado de la comunicación con la API
     */
    public HabitacionRepository(ApiClient apiClient) {
        super(apiClient, "habitaciones", Habitacion.class);
    }

    /**
     * Consulta la disponibilidad de una habitación durante un periodo.
     * @param id identificador de la habitación
     * @param fechaEntrada fecha de entrada solicitada
     * @param fechaSalida fecha de salida solicitada
     * @return información de disponibilidad recibida desde la API
     */
    public String consultarDisponibilidad(int id, LocalDate fechaEntrada, LocalDate fechaSalida) {
        String ruta = "/habitaciones/" + id  + "/disponibilidad?fecha_entrada=" + fechaEntrada + "&fecha_salida=" + fechaSalida;
        JsonNode respuesta = apiClient.get(ruta, JsonNode.class);
    return respuesta.toPrettyString();
    }
}
