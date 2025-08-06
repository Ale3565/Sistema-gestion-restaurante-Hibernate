package com.restaurante.presentacion;

import com.restaurante.modelo.Reserva;
import com.restaurante.negocio.GestorReservas;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {
    private final GestorReservas gestorReservas;
    private final Scanner scanner;

    public MenuPrincipal() {
        this.gestorReservas = new GestorReservas();
        this.scanner = new Scanner(System.in);
    }

    public void cerrar() {
        if (scanner != null) {
            scanner.close();
        }
    }

    public void mostrarMenu() {
        while (true) {
            System.out.println("\n=== Sistema de Gestión de Reservas ===");
            System.out.println("1. Crear nueva reserva");
            System.out.println("2. Listar reservas activas");
            System.out.println("3. Buscar reservas por cliente");
            System.out.println("4. Cancelar reserva");
            System.out.println("5. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1:
                    crearReserva();
                    break;
                case 2:
                    listarReservasActivas();
                    break;
                case 3:
                    buscarReservasPorCliente();
                    break;
                case 4:
                    cancelarReserva();
                    break;
                case 5:
                    System.out.println("¡Hasta luego!");
                    return;
                default:
                    System.out.println("Opción no válida");
            }
        }
    }

    private void crearReserva() {
        try {
            System.out.print("Nombre del cliente: ");
            String nombreCliente = scanner.nextLine();

            System.out.print("Cantidad de personas: ");
            int cantidadPersonas = scanner.nextInt();

            System.out.print("Fecha (dd/MM/yyyy): ");
            String fecha = scanner.next();
            System.out.print("Hora (HH:mm): ");
            String hora = scanner.next();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            LocalDateTime fechaHora = LocalDateTime.parse(fecha + " " + hora, formatter);

            gestorReservas.crearReserva(nombreCliente, cantidadPersonas, fechaHora);
            System.out.println("Reserva creada exitosamente");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listarReservasActivas() {
        List<Reserva> reservas = gestorReservas.listarReservasActivas();
        if (reservas.isEmpty()) {
            System.out.println("No hay reservas activas");
            return;
        }

        System.out.println("\nReservas activas:");
        for (Reserva reserva : reservas) {
            System.out.printf("ID: %d, Cliente: %s, Personas: %d, Fecha/Hora: %s%n",
                    reserva.getId(),
                    reserva.getNombreCliente(),
                    reserva.getCantidadPersonas(),
                    reserva.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
    }

    private void buscarReservasPorCliente() {
        System.out.print("Ingrese el nombre del cliente: ");
        String nombreCliente = scanner.nextLine();

        List<Reserva> reservas = gestorReservas.buscarReservasPorCliente(nombreCliente);
        if (reservas.isEmpty()) {
            System.out.println("No se encontraron reservas para este cliente");
            return;
        }

        System.out.println("\nReservas encontradas:");
        for (Reserva reserva : reservas) {
            System.out.printf("ID: %d, Estado: %s, Personas: %d, Fecha/Hora: %s%n",
                    reserva.getId(),
                    reserva.getEstado(),
                    reserva.getCantidadPersonas(),
                    reserva.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
    }

    private void cancelarReserva() {
        System.out.print("Ingrese el ID de la reserva a cancelar: ");
        int id = scanner.nextInt();

        try {
            gestorReservas.cancelarReserva(id);
            System.out.println("Reserva cancelada exitosamente");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}