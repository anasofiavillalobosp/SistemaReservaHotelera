/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.view;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Vista de consola encargada de mostrar los menús,capturar información y 
 * presentar los resultados del sistema, sin saber el modelo o controlador.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-01
 */
public class ConsolaView {
    private final Scanner scanner;
    /**
     * Construye la vista e inicializa la lectura de datos.
     */
    public ConsolaView() {
        scanner = new Scanner(System.in);
    }

    /**
     * Muestra el menú principal.
     * @return opción seleccionada
     */
    public int mostrarMenuPrincipal() {

        System.out.println("\n========================================");
        System.out.println("       SISTEMA DE RESERVAS HOTELERAS");
        System.out.println("========================================");
        System.out.println("1. Gestion de huespedes");
        System.out.println("2. Gestion de habitaciones");
        System.out.println("3. Gestion de reservas");
        System.out.println("4. Gestion de pagos");
        System.out.println("0. Salir");
        System.out.println("========================================");
        return leerEntero("Seleccione una opcion:");
    }

    /**
     * Muestra el menú de operaciones de un módulo.
     * @param nombre nombre del módulo
     * @return opción seleccionada
     */
    public int mostrarMenuModulo(String nombre) {
        System.out.println("\n========================================");
        System.out.println("          GESTION DE " + nombre);
        System.out.println("========================================");
        System.out.println("1. Listar registros");
        System.out.println("2. Consultar por ID");
        System.out.println("3. Registrar");
        System.out.println("4. Actualizar");
        System.out.println("5. Eliminar");
        System.out.println("6. Consulta adicional");
        System.out.println("0. Volver al menu principal");
        System.out.println("========================================");
        return leerEntero("Seleccione una opcion:");
    }

    /**
     * Lee un número entero desde la consola.
     * @param mensaje mensaje que se presenta al usuario
     * @return número ingresado
     */
    public int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje + " ");
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    /**
     * Lee un texto desde la consola.
     * @param mensaje mensaje que se presenta al usuario
     * @return texto ingresado
     */
    public String leerTexto(String mensaje) {
        System.out.print(mensaje + " ");
        return scanner.nextLine().trim();
    }

    /**
     * Lee una fecha y verifica su formato.
     * @param mensaje mensaje que se presenta al usuario
     * @return fecha ingresada como texto
     */
    public String leerFecha(String mensaje) {
        while (true) {
            String fecha = leerTexto(mensaje);
            try {
                LocalDate.parse(fecha);
                return fecha;
            } catch (DateTimeParseException e) {
                System.out.println("Utilice el formato AAAA-MM-DD.");
            }
        }
    }

    /**
     * Captura los datos de un huésped.
     * @return arreglo con los datos del huésped
     */
    public String[] leerDatosHuesped() {
        System.out.println("\n--- DATOS DEL HUESPED ---");
        return new String[]{leerTexto("Nombres:"), leerTexto("Apellidos:"),
            leerTexto("Documento:"), leerTexto("Correo:"), leerTexto("Telefono:")};
    }

    /**
     * Captura los datos de una habitación.
     * @return arreglo con los datos de la habitación
     */
    public String[] leerDatosHabitacion() {
        System.out.println("\n--- DATOS DE LA HABITACION ---");
        return new String[]{leerTexto("Numero:"), leerTexto("Tipo:"), leerTexto("Capacidad:"), 
            leerTexto("Precio por noche:"), leerTexto("Estado fisico:")};
    }

    /**
     * Captura los datos de una reserva.
     * @return arreglo con los datos de la reserva
     */
    public String[] leerDatosReserva() {
        System.out.println("\n--- DATOS DE LA RESERVA ---");
        return new String[]{leerFecha("Fecha de entrada (AAAA-MM-DD):"), leerFecha("Fecha de salida (AAAA-MM-DD):"),
            leerTexto("Numero de huespedes:"), leerTexto("Estado:"), leerTexto("ID del huesped:"), leerTexto("ID de la habitacion:")};
    }

    /**
     * Captura los datos de un pago.
     * @return arreglo con los datos del pago
     */
    public String[] leerDatosPago() {
        System.out.println("\n--- DATOS DEL PAGO ---");
        return new String[]{leerTexto("Monto:"), leerTexto("Metodo de pago:"), leerTexto("Estado del pago:"),
            leerTexto("Fecha de pago (AAAA-MM-DD o vacio si no aplica):"), leerTexto("ID de la reserva:")};
    }

    /**
     * Muestra el resultado de una operación o consulta.

     * @param resultado información que se desea presentar
     */
    public void mostrarResultado(Object resultado) {
        System.out.println("\n--------------- RESULTADO ---------------");
        System.out.println(resultado);
        System.out.println("-----------------------------------------");
    }
    
    /**
    * Muestra dónde se encuentran disponibles las consultas adicionales
    * del sistema.
    */
   public void mostrarConsultasAdicionales() {
       System.out.println("\n========== CONSULTAS ADICIONALES ==========");
       System.out.println("Las consultas adicionales estan disponibles en:");
       System.out.println("1. Reservas de un huesped: modulo de HUESPEDES.");
       System.out.println("2. Disponibilidad de una habitacion: modulo de HABITACIONES.");
       System.out.println("3. Pagos asociados a una reserva: modulo de RESERVAS.");
       System.out.println("===========================================");
   }

    /**
     * Muestra un mensaje informativo.
     * @param mensaje texto que se desea presentar
     */
    public void mostrarMensaje(String mensaje) {
        System.out.println("\n" + mensaje);
    }
}
