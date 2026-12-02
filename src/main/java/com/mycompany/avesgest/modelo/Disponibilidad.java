/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

/**
 * Cupos libres de una actividad en una fecha (diccionario DISPONIBILIDAD del
 * Modulo 4). Se calcula como la capacidad de la actividad menos las personas
 * de las reservas activas en esa fecha.
 *
 * El estado de disponibilidad (HU-405) es:
 * <ul>
 *   <li>"Disponible": hay cupos y no esta en el umbral bajo.</li>
 *   <li>"Pocos cupos": los cupos libres son 20% o menos de la capacidad.</li>
 *   <li>"Sin cupos": no quedan cupos libres.</li>
 * </ul>
 *
 * @author krate
 */
public class Disponibilidad {

    private final int capacidad;
    private final int personasReservadas;

    public Disponibilidad(int capacidad, int personasReservadas) {
        this.capacidad = capacidad;
        this.personasReservadas = personasReservadas;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getPersonasReservadas() {
        return personasReservadas;
    }

    /**
     * @return cupos libres (capacidad - personas reservadas), nunca negativo
     */
    public int getCuposLibres() {
        int libres = capacidad - personasReservadas;
        return libres < 0 ? 0 : libres;
    }

    /**
     * @return descripcion del estado de disponibilidad para mostrar al usuario
     */
    public String getEstado() {
        int libres = getCuposLibres();
        if (libres <= 0) {
            return "Sin cupos";
        }
        // 20% o menos de la capacidad se considera "Pocos cupos"
        if (capacidad > 0 && libres <= Math.ceil(capacidad * 0.20)) {
            return "Pocos cupos";
        }
        return "Disponible";
    }

    /**
     * @return true si quedan cupos libres
     */
    public boolean hayCupos() {
        return getCuposLibres() > 0;
    }
}
