/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package main.java.edu.poo.hotel;


import main.java.edu.poo.hotel.controller.HotelController;
import main.java.edu.poo.hotel.repository.ApiClient;
import main.java.edu.poo.hotel.repository.HuespedRepository;
import main.java.edu.poo.hotel.repository.HabitacionRepository;
import main.java.edu.poo.hotel.repository.ReservaRepository;
import main.java.edu.poo.hotel.repository.PagoRepository;
import main.java.edu.poo.hotel.view.ConsolaView;

/**
 * Clase principal que inicializa los componentes del cliente
 * y ejecuta el sistema de reservas hoteleras.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class Main {
    public static void main(String[] args) {
        ApiClient apiClient = new ApiClient("http://127.0.0.1:8000");
        HotelController controlador = new HotelController(new HuespedRepository(apiClient),new HabitacionRepository(apiClient),
                new ReservaRepository(apiClient),new PagoRepository(apiClient), new ConsolaView());
        controlador.iniciar();
    }
}