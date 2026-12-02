/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.avesgest.modelo;

/**
 * Indica el estado de una reserva (atributo estado de la tabla RESERVA del
 * diccionario de datos del Modulo 4).
 *
 * <ul>
 *   <li>ACTIVA: la reserva esta vigente y ocupa cupos de la actividad.</li>
 *   <li>CANCELADA: la reserva fue cancelada y libero sus cupos; se conserva
 *       en el historial con su motivo.</li>
 * </ul>
 *
 * @author krate
 */
public enum EstadoReserva {

    ACTIVA(1, "Activa"),
    CANCELADA(2, "Cancelada");

    private final int id;
    private final String descripcion;

    EstadoReserva(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Convierte el texto guardado en la base de datos al valor del enum.
     *
     * @param texto estado leido de estado_reserva.nombre
     * @return el estado correspondiente; ACTIVA si el texto no se reconoce
     */
    public static EstadoReserva desdeTexto(String texto) {
        if (texto == null) {
            return ACTIVA;
        }
        for (EstadoReserva estado : values()) {
            if (estado.name().equalsIgnoreCase(texto.trim())) {
                return estado;
            }
        }
        return ACTIVA;
    }

    /**
     * Convierte el identificador numerico de la tabla estado_reserva al enum.
     *
     * @param id valor de la columna id_estado_reserva
     * @return el estado correspondiente; ACTIVA si el id no se reconoce
     */
    public static EstadoReserva desdeId(int id) {
        for (EstadoReserva estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        return ACTIVA;
    }
}
