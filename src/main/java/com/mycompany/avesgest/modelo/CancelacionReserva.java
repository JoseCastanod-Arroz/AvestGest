/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

/**
 * Logica del caso de uso "Cancelacion de reserva" (HU-404, proceso 4).
 *
 * Muestra el detalle de la reserva, exige un motivo de 10 a 250 caracteres y,
 * al confirmar, marca la reserva como cancelada (sin eliminarla), guarda el
 * motivo, la fecha y el usuario, y libera los cupos en una sola operacion.
 *
 * @author krate
 */
public class CancelacionReserva {

    private static final int MOTIVO_MIN = 10;
    private static final int MOTIVO_MAX = 250;

    private Reserva reserva;
    private String motivo;
    private String usuario;

    private final ReservaRepositorio rep;
    private final Mensaje msj;

    public CancelacionReserva() {
        this(new ReservaRepositorioMemoria());
    }

    public CancelacionReserva(ReservaRepositorio rep) {
        this.rep = rep;
        this.msj = new Mensaje();
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Reserva getReserva() {
        return reserva;
    }

    /**
     * Recupera la reserva seleccionada para mostrar su detalle.
     *
     * @param idReserva reserva a cancelar
     * @return la reserva encontrada, o null si no existe
     */
    public Reserva obtenerDetalle(int idReserva) {
        reserva = rep.buscarReserva(idReserva);
        return reserva;
    }

    /**
     * Verifica que la reserva pueda cancelarse: debe existir y estar activa.
     * Una reserva ya cancelada no se puede volver a cancelar.
     *
     * @return true si la reserva esta activa
     */
    public boolean verificarEstado() {
        if (reserva == null) {
            msj.mostrarError("Debe seleccionar una reserva de la lista");
            return false;
        }
        if (!reserva.estaActiva()) {
            msj.mostrarError("La reserva N. " + reserva.getIdReserva()
                    + " ya fue cancelada y no se puede volver a cancelar");
            return false;
        }
        return true;
    }

    /**
     * Valida el motivo: obligatorio, de 10 a 250 caracteres, sin aceptar solo
     * espacios (criterio de HU-404).
     *
     * @return true si el motivo es valido
     */
    public boolean validarMotivo() {
        if (motivo == null || motivo.trim().isEmpty()) {
            msj.mostrarError("El motivo de la cancelacion es obligatorio");
            return false;
        }
        String limpio = motivo.trim();
        if (limpio.length() < MOTIVO_MIN || limpio.length() > MOTIVO_MAX) {
            msj.mostrarError("El motivo debe tener entre " + MOTIVO_MIN + " y "
                    + MOTIVO_MAX + " caracteres");
            return false;
        }
        return true;
    }

    /**
     * Genera el resumen que se muestra antes de confirmar la cancelacion.
     *
     * @return resumen de la cancelacion
     */
    public String generarResumen() {
        StringBuilder resumen = new StringBuilder("Resumen de la cancelacion\n");
        resumen.append("Reserva N. ").append(reserva.getIdReserva()).append("\n");
        resumen.append("Actividad: ").append(reserva.getNombreActividad()).append("\n");
        resumen.append("Fecha: ").append(reserva.getFecha()).append("\n");
        resumen.append("Cliente: ").append(reserva.getNombreCliente()).append("\n");
        resumen.append("Personas: ").append(reserva.getNumeroPersonas()).append("\n");
        resumen.append("Motivo: ").append(motivo.trim()).append("\n");
        resumen.append("Cancelada por: ").append(usuario);
        return resumen.toString();
    }

    /**
     * Confirma la cancelacion: marca la reserva como cancelada, guarda el
     * motivo y libera los cupos en una sola operacion. Si algo falla, la
     * reserva y los cupos quedan como estaban.
     *
     * @return true si la cancelacion se registro correctamente
     */
    public boolean confirmar() {
        if (!verificarEstado() || !validarMotivo()) {
            return false;
        }

        if (!rep.cancelarReserva(reserva.getIdReserva(), motivo, usuario)) {
            msj.mostrarError("No se pudo cancelar la reserva. "
                    + "La reserva y los cupos quedan sin cambios. Puede reintentar");
            return false;
        }

        Reserva cancelada = rep.buscarReserva(reserva.getIdReserva());
        if (cancelada != null) {
            reserva = cancelada;
        }
        msj.mostrar("Reserva cancelada correctamente.\n"
                + "Reserva N. " + reserva.getIdReserva() + "\n"
                + "Los cupos fueron liberados.");
        return true;
    }
}
