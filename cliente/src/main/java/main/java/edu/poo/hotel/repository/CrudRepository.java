/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import java.util.List;

/**
 * Nos da las operaciones básicas CRUD que deben implementar los repositorios del sistema de reservas hoteleras.
 * @param <T> tipo de objeto que administra el repositorio
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-11-30
 */
public interface CrudRepository<T> {
    /**
     * Obtiene todos los registros disponibles.
     * @return lista de registros
     */
    List<T> listar();

    /**
     * Busca un registro mediante su identificador.
     * @param id identificador del registro
     * @return registro encontrado
     */
    T buscarPorId(int id);

    /**
     * Registra un nuevo objeto.
     * @param entidad objeto que se desea registrar
     * @return objeto registrado
     */
    T crear(T entidad);

    /**
     * Reemplaza los datos de un registro existente.
     * @param id identificador del registro que se actualizará
     * @param entidad nuevos datos del registro
     * @return objeto actualizado
     */
    T actualizar(int id, T entidad);

    /**
     * Elimina un registro mediante su identificador.
     * @param id identificador del registro que se eliminará
     */
    void eliminar(int id);
}
