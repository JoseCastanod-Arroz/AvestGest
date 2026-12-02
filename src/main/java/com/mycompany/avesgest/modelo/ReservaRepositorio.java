/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de acceso a datos del modulo de gestion de reservas ecoturisticas.
 *
 * Define QUE operaciones se pueden hacer con reservas, actividades y clientes,
 * sin decir COMO. Hoy se implementa contra PostgreSQL (ReservaRepositorioSQL) o
 * con datos en memoria (ReservaRepositorioMemoria) sin tocar los controladores.
 *
 * @author krate
 */
public interface ReservaRepositorio {

    /**
     * Devuelve las actividades que se pueden reservar: activas y con tarifa y
     * capacidad configuradas.
     *
     * @return lista de actividades reservables
     */
    List<Actividad> listarActividadesReservables();

    /**
     * Busca una actividad por su identificador.
     *
     * @param idActividad identificador de la actividad
     * @return la actividad, o null si no existe
     */
    Actividad buscarActividad(int idActividad);

    /**
     * Calcula la disponibilidad de una actividad en una fecha: capacidad menos
     * las personas de las reservas activas de esa fecha.
     *
     * @param idActividad actividad a consultar
     * @param fecha fecha de la actividad
     * @return la disponibilidad calculada, o null si la actividad no existe
     */
    Disponibilidad consultarDisponibilidad(int idActividad, LocalDate fecha);

    /**
     * Igual que consultarDisponibilidad, pero sin contar los cupos que ya ocupa
     * una reserva determinada. Se usa al modificar una reserva, para que sus
     * propios cupos cuenten como disponibles.
     *
     * @param idActividad actividad a consultar
     * @param fecha fecha de la actividad
     * @param idReservaExcluir reserva que no se debe contar
     * @return la disponibilidad calculada, o null si la actividad no existe
     */
    Disponibilidad consultarDisponibilidadExcluyendo(int idActividad, LocalDate fecha,
            int idReservaExcluir);

    /**
     * Indica si ya existe una reserva ACTIVA del mismo cliente (documento),
     * la misma actividad y la misma fecha.
     *
     * @param documentoCliente documento del cliente
     * @param idActividad actividad de la reserva
     * @param fecha fecha de la reserva
     * @return true si existe una reserva activa duplicada
     */
    boolean existeReservaDuplicada(String documentoCliente, int idActividad, LocalDate fecha);

    /**
     * Guarda la reserva (creando el cliente si es necesario) verificando que
     * haya cupo en la misma transaccion. Si el cupo ya no alcanza, no se
     * guarda nada.
     *
     * @param reserva reserva a guardar; recibe su id generado si tiene exito
     * @param cliente datos del cliente de la reserva
     * @return true si la reserva se registro correctamente
     */
    boolean guardarReserva(Reserva reserva, Cliente cliente);

    /**
     * Actualiza una reserva activa (fecha, numero de personas o datos del
     * cliente) revalidando el cupo en la misma transaccion. La tarifa guardada
     * no cambia; el valor total se recalcula con esa tarifa.
     *
     * @param reserva reserva con los nuevos datos (debe tener su id)
     * @param cliente datos del cliente
     * @return true si la reserva se actualizo correctamente
     */
    boolean actualizarReserva(Reserva reserva, Cliente cliente);

    /**
     * Cancela una reserva activa: la marca como CANCELADA, registra el motivo
     * con el usuario responsable y libera los cupos, todo en una sola
     * transaccion. Si la reserva ya estaba cancelada, no se modifica nada.
     *
     * @param idReserva reserva a cancelar
     * @param motivo motivo de la cancelacion (obligatorio)
     * @param credencialUsuario credencial de quien cancela
     * @return true si la cancelacion se registro correctamente
     */
    boolean cancelarReserva(int idReserva, String motivo, String credencialUsuario);

    /**
     * Devuelve todas las reservas activas, ordenadas de la fecha mas proxima a
     * la mas lejana.
     *
     * @return lista de reservas activas
     */
    List<Reserva> listarReservasActivas();

    /**
     * Filtra las reservas activas por rango de fechas y/o por actividad.
     * Los parametros nulos no filtran.
     *
     * @param desde fecha inicial del rango (puede ser null)
     * @param hasta fecha final del rango (puede ser null)
     * @param idActividad actividad a filtrar (null o 0 = todas)
     * @return lista de reservas activas que cumplen el filtro
     */
    List<Reserva> filtrarReservasActivas(LocalDate desde, LocalDate hasta, Integer idActividad);

    /**
     * Busca una reserva por su identificador con todos sus datos (actividad,
     * cliente y motivo de cancelacion si lo tiene).
     *
     * @param idReserva identificador de la reserva
     * @return la reserva encontrada, o null si no existe
     */
    Reserva buscarReserva(int idReserva);
}
