
package com.restaurante.negocio;

import com.restaurante.modelo.Reserva;
import com.restaurante.persistencia.ReservaDAO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class GestorReservas {
    private ReservaDAO reservaDAO;

    public GestorReservas() {
        this.reservaDAO = new ReservaDAO();
    }

    public void crearReserva(String nombreCliente, int cantidadPersonas, LocalDateTime fechaHora)
            throws IllegalArgumentException {
        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }

        validarFechaHora(fechaHora);
        validarCantidadPersonas(cantidadPersonas);
        validarDuplicados(nombreCliente, fechaHora);

        try {
            Reserva nuevaReserva = new Reserva(nombreCliente, cantidadPersonas, fechaHora);
            reservaDAO.guardarReserva(nuevaReserva);
        } catch (Exception e) {
            throw new RuntimeException("Error al crear la reserva: " + e.getMessage(), e);
        }
    }

    private void validarFechaHora(LocalDateTime fechaHora) {
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se pueden hacer reservas para fechas pasadas");
        }

        int hora = fechaHora.getHour();
        if (hora < 12 || hora >= 23) {
            throw new IllegalArgumentException("Las reservas solo se permiten entre las 12:00 y 23:00");
        }
    }

    private void validarCantidadPersonas(int cantidadPersonas) {
        if (cantidadPersonas <= 0 || cantidadPersonas > 8) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 8");
        }
    }

    private void validarDuplicados(String nombreCliente, LocalDateTime fechaHora) {
        boolean existeDuplicado = reservaDAO.obtenerReservasActivas().stream()
                .anyMatch(r -> r.getNombreCliente().equals(nombreCliente) &&
                        r.getFechaHora().equals(fechaHora));

        if (existeDuplicado) {
            throw new IllegalArgumentException("Ya existe una reserva para este cliente en la misma fecha y hora");
        }
    }

    public List<Reserva> listarReservasActivas() {
        return reservaDAO.obtenerReservasActivas();
    }

    public List<Reserva> buscarReservasPorCliente(String nombreCliente) {
        return reservaDAO.buscarPorCliente(nombreCliente);
    }

    public void cancelarReserva(int id) throws IllegalArgumentException {
        Optional<Reserva> reservaOpt = reservaDAO.buscarReservaPorId(id);
        if (reservaOpt.isPresent()) {
            Reserva reserva = reservaOpt.get();
            reserva.setEstado("cancelada");
            reservaDAO.actualizarReserva(reserva);
        } else {
            throw new IllegalArgumentException("Reserva no encontrada");
        }
    }
}