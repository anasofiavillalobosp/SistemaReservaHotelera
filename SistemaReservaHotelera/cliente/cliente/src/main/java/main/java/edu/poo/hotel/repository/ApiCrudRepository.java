/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package main.java.edu.poo.hotel.repository;

import java.util.List;

/**
 * Implementa las operaciones CRUD generales mediante la comunicación
 * con la API del sistema de reservas hoteleras.
 * @param <T> tipo de objeto administrado por el repositorio
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public abstract class ApiCrudRepository<T> implements CrudRepository<T> {

    protected final ApiClient apiClient;
    protected final String recurso;
    protected final Class<T> tipo;

    public ApiCrudRepository(ApiClient apiClient, String recurso, Class<T> tipo) {
        this.apiClient = apiClient;
        this.recurso = recurso.replaceAll("^/+|/+$", "");
        this.tipo = tipo;
    }

    @Override
    public List<T> listar() {
        return apiClient.getLista("/" + recurso, tipo);
    }

    @Override
    public T buscarPorId(int id) {
        return apiClient.get("/" + recurso + "/" + id, tipo);
    }

    @Override
    public T crear(T entidad) {
        return apiClient.post("/" + recurso + "/", entidad, tipo);
    }

    @Override
    public T actualizar(int id, T entidad) {
        return apiClient.put("/" + recurso + "/" + id, entidad, tipo);
    }

    @Override
    public void eliminar(int id) {
        apiClient.delete("/" + recurso + "/" + id);
    }
}
