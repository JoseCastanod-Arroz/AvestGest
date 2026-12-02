/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;
import java.util.List;

/**
 * Logica del caso de uso "Crear reserva ecoturistica" (No. 01 del documento,
 * HU-401, proceso 1).
 *
 * Lista las actividades reservables, consulta la disponibilidad de una fecha,
 * valida los datos del cliente y de la reserva, verifica que no haya una
 * reserva duplicada, calcula el valor total y guarda la reserva descontando
 * los cupos en una sola operacion.
 *
 * @author krate
 */
public class RegistroReserva {

    private String usuario;

    private final ReservaRepositorio rep;
    private final Mensaje msj;

    public RegistroReserva() {
        this(new ReservaRepositorioMemoria());
    }

    public RegistroReserva(ReservaRepositorio rep) {
        this.rep = rep;
        this.msj = new Mensaje();
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getUsuario() {
        return usuario;
    }

    public List<Actividad> listarActividadesReservables() {
        return rep.listarActividadesReservables();
    }

    /**
     * Consulta la disponibilidad de una actividad en una fecha (incluye el
     * subproceso HU-405). Valida que la fecha no sea pasada.
     *
     * @param actividad actividad seleccionada
     * @param fecha fecha elegida
     * @return la disponibilidad, o null si no se puede calcular
     */
    public Disponibilidad consultarDisponibilidad(Actividad actividad, LocalDate fecha) {
        if (actividad == null) {
            msj.mostrarError("Debe seleccionar una actividad");
            return null;
        }
        if (!actividad.esReservable()) {
            msj.mostrarError("La actividad \"" + actividad.getNombre()
                    + "\" no se puede reservar: esta inactiva o no tiene "
                    + "tarifa y capacidad configuradas");
            return null;
        }
        if (fecha == null) {
            msj.mostrarError("Debe seleccionar una fecha");
            return null;
        }
        if (fecha.isBefore(LocalDate.now())) {
            msj.mostrarError("La fecha no puede ser anterior a hoy");
            return null;
        }
        return rep.consultarDisponibilidad(actividad.getIdActividad(), fecha);
    }

    /**
     * Calcula el valor total de la reserva (tarifa x numero de personas).
     *
     * @param actividad actividad reservada
     * @param personas numero de personas
     * @return el valor total
     */
    public double calcularValorTotal(Actividad actividad, int personas) {
        if (actividad == null || actividad.getTarifa() == null) {
            return 0;
        }
        return actividad.getTarifa() * personas;
    }

    /**
     * Valida los datos de una reserva antes de guardarla. Cada error muestra
     * su propio mensaje (criterios de aceptacion de HU-401).
     *
     * @param actividad actividad seleccionada
     * @param fecha fecha de la actividad
     * @param nombre nombre del cliente
     * @param documento documento del cliente (numerico)
     * @param telefono telefono del cliente (numerico)
     * @param personas numero de personas
     * @return true si todos los datos son validos
     */
    public boolean validarDatos(Actividad actividad, LocalDate fecha, String nombre,
            String documento, String telefono, int personas) {
        if (actividad == null) {
            msj.mostrarError("Debe seleccionar una actividad");
            return false;
        }
        if (!actividad.esReservable()) {
            msj.mostrarError("La actividad seleccionada no se puede reservar");
            return false;
        }
        if (fecha == null) {
            msj.mostrarError("Debe indicar la fecha de la actividad");
            return false;
        }
        if (fecha.isBefore(LocalDate.now())) {
            msj.mostrarError("La fecha debe ser igual o posterior a la fecha actual");
            return false;
        }
        if (esVacio(nombre)) {
            msj.mostrarError("El nombre del cliente es obligatorio");
            return false;
        }
        if (!esNumerico(documento)) {
            msj.mostrarError("El documento del cliente es obligatorio y debe ser numerico");
            return false;
        }
        if (!esNumerico(telefono)) {
            msj.mostrarError("El telefono del cliente es obligatorio y debe ser numerico");
            return false;
        }
        if (personas <= 0) {
            msj.mostrarError("El numero de personas debe ser un entero mayor que cero");
            return false;
        }

        Disponibilidad disp = rep.consultarDisponibilidad(actividad.getIdActividad(), fecha);
        if (disp == null) {
            msj.mostrarError("No se pudo consultar la disponibilidad de la actividad");
            return false;
        }
        if (personas > disp.getCuposLibres()) {
            msj.mostrarError("El numero de personas (" + personas + ") supera los cupos "
                    + "libres (" + disp.getCuposLibres() + ") de la actividad en esa fecha");
            return false;
        }

        // Reserva duplicada: mismo cliente, misma actividad y misma fecha
        if (rep.existeReservaDuplicada(documento.trim(), actividad.getIdActividad(), fecha)) {
            msj.mostrarError("Ya existe una reserva activa de este cliente para esa "
                    + "actividad y fecha");
            return false;
        }
        return true;
    }

    /**
     * Genera el texto del resumen que se muestra antes de confirmar.
     *
     * @param actividad actividad reservada
     * @param fecha fecha de la actividad
     * @param nombre nombre del cliente
     * @param personas numero de personas
     * @return resumen de la reserva
     */
    public String generarResumen(Actividad actividad, LocalDate fecha, String nombre,
            int personas) {
        double total = calcularValorTotal(actividad, personas);
        StringBuilder resumen = new StringBuilder("Resumen de la reserva\n");
        resumen.append("Actividad: ").append(actividad.getNombre()).append("\n");
        resumen.append("Fecha: ").append(fecha).append("\n");
        resumen.append("Cliente: ").append(nombre).append("\n");
        resumen.append("Personas: ").append(personas).append("\n");
        resumen.append("Tarifa por persona: $").append(actividad.getTarifa()).append("\n");
        resumen.append("Valor total: $").append(total).append("\n");
        resumen.append("Registrada por: ").append(usuario);
        return resumen.toString();
    }

    /**
     * Confirma la reserva: la guarda en estado Activa descontando los cupos.
     * Si el cupo cambio y ya no alcanza, no se guarda nada y se informa.
     *
     * @param actividad actividad reservada
     * @param fecha fecha de la actividad
     * @param nombre nombre del cliente
     * @param documento documento del cliente
     * @param telefono telefono del cliente
     * @param personas numero de personas
     * @return true si la reserva se registro correctamente
     */
    public boolean confirmar(Actividad actividad, LocalDate fecha, String nombre,
            String documento, String telefono, int personas) {
        Reserva reserva = new Reserva();
        reserva.setIdActividad(actividad.getIdActividad());
        reserva.setNombreActividad(actividad.getNombre());
        reserva.setUsuario(usuario);
        reserva.setFecha(fecha);
        reserva.setNumeroPersonas(personas);
        reserva.setTarifa(actividad.getTarifa());
        reserva.setValorTotal(calcularValorTotal(actividad, personas));
        reserva.setEstado(EstadoReserva.ACTIVA);

        Cliente cliente = new Cliente(documento.trim(), nombre.trim(), telefono.trim());

        if (!rep.guardarReserva(reserva, cliente)) {
            msj.mostrarError("No se pudo guardar la reserva. Es posible que los cupos "
                    + "hayan cambiado y ya no alcancen. Los cupos quedan sin cambios. "
                    + "Puede reintentar");
            return false;
        }

        msj.mostrar("Reserva registrada correctamente.\n"
                + "Reserva N. " + reserva.getIdReserva() + "\n"
                + "Actividad: " + actividad.getNombre() + "\n"
                + "Valor total: $" + reserva.getValorTotal());
        return true;
    }

    // ----------------------------------------------------------------
    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private boolean esNumerico(String texto) {
        return texto != null && texto.trim().matches("\\d+");
    }
}
