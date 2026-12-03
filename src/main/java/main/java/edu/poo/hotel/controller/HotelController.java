/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import main.java.edu.poo.hotel.model.*;
import main.java.edu.poo.hotel.repository.*;
import main.java.edu.poo.hotel.view.ConsolaView;
import java.util.List;
import java.util.function.Function;

/**
 * Controlador principal encargado de coordinar las operaciones
 * del sistema de reservas del hotel.
 *
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-02
 */
public class HotelController {
    private final HuespedRepository huespedRepository;
    private final HabitacionRepository habitacionRepository;
    private final ReservaRepository reservaRepository;
    private final PagoRepository pagoRepository;
    private final ConsolaView vista;

    /**
     * Construye el controlador con los repositorios y la vista.
     * @param huespedRepository repositorio de huéspedes
     * @param habitacionRepository repositorio de habitaciones
     * @param reservaRepository repositorio de reservas
     * @param pagoRepository repositorio de pagos
     * @param vista vista de consola del sistema
     */
    public HotelController(HuespedRepository huespedRepository, HabitacionRepository habitacionRepository, 
            ReservaRepository reservaRepository, PagoRepository pagoRepository, ConsolaView vista) {
        this.huespedRepository = huespedRepository;
        this.habitacionRepository = habitacionRepository;
        this.reservaRepository = reservaRepository;
        this.pagoRepository = pagoRepository;
        this.vista = vista;
    }

    /**
     * Inicia el menú principal del sistema.
     */
    public void iniciar() {
        int opcion;
        do {
            opcion = vista.mostrarMenuPrincipal();
            switch (opcion) {
                case 1 -> gestionarHuespedes();
                case 2 -> gestionarHabitaciones();
                case 3 -> gestionarReservas();
                case 4 -> gestionarPagos();
                case 0 -> vista.mostrarMensaje("Gracias por utilizar el sistema de Reservas Hoteleras.");
                default -> vista.mostrarMensaje("Opción no valida, intente de nuevo.");
            }
        } while (opcion != 0);
    }

    /**
     * Gestiona las operaciones disponibles para los huéspedes.
     */
    private void gestionarHuespedes() {
        gestionarModulo( "HUESPEDES", huespedRepository, this::crearHuesped, this::consultarReservasHuesped);
    }

    /**
     * Gestiona las operaciones disponibles para las habitaciones.
     */
    private void gestionarHabitaciones() {
        gestionarModulo("HABITACIONES", habitacionRepository, this::crearHabitacion, this::consultarDisponibilidad);
    }

    /**
     * Gestiona las operaciones disponibles para las reservas.
     */
    private void gestionarReservas() {

        gestionarModulo( "RESERVAS", reservaRepository, this::crearReserva, this::consultarPagosReserva);
    }

    /**
     * Gestiona las operaciones disponibles para los pagos.
     */
    private void gestionarPagos() {

        gestionarModulo("PAGOS", pagoRepository, this::crearPago,
                () -> vista.mostrarMensaje("Las consultas relacionadas con pagos estan disponibles desde el modulo de reservas."));
    }

    /**
     * Ejecuta las operaciones CRUD de un módulo.
     * @param nombre nombre del módulo
     * @param repositorio repositorio encargado de las operaciones
     * @param lector función que permite capturar los datos de una entidad
     * @param consultaExtra operación adicional del módulo
     * @param <T> tipo de entidad gestionada
     */
    private <T> void gestionarModulo( String nombre, CrudRepository<T> repositorio, Function<Integer, T> lector,
            Runnable consultaExtra) {
        int opcion;
        do {
            opcion = vista.mostrarMenuModulo(nombre);
            try {
                switch (opcion) {
                    case 1 -> mostrarLista(repositorio.listar());
                    case 2 -> {
                        int id = vista.leerEntero("Ingrese el ID:");
                        vista.mostrarResultado(repositorio.buscarPorId(id));
                    }
                    case 3 -> {                       
                        T entidad = lector.apply(null);
                        if (nombre.equals("HUESPEDES")) {
                            Huesped huesped = (Huesped) entidad;
                            if (documentoRegistrado(huesped.getDocumento(), null)) {
                                vista.mostrarMensaje("Ya existe un huesped con ese documento.");
                                break;
                            }
                        }
                        vista.mostrarResultado(repositorio.crear(entidad));
                    }
                    case 4 -> {                     
                        int id = vista.leerEntero("Ingrese el ID que desea actualizar:");
                        T entidad = lector.apply(id);
                        if (nombre.equals("HUESPEDES")) {
                            Huesped huesped = (Huesped) entidad;
                            if (documentoRegistrado(huesped.getDocumento(), id)) {
                                vista.mostrarMensaje("Ese documento ya pertenece a otro huesped.");
                                break;
                            }
                        }
                        vista.mostrarResultado(repositorio.actualizar(id, entidad));
                    }
                    case 5 -> {
                        int id = vista.leerEntero("Ingrese el ID que desea eliminar:");
                        repositorio.eliminar(id);
                        vista.mostrarMensaje("Registro eliminado correctamente.");
                    }
                    case 6 -> {
                        vista.mostrarConsultasAdicionales();
                        consultaExtra.run();
                    }
                    case 0 -> vista.mostrarMensaje("Regresando al menu principal.");
                    default -> vista.mostrarMensaje("Opcion no valida, intente de nuevo");
                }
            } catch (Exception e) {
                vista.mostrarMensaje("No fue posible completar la operacion: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    /**
     * Muestra los registros obtenidos de un repositorio.
     * @param registros lista de entidades
     * @param <T> tipo de entidad
     */
    private <T> void mostrarLista(List<T> registros) {
        if (registros.isEmpty()) {
            vista.mostrarMensaje("No hay registros disponibles.");
        } else {
            vista.mostrarResultado(registros);
        }
    }

    /**
     * Consulta las reservas asociadas a un huésped.
     */
    private void consultarReservasHuesped() {
        int id = vista.leerEntero("Ingrese el ID del huesped:");
        vista.mostrarResultado(huespedRepository.listarReservas(id));
    }

    /**
     * Consulta la disponibilidad de una habitación entre dos fechas.
     */
    private void consultarDisponibilidad() {
        int id = vista.leerEntero("Ingrese el ID de la habitacion:");
        LocalDate entrada = LocalDate.parse(vista.leerFecha("Fecha de entrada (AAAA-MM-DD):"));
        LocalDate salida = LocalDate.parse( vista.leerFecha("Fecha de salida (AAAA-MM-DD):") );
        vista.mostrarResultado(habitacionRepository.consultarDisponibilidad( id, entrada, salida));
    }

    /**
     * Consulta los pagos asociados a una reserva.
     */
    private void consultarPagosReserva() {
        int id = vista.leerEntero("Ingrese el ID de la reserva:");
        vista.mostrarResultado(reservaRepository.listarPagos(id));
    }
    
    /**
    * Comprueba si un documento ya está registrado por otro huésped.
    * @param documento Documento que se desea verificar.
    * @param idExcluir Identificador del huésped que se excluye de la búsqueda,
    *                  o null cuando se está registrando uno nuevo.
    * @return true si el documento ya pertenece a otro huésped; false en caso contrario.
    */
    private boolean documentoRegistrado(String documento, Integer idExcluir) {
        return huespedRepository.listar().stream().anyMatch(huesped ->              
                huesped.getDocumento().equals(documento)&& !huesped.getId().equals(idExcluir));
    }
    
    /**
     * Construye un huésped con los datos capturados por la vista.
     *
     * @param id identificador del huésped
     * @return huésped construido
     */
    private Huesped crearHuesped(Integer id) {
        String[] datos = vista.leerDatosHuesped();
        return new Huesped( id, datos[0], datos[1], datos[2], datos[3], datos[4]);}

    /**
     * Construye una habitación con los datos capturados por la vista.
     * @param id identificador de la habitación
     * @return habitación construida
     */
    private Habitacion crearHabitacion(Integer id) {
        String[] datos = vista.leerDatosHabitacion();
        return new Habitacion(id, Integer.valueOf(datos[0]), datos[1], Integer.valueOf(datos[2]), new BigDecimal(datos[3]), datos[4]);
    }

    /**
     * Construye una reserva con los datos capturados por la vista.
     * @param id identificador de la reserva
     * @return reserva construida
     */
    private Reserva crearReserva(Integer id) {
        String[] datos = vista.leerDatosReserva();
        return new Reserva( id, LocalDate.parse(datos[0]), LocalDate.parse(datos[1]), Integer.valueOf(datos[2]), datos[3],
                Integer.valueOf(datos[4]), Integer.valueOf(datos[5]));
    }

    /**
     * Construye un pago con los datos capturados por la vista.
     * @param id identificador del pago
     * @return pago construido
     */
    private Pago crearPago(Integer id) {
        String[] datos = vista.leerDatosPago();
        LocalDate fecha = datos[3].isBlank()
                ? null
                : LocalDate.parse(datos[3]);
        return new Pago(id, new BigDecimal(datos[0]), datos[1], datos[2], fecha, Integer.valueOf(datos[4]));
    }
}
