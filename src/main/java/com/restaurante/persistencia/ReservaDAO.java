package com.restaurante.persistencia;

import com.restaurante.modelo.Reserva;
import com.restaurante.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.Optional;

public class ReservaDAO {

    public void guardarReserva(Reserva reserva) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(reserva);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al guardar la reserva: " + e.getMessage(), e);
        }
    }

    public void actualizarReserva(Reserva reserva) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(reserva);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al actualizar la reserva: " + e.getMessage(), e);
        }
    }

    public List<Reserva> obtenerReservasActivas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Reserva r WHERE r.estado = :estado", Reserva.class)
                    .setParameter("estado", "activa")
                    .list();
        }
    }

    public List<Reserva> buscarPorCliente(String nombreCliente) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Reserva r WHERE lower(r.nombreCliente) LIKE :nombre", Reserva.class)
                    .setParameter("nombre", "%" + nombreCliente.toLowerCase() + "%")
                    .list();
        }
    }

    public Optional<Reserva> buscarReservaPorId(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Reserva reserva = session.get(Reserva.class, id);
            return Optional.ofNullable(reserva);
        }
    }
}
