/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;

/**
 * Logica del caso de uso "Modificacion de reserva" (HU-403, proceso 3).
 *
 * Permite cambiar la fecha, el numero de personas o los datos del cliente de
 * una reserva activa. La actividad no se cambia. El cupo se revalida contando
 * como disponibles los cupos que ya ocupa la propia reserva. El valor total se
 * recalcula con la tarifa guardada en la reserva, no con la del catalogo.
 *
 * @author krate
 */
public class ModificacionReserva {

    private String usuario;
    private Reserva reservaOriginal;

    private final ReservaRepositorio rep;
    private final Mensaje msj;

    public ModificacionReserva() {
        this(new ReservaRepositorioMemoria());
    }

    public ModificacionReserva(ReservaRepositorio rep) {
        this.rep = rep;
        this.msj = new Mensaje();
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public Reserva getReservaOriginal() {
        return reservaOriginal;
    }

    /**
     * Carga la reserva a modificar y verifica que sea modificable: debe estar
     * activa y su fecha no debe haber pasado (criterio de HU-403).
     *
     * @param idReserva reserva seleccionada
     * @return la reserva si es modificable, o null en caso contrario
     */
    public Reserva cargarReservaModificable(int idReserva) {
        Reserva reserva = rep.buscarReserva(idReserva);
        if (reserva == null) {
            msj.mostrarError("No se encontro la reserva seleccionada");
            return null;
        }
        if (!reserva.estaActiva()) {
            msj.mostrarError("Solo se pueden modificar reservas activas. "
                    + "La reserva N. " + idReserva + " esta cancelada");
            return null;
        }
        if (reserva.getFecha() != null && reserva.getFecha().isBefore(LocalDate.now())) {
            msj.mostrarError("No se puede modificar una reserva cuya fecha ya paso");
            return null;
        }
        this.reservaOriginal = reserva;
        return reserva;
    }

    /**
     * Consulta la disponibilidad para los nuevos datos, sin contar los cupos
     * que ya ocupa la propia reserva.
     *
     * @param fecha nueva fecha
     * @return la disponibilidad, o null si no se puede calcular
     */
    public Disponibilidad consultarDisponibilidad(LocalDate fecha) {
        if (reservaOriginal == null || fecha == null) {
            return null;
        }
        return rep.consultarDisponibilidadExcluyendo(reservaOriginal.getIdActividad(),
                fecha, reservaOriginal.getIdReserva());
    }

    /**
     * Recalcula el valor total con la tarifa guardada en la reserva.
     *
     * @param personas nuevo numero de personas
     * @return el valor total
     */
    public double calcularValorTotal(int personas) {
        if (reservaOriginal == null) {
            return 0;
        }
        return reservaOriginal.getTarifa() * personas;
    }

    /**
     * Valida los nuevos datos de la reserva.
     *
     * @param fecha nueva fecha
     * @param nombre nombre del cliente
     * @param documento documento del cliente
     * @param telefono telefono del cliente
     * @param personas numero de personas
     * @return true si los datos son validos
     */
    public boolean validarDatos(LocalDate fecha, String nombre, String documento,
            String telefono, int personas) {
        if (reservaOriginal == null) {
            msj.mostrarError("No hay una reserva cargada para modificar");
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

        Disponibilidad disp = consultarDisponibilidad(fecha);
        if (disp == null) {
            msj.mostrarError("No se pudo consultar la disponibilidad de la actividad");
            return false;
        }
        if (personas > disp.getCuposLibres()) {
            msj.mostrarError("El numero de personas (" + personas + ") supera los cupos "
                    + "libres (" + disp.getCuposLibres() + ") de la actividad en esa fecha");
            return false;
        }
        return true;
    }

    /**
     * Genera el resumen con los datos anteriores y los nuevos.
     *
     * @param fecha nueva fecha
     * @param nombre nuevo nombre del cliente
     * @param personas nuevo numero de personas
     * @return resumen de la modificacion
     */
    public String generarResumen(LocalDate fecha, String nombre, int personas) {
        StringBuilder resumen = new StringBuilder("Resumen de la modificacion\n");
        resumen.append("Reserva N. ").append(reservaOriginal.getIdReserva()).append("\n");
        resumen.append("Actividad: ").append(reservaOriginal.getNombreActividad()).append("\n\n");
        resumen.append("ANTES:\n");
        resumen.append("  Fecha: ").append(reservaOriginal.getFecha()).append("\n");
        resumen.append("  Cliente: ").append(reservaOriginal.getNombreCliente()).append("\n");
        resumen.append("  Personas: ").append(reservaOriginal.getNumeroPersonas()).append("\n");
        resumen.append("  Valor total: $").append(reservaOriginal.getValorTotal()).append("\n\n");
        resumen.append("DESPUES:\n");
        resumen.append("  Fecha: ").append(fecha).append("\n");
        resumen.append("  Cliente: ").append(nombre).append("\n");
        resumen.append("  Personas: ").append(personas).append("\n");
        resumen.append("  Valor total: $").append(calcularValorTotal(personas));
        return resumen.toString();
    }

    /**
     * Confirma la modificacion: actualiza la reserva y los cupos en una sola
     * operacion. Si el cupo ya no alcanza o falla el guardado, no se aplica
     * ningun cambio.
     *
     * @param fecha nueva fecha
     * @param nombre nuevo nombre del cliente
     * @param documento nuevo documento del cliente
     * @param telefono nuevo telefono del cliente
     * @param personas nuevo numero de personas
     * @return true si la reserva se actualizo correctamente
     */
    public boolean confirmar(LocalDate fecha, String nombre, String documento,
            String telefono, int personas) {
        Reserva actualizada = new Reserva();
        actualizada.setIdReserva(reservaOriginal.getIdReserva());
        actualizada.setIdActividad(reservaOriginal.getIdActividad());
        actualizada.setIdCliente(reservaOriginal.getIdCliente());
        actualizada.setUsuario(usuario);
        actualizada.setFecha(fecha);
        actualizada.setNumeroPersonas(personas);
        actualizada.setTarifa(reservaOriginal.getTarifa());
        actualizada.setValorTotal(calcularValorTotal(personas));

        Cliente cliente = new Cliente(documento.trim(), nombre.trim(), telefono.trim());

        if (!rep.actualizarReserva(actualizada, cliente)) {
            msj.mostrarError("No se pudo actualizar la reserva. Es posible que los cupos "
                    + "ya no alcancen. No se aplico ningun cambio. Puede reintentar");
            return false;
        }

        msj.mostrar("Reserva actualizada correctamente.\n"
                + "Reserva N. " + reservaOriginal.getIdReserva() + "\n"
                + "Nuevo valor total: $" + actualizada.getValorTotal());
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
