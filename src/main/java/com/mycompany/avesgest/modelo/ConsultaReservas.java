/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;
import java.util.List;

/**
 * Logica del caso de uso "Consulta de reservas activas" (HU-402, proceso 2).
 *
 * Operacion de solo lectura: lista las reservas activas y permite filtrarlas
 * por un rango de fechas y/o por actividad. Valida que la fecha inicial no sea
 * posterior a la final.
 *
 * @author krate
 */
public class ConsultaReservas {

    private final ReservaRepositorio rep;
    private final Mensaje msj;

    public ConsultaReservas() {
        this(new ReservaRepositorioMemoria());
    }

    public ConsultaReservas(ReservaRepositorio rep) {
        this.rep = rep;
        this.msj = new Mensaje();
    }

    public List<Actividad> listarActividadesReservables() {
        return rep.listarActividadesReservables();
    }

    /**
     * Devuelve todas las reservas activas.
     *
     * @return lista de reservas activas
     */
    public List<Reserva> listarTodas() {
        return rep.listarReservasActivas();
    }

    /**
     * Valida el rango de fechas: la fecha inicial debe ser anterior o igual a
     * la final. Los extremos nulos no se validan (filtro parcial).
     *
     * @param desde fecha inicial (puede ser null)
     * @param hasta fecha final (puede ser null)
     * @return true si el rango es valido
     */
    public boolean validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            msj.mostrarError("La fecha inicial debe ser anterior o igual a la fecha final");
            return false;
        }
        return true;
    }

    /**
     * Filtra las reservas activas por rango de fechas y/o actividad.
     *
     * @param desde fecha inicial (puede ser null)
     * @param hasta fecha final (puede ser null)
     * @param idActividad actividad a filtrar (null o 0 = todas)
     * @return lista de reservas que cumplen el filtro
     */
    public List<Reserva> consultar(LocalDate desde, LocalDate hasta, Integer idActividad) {
        if (!validarRango(desde, hasta)) {
            return null;
        }
        return rep.filtrarReservasActivas(desde, hasta, idActividad);
    }

    /**
     * Recupera una reserva por su identificador.
     *
     * @param idReserva identificador de la reserva
     * @return la reserva, o null si no existe
     */
    public Reserva consultarDetalle(int idReserva) {
        return rep.buscarReserva(idReserva);
    }
}
