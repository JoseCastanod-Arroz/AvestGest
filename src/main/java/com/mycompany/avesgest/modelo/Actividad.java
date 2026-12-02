/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

/**
 * Actividad ecoturistica del catalogo (diccionario ACTIVIDAD del Modulo 4).
 *
 * Contiene el nombre, el tipo de recorrido, la descripcion, la tarifa por
 * persona, la capacidad maxima y si esta activa. Una actividad solo se puede
 * reservar cuando esta activa y tiene tarifa y capacidad configuradas.
 *
 * @author krate
 */
public class Actividad {

    private int idActividad;
    private String nombre;
    private String tipoRecorrido;
    private String descripcion;
    private Double tarifa;      // null cuando aun no se configura
    private Integer capacidad;  // null cuando aun no se configura
    private boolean activa;

    public Actividad() {
        this.activa = true;
    }

    public int getIdActividad() {
        return idActividad;
    }

    public void setIdActividad(int idActividad) {
        this.idActividad = idActividad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipoRecorrido() {
        return tipoRecorrido;
    }

    public void setTipoRecorrido(String tipoRecorrido) {
        this.tipoRecorrido = tipoRecorrido;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getTarifa() {
        return tarifa;
    }

    public void setTarifa(Double tarifa) {
        this.tarifa = tarifa;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    /**
     * Indica si la actividad se puede reservar: debe estar activa y tener la
     * tarifa y la capacidad configuradas con valores validos.
     *
     * @return true si la actividad admite reservas
     */
    public boolean esReservable() {
        return activa
                && tarifa != null && tarifa > 0
                && capacidad != null && capacidad > 0;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
